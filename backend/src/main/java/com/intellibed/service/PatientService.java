package com.intellibed.service;

import com.intellibed.dto.PatientDto;
import com.intellibed.entity.Patient;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.mapper.PatientMapper;
import com.intellibed.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final WaitingQueueService waitingQueueService;

    @Transactional(readOnly = true)
    public List<PatientDto> getAllPatients() {
        return patientMapper.toDtoList(patientRepository.findAll());
    }

    @Transactional(readOnly = true)
    public PatientDto getById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));
        return patientMapper.toDto(patient);
    }

    @Transactional
    public PatientDto createPatient(PatientDto dto) {
        if (patientRepository.existsByMrn(dto.getMrn())) {
            throw new IntelliBedException("Patient MRN already exists", HttpStatus.BAD_REQUEST);
        }
        Patient patient = patientMapper.toEntity(dto);
        patient.setPriority(waitingQueueService.determinePriority(patient));
        patient = patientRepository.save(patient);
        return patientMapper.toDto(patient);
    }

    @Transactional
    public PatientDto updatePatient(UUID id, PatientDto dto) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));
        patientMapper.updateEntity(dto, patient);
        patient.setPriority(waitingQueueService.determinePriority(patient));
        patient = patientRepository.save(patient);
        return patientMapper.toDto(patient);
    }

    public Patient getEntity(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));
    }
}
