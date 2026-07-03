package com.intellibed.pattern.builder;

import com.intellibed.entity.Admission;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.entity.User;
import com.intellibed.enums.AdmissionStatus;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Builder Pattern - Constructs patient admission records step by step.
 */
@Getter
public class AdmissionBuilder {

    private Patient patient;
    private Bed bed;
    private User doctor;
    private User admittedBy;
    private String notes;
    private Double allocationConfidence;
    private String allocationReasoning;
    private LocalDateTime admissionDate = LocalDateTime.now();

    public AdmissionBuilder withPatient(Patient patient) {
        this.patient = patient;
        return this;
    }

    public AdmissionBuilder withBed(Bed bed) {
        this.bed = bed;
        return this;
    }

    public AdmissionBuilder withDoctor(User doctor) {
        this.doctor = doctor;
        return this;
    }

    public AdmissionBuilder withAdmittedBy(User admittedBy) {
        this.admittedBy = admittedBy;
        return this;
    }

    public AdmissionBuilder withNotes(String notes) {
        this.notes = notes;
        return this;
    }

    public AdmissionBuilder withAllocationResult(double confidence, String reasoning) {
        this.allocationConfidence = confidence;
        this.allocationReasoning = reasoning;
        return this;
    }

    public AdmissionBuilder withAdmissionDate(LocalDateTime admissionDate) {
        this.admissionDate = admissionDate;
        return this;
    }

    public Admission build() {
        if (patient == null || bed == null) {
            throw new IllegalStateException("Patient and bed are required for admission");
        }
        return Admission.builder()
                .patient(patient)
                .bed(bed)
                .doctor(doctor)
                .admittedBy(admittedBy)
                .notes(notes)
                .allocationConfidence(allocationConfidence)
                .allocationReasoning(allocationReasoning)
                .admissionDate(admissionDate)
                .status(AdmissionStatus.ACTIVE)
                .build();
    }
}
