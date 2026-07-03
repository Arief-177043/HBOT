package com.intellibed.pattern.command;

import com.intellibed.entity.Admission;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.enums.AdmissionStatus;
import com.intellibed.enums.AuditAction;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.PatientRepository;
import com.intellibed.service.AuditService;
import com.intellibed.service.WaitingQueueService;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class DischargePatientCommand implements BedCommand {

    private final Admission admission;
    private final User dischargedBy;
    private final BedStateContext bedStateContext;
    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;
    private final WaitingQueueService waitingQueueService;

    public DischargePatientCommand(Admission admission, User dischargedBy,
                                   BedStateContext bedStateContext,
                                   AdmissionRepository admissionRepository,
                                   BedRepository bedRepository,
                                   PatientRepository patientRepository,
                                   AuditService auditService,
                                   BedEventPublisher eventPublisher,
                                   WaitingQueueService waitingQueueService) {
        this.admission = admission;
        this.dischargedBy = dischargedBy;
        this.bedStateContext = bedStateContext;
        this.admissionRepository = admissionRepository;
        this.bedRepository = bedRepository;
        this.patientRepository = patientRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
        this.waitingQueueService = waitingQueueService;
    }

    @Override
    public Admission execute() {
        Bed bed = admission.getBed();
        Patient patient = admission.getPatient();

        bedStateContext.discharge(bed);
        bedRepository.save(bed);

        admission.setStatus(AdmissionStatus.DISCHARGED);
        admission.setDischargeDate(LocalDateTime.now());
        admissionRepository.save(admission);

        auditService.log(AuditAction.DISCHARGE, "Admission", admission.getId(),
                dischargedBy != null ? dischargedBy.getUsername() : "system",
                "Patient " + patient.getFullName() + " discharged from bed " + bed.getBedNumber(),
                "OCCUPIED", "CLEANING");

        eventPublisher.publishBedUpdate(bed);
        eventPublisher.publishDashboardUpdate();
        eventPublisher.publishNotification("Bed Available", "Bed " + bed.getBedNumber() + " is now available after cleaning");

        waitingQueueService.processQueueOnBedAvailable();

        return admission;
    }

    @Override
    public void undo() {
        admission.setStatus(AdmissionStatus.ACTIVE);
        admission.setDischargeDate(null);
        admissionRepository.save(admission);
        Bed bed = admission.getBed();
        bed.setPatient(admission.getPatient());
        bed.setStatus(com.intellibed.enums.BedStatus.OCCUPIED);
        bedRepository.save(bed);
    }

    @Override
    public String getDescription() {
        return "Discharge patient from bed " + admission.getBed().getBedNumber();
    }
}
