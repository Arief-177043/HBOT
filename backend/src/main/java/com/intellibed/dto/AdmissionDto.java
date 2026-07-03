package com.intellibed.dto;

import com.intellibed.enums.AdmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionDto {
    private UUID id;
    private UUID patientId;
    private String patientName;
    private UUID bedId;
    private String bedNumber;
    private String wardName;
    private UUID doctorId;
    private String doctorName;
    private AdmissionStatus status;
    private LocalDateTime admissionDate;
    private LocalDateTime dischargeDate;
    private String notes;
    private Double allocationConfidence;
    private String allocationReasoning;
}
