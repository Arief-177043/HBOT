package com.intellibed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDto {
    private double bedTurnoverRate;
    private double averageStayDays;
    private Map<String, Double> wardUtilization;
    private Map<Integer, Long> peakAdmissionHours;
    private Map<Integer, Long> peakDischargeHours;
    private List<OccupancyTrendDto> occupancyTrends;
    private Map<String, Long> monthlyAdmissions;
    private Map<String, Long> monthlyDischarges;
    private List<HeatmapCellDto> bedUsageHeatmap;
}
