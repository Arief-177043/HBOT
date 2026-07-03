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
public class DashboardStatsDto {
    private long totalBeds;
    private long freeBeds;
    private long occupiedBeds;
    private long reservedBeds;
    private long cleaningBeds;
    private long maintenanceBeds;
    private double hospitalOccupancy;
    private long patientsWaiting;
    private long emergencyPatients;
    private long todayAdmissions;
    private long todayDischarges;
    private Map<String, Long> wardOccupancy;
    private Map<String, Integer> statusBreakdown;
    private List<ActivityFeedDto> recentActivity;
}
