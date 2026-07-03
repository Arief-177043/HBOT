package com.intellibed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapCellDto {
    private String ward;
    private String day;
    private int hour;
    private long usageCount;
}
