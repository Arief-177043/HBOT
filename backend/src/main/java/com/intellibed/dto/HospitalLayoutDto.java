package com.intellibed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalLayoutDto {
    private UUID hospitalId;
    private String hospitalName;
    private List<FloorLayoutDto> floors;
}
