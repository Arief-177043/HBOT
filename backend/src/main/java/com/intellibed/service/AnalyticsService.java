package com.intellibed.service;

import com.intellibed.dto.*;
import com.intellibed.entity.Admission;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Ward;
import com.intellibed.enums.AdmissionStatus;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;

    @Transactional(readOnly = true)
    public AnalyticsDto getAnalytics() {
        List<Admission> allAdmissions = admissionRepository.findAll();
        List<Admission> discharged = allAdmissions.stream()
                .filter(a -> a.getStatus() == AdmissionStatus.DISCHARGED && a.getDischargeDate() != null)
                .toList();

        double avgStay = discharged.stream()
                .mapToLong(a -> ChronoUnit.DAYS.between(a.getAdmissionDate(), a.getDischargeDate()))
                .average()
                .orElse(0);

        long totalBeds = bedRepository.count();
        double turnover = totalBeds > 0 ? (double) discharged.size() / totalBeds : 0;

        Map<String, Double> wardUtil = computeWardUtilization();
        Map<Integer, Long> admissionHours = computeHourlyDistribution(allAdmissions, true);
        Map<Integer, Long> dischargeHours = computeHourlyDistribution(discharged, false);
        List<OccupancyTrendDto> trends = computeOccupancyTrends();
        Map<String, Long> monthlyAdmissions = computeMonthlyCounts(allAdmissions, true);
        Map<String, Long> monthlyDischarges = computeMonthlyCounts(discharged, false);
        List<HeatmapCellDto> heatmap = computeHeatmap(allAdmissions);

        return AnalyticsDto.builder()
                .bedTurnoverRate(Math.round(turnover * 100) / 100.0)
                .averageStayDays(Math.round(avgStay * 10) / 10.0)
                .wardUtilization(wardUtil)
                .peakAdmissionHours(admissionHours)
                .peakDischargeHours(dischargeHours)
                .occupancyTrends(trends)
                .monthlyAdmissions(monthlyAdmissions)
                .monthlyDischarges(monthlyDischarges)
                .bedUsageHeatmap(heatmap)
                .build();
    }

    private Map<String, Double> computeWardUtilization() {
        List<Bed> beds = bedRepository.findAllWithDetails();
        Map<String, List<Bed>> byWard = beds.stream()
                .filter(b -> b.getWard() != null)
                .collect(Collectors.groupingBy(b -> b.getWard().getName()));

        Map<String, Double> result = new LinkedHashMap<>();
        byWard.forEach((name, wardBeds) -> {
            long occupied = wardBeds.stream()
                    .filter(b -> b.getStatus().name().contains("OCCUPIED") || b.getStatus().name().equals("RESERVED"))
                    .count();
            result.put(name, wardBeds.isEmpty() ? 0 : Math.round((occupied * 100.0 / wardBeds.size()) * 10) / 10.0);
        });
        return result;
    }

    private Map<Integer, Long> computeHourlyDistribution(List<Admission> admissions, boolean admission) {
        Map<Integer, Long> hours = new TreeMap<>();
        for (int i = 0; i < 24; i++) hours.put(i, 0L);
        for (Admission a : admissions) {
            LocalDateTime dt = admission ? a.getAdmissionDate() : a.getDischargeDate();
            if (dt != null) {
                hours.merge(dt.getHour(), 1L, Long::sum);
            }
        }
        return hours;
    }

    private List<OccupancyTrendDto> computeOccupancyTrends() {
        List<OccupancyTrendDto> trends = new ArrayList<>();
        long total = bedRepository.count();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            long admissions = admissionRepository.countAdmissionsBetween(start, end);
            double rate = total > 0 ? Math.min(100, (admissions * 100.0 / total)) : 0;
            trends.add(OccupancyTrendDto.builder()
                    .date(date.format(fmt))
                    .occupancyRate(Math.round(rate * 10) / 10.0)
                    .occupied(admissions)
                    .total(total)
                    .build());
        }
        return trends;
    }

    private Map<String, Long> computeMonthlyCounts(List<Admission> admissions, boolean admission) {
        Map<String, Long> monthly = new TreeMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        for (Admission a : admissions) {
            LocalDateTime dt = admission ? a.getAdmissionDate() : a.getDischargeDate();
            if (dt != null) {
                String key = dt.format(fmt);
                monthly.merge(key, 1L, Long::sum);
            }
        }
        return monthly;
    }

    private List<HeatmapCellDto> computeHeatmap(List<Admission> admissions) {
        List<HeatmapCellDto> cells = new ArrayList<>();
        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};

        for (Admission a : admissions) {
            if (a.getBed() != null && a.getBed().getWard() != null) {
                Ward ward = a.getBed().getWard();
                int dayIndex = a.getAdmissionDate().getDayOfWeek().getValue() - 1;
                cells.add(HeatmapCellDto.builder()
                        .ward(ward.getName())
                        .day(days[dayIndex])
                        .hour(a.getAdmissionDate().getHour())
                        .usageCount(1)
                        .build());
            }
        }

        Map<String, HeatmapCellDto> aggregated = new HashMap<>();
        for (HeatmapCellDto cell : cells) {
            String key = cell.getWard() + "-" + cell.getDay() + "-" + cell.getHour();
            aggregated.merge(key, cell, (a, b) -> HeatmapCellDto.builder()
                    .ward(a.getWard())
                    .day(a.getDay())
                    .hour(a.getHour())
                    .usageCount(a.getUsageCount() + b.getUsageCount())
                    .build());
        }
        return new ArrayList<>(aggregated.values());
    }
}
