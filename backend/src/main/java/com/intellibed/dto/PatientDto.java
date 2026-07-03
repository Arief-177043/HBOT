package com.intellibed.dto;

import com.intellibed.enums.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientDto {
    private UUID id;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    private String mrn;

    @NotNull
    private LocalDate dateOfBirth;

    @NotNull
    private Gender gender;

    private String phone;
    private String email;
    private String address;

    @NotBlank
    private String disease;

    private Boolean emergency;
    private Boolean icuRequired;
    private Boolean isolationRequired;
    private PatientPriority priority;
    private String doctorSpecialty;
    private String requiredEquipment;
    private Boolean inWaitingQueue;
    private Integer age;
    private String fullName;
}
