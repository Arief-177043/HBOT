package com.intellibed.dto;

import com.intellibed.enums.EquipmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentDto {
    private UUID id;
    private String serialNumber;
    private EquipmentType equipmentType;
    private String name;
    private Boolean available;
    private Boolean inUse;
    private String location;
}
