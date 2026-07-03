package com.intellibed.dto;

import com.intellibed.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedDto {
    private UUID id;
    private String bedNumber;
    private BedType bedType;
    private BedStatus status;
    private CleaningStatus cleaningStatus;
    private UUID roomId;
    private String roomNumber;
    private UUID wardId;
    private String wardName;
    private String floorName;
    private UUID patientId;
    private String patientName;
    private UUID reservationId;
    private String reservationPatientName;
    private List<EquipmentDto> equipment;
    private String maintenanceReason;
    private LocalDateTime maintenanceExpectedCompletion;
    private LocalDateTime lastCleanedAt;
    private LocalDateTime updatedAt;
}
