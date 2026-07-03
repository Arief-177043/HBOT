package com.intellibed.dto;

import com.intellibed.enums.WardType;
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
public class FloorLayoutDto {
    private UUID id;
    private Integer floorNumber;
    private String name;
    private List<WardLayoutDto> wards;
}
