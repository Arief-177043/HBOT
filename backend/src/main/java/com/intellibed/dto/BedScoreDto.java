package com.intellibed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedScoreDto {
    private UUID bedId;
    private String bedNumber;
    private String wardName;
    private String roomNumber;
    private double score;
    private String reasoning;
}
