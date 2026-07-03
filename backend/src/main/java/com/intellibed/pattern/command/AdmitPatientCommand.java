package com.intellibed.pattern.command;

import com.intellibed.entity.Admission;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.entity.User;
import com.intellibed.enums.AdmissionStatus;
import com.intellibed.enums.AuditAction;
import com.intellibed.pattern.builder.AdmissionBuilder;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.PatientRepository;
import com.intellibed.service.AuditService;
import lombok.Getter;

import java.util.UUID;

@Getter
public class AdmitPatientCommand implements BedCommand {

    private final Patient patient;
    private final Bed bed;
    private final User doctor;
    private final User admittedBy;
    private final double confidence;
    private final String reasoning;
    private final BedStateContext bedStateContext;
    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;

    private Admission savedAdmission;

    public AdmitPatientCommand(Patient patient, Bed bed, User doctor, User admittedBy,
                               double confidence, String reasoning,
                               BedStateContext bedStateContext,
                               AdmissionRepository admissionRepository,
                               BedRepository bedRepository,
                               PatientRepository patientRepository,
                               AuditService auditService,
                               BedEventPublisher eventPublisher) {
        this.patient = patient;
        this.bed = bed;
        this.doctor = doctor;
        this.admittedBy = admittedBy;
        this.confidence = confidence;
        this.reasoning = reasoning;
        this.bedStateContext = bedStateContext;
        this.admissionRepository = admissionRepository;
        this.bedRepository = bedRepository;
        this.patientRepository = patientRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Admission execute() {
        bedStateContext.occupy(bed);
        bed.setPatient(patient);
        bedRepository.save(bed);

        patient.setInWaitingQueue(false);
        patientRepository.save(patient);

        savedAdmission = new AdmissionBuilder()
                .withPatient(patient)
                .withBed(bed)
                .withDoctor(doctor)
                .withAdmittedBy(admittedBy)
                .withAllocationResult(confidence, reasoning)
                .build();

        savedAdmission = admissionRepository.save(savedAdmission);

        auditService.log(AuditAction.ADMISSION, "Admission", savedAdmission.getId(),
                admittedBy != null ? admittedBy.getUsername() : "system",
                "Patient " + patient.getFullName() + " admitted to bed " + bed.getBedNumber(),
                null, bed.getBedNumber());

        eventPublisher.publishBedUpdate(bed);
        eventPublisher.publishDashboardUpdate();

        return savedAdmission;
    }

    @Override
    public void undo() {
        if (savedAdmission != null) {
            savedAdmission.setStatus(AdmissionStatus.CANCELLED);
            admissionRepository.save(savedAdmission);
            bed.setPatient(null);
            bed.setStatus(com.intellibed.enums.BedStatus.FREE);
            bedRepository.save(bed);
        }
    }

    @Override
    public String getDescription() {
        return "Admit patient " + patient.getFullName() + " to bed " + bed.getBedNumber();
    }
}
