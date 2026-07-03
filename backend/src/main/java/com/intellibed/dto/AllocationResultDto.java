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
public class AllocationResultDto {
    private boolean success;
    private UUID bedId;
    private String bedNumber;
    private String wardName;
    private Double confidenceScore;
    private String reasoning;
    private String message;
    private List<BedScoreDto> alternatives;
}
