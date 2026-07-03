package com.intellibed.service;

import com.intellibed.dto.AdmissionDto;
import com.intellibed.dto.AllocationResultDto;
import com.intellibed.entity.*;
import com.intellibed.enums.AdmissionStatus;
import com.intellibed.enums.AuditAction;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.mapper.AdmissionMapper;
import com.intellibed.pattern.command.AdmitPatientCommand;
import com.intellibed.pattern.command.DischargePatientCommand;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.PatientRepository;
import com.intellibed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final PatientRepository patientRepository;
    private final BedRepository bedRepository;
    private final UserRepository userRepository;
    private final AdmissionMapper admissionMapper;
    private final BedService bedService;
    private final WaitingQueueService waitingQueueService;
    private final BedStateContext bedStateContext;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;

    @Transactional
    public AdmissionDto admitPatient(UUID patientId, UUID bedId, UUID doctorId, String username) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));
        Bed bed = bedService.getBedEntity(bedId);

        if (admissionRepository.findByPatientIdAndStatus(patientId, AdmissionStatus.ACTIVE).isPresent()) {
            throw new IntelliBedException("Patient already has active admission", HttpStatus.BAD_REQUEST);
        }

        AllocationResultDto allocation = bedService.recommendBed(patient);
        User doctor = doctorId != null ? userRepository.findById(doctorId).orElse(null) : null;
        User admittedBy = userRepository.findByUsername(username).orElse(null);

        AdmitPatientCommand command = new AdmitPatientCommand(
                patient, bed, doctor, admittedBy,
                allocation.getConfidenceScore() != null ? allocation.getConfidenceScore() : 0,
                allocation.getReasoning(),
                bedStateContext, admissionRepository, bedRepository, patientRepository,
                auditService, eventPublisher);

        Admission admission = command.execute();
        return admissionMapper.toDto(admission);
    }

    @Transactional
    public AdmissionDto smartAdmit(UUID patientId, UUID doctorId, String username) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));

        AllocationResultDto result = bedService.recommendBed(patient);
        if (!result.isSuccess()) {
            waitingQueueService.addToQueue(patient);
            throw new IntelliBedException(result.getMessage(), HttpStatus.CONFLICT);
        }

        return admitPatient(patientId, result.getBedId(), doctorId, username);
    }

    @Transactional
    public AdmissionDto discharge(UUID admissionId, String username) {
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new IntelliBedException("Admission not found", HttpStatus.NOT_FOUND));

        if (admission.getStatus() != AdmissionStatus.ACTIVE) {
            throw new IntelliBedException("Cannot discharge non-active admission", HttpStatus.BAD_REQUEST);
        }

        User dischargedBy = userRepository.findByUsername(username).orElse(null);

        DischargePatientCommand command = new DischargePatientCommand(
                admission, dischargedBy, bedStateContext, admissionRepository,
                bedRepository, patientRepository, auditService, eventPublisher, waitingQueueService);

        admission = command.execute();
        return admissionMapper.toDto(admission);
    }

    @Transactional(readOnly = true)
    public List<AdmissionDto> getActiveAdmissions() {
        return admissionMapper.toDtoList(admissionRepository.findByStatus(AdmissionStatus.ACTIVE));
    }

    @Transactional(readOnly = true)
    public AdmissionDto getById(UUID id) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new IntelliBedException("Admission not found", HttpStatus.NOT_FOUND));
        return admissionMapper.toDto(admission);
    }
}
