package com.intellibed.service;

import com.intellibed.dto.PredictionDto;
import com.intellibed.entity.Admission;
import com.intellibed.enums.BedStatus;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Predictive analytics using moving average, weighted average, and trend analysis.
 */
@Service
@RequiredArgsConstructor
public class PredictionService {

    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;

    @Transactional(readOnly = true)
    public PredictionDto getPredictions() {
        long totalBeds = bedRepository.count();
        long occupied = bedRepository.countByStatus(BedStatus.OCCUPIED);
        long reserved = bedRepository.countByStatus(BedStatus.RESERVED);
        long icuBeds = bedRepository.findByBedType(com.intellibed.enums.BedType.ICU).size();
        long icuOccupied = bedRepository.findByBedType(com.intellibed.enums.BedType.ICU).stream()
                .filter(b -> b.getStatus() == BedStatus.OCCUPIED).count();

        double[] dailyAdmissions = getLast7DaysAdmissions();
        double movingAvg = movingAverage(dailyAdmissions);
        double weightedAvg = weightedAverage(dailyAdmissions);
        double trend = trendAnalysis(dailyAdmissions);

        double currentOccupancy = totalBeds > 0 ? (occupied + reserved) * 100.0 / totalBeds : 0;
        double tomorrowOccupancy = Math.min(100, currentOccupancy + (weightedAvg / Math.max(1, totalBeds)) * 100 + trend);

        Map<Integer, Double> peakHours = predictPeakHours();
        double icuDemand = icuBeds > 0 ? (icuOccupied * 100.0 / icuBeds) + trend * 0.5 : 0;

        long freeBeds = bedRepository.countByStatus(BedStatus.FREE);
        int shortage = (int) Math.max(0, Math.ceil(weightedAvg - freeBeds));

        Map<String, Double> wardForecast = new LinkedHashMap<>();
        bedRepository.findAllWithDetails().stream()
                .filter(b -> b.getWard() != null)
                .collect(java.util.stream.Collectors.groupingBy(b -> b.getWard().getName()))
                .forEach((ward, beds) -> {
                    long wardOcc = beds.stream().filter(b -> b.getStatus() == BedStatus.OCCUPIED).count();
                    double util = beds.isEmpty() ? 0 : wardOcc * 100.0 / beds.size();
                    wardForecast.put(ward, Math.min(100, util + trend));
                });

        return PredictionDto.builder()
                .tomorrowOccupancy(Math.round(tomorrowOccupancy * 10) / 10.0)
                .peakHours(peakHours)
                .icuDemand(Math.round(icuDemand * 10) / 10.0)
                .expectedBedShortage(shortage)
                .wardUtilizationForecast(wardForecast)
                .methodology("Moving Average + Weighted Average + Linear Trend Analysis")
                .build();
    }

    private double[] getLast7DaysAdmissions() {
        double[] data = new double[7];
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.now().minusDays(6 - i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            data[i] = admissionRepository.countAdmissionsBetween(start, end);
        }
        return data;
    }

    private double movingAverage(double[] data) {
        return Arrays.stream(data).average().orElse(0);
    }

    private double weightedAverage(double[] data) {
        double sum = 0, weightSum = 0;
        for (int i = 0; i < data.length; i++) {
            double weight = i + 1;
            sum += data[i] * weight;
            weightSum += weight;
        }
        return weightSum > 0 ? sum / weightSum : 0;
    }

    private double trendAnalysis(double[] data) {
        if (data.length < 2) return 0;
        double firstHalf = 0, secondHalf = 0;
        int mid = data.length / 2;
        for (int i = 0; i < mid; i++) firstHalf += data[i];
        for (int i = mid; i < data.length; i++) secondHalf += data[i];
        firstHalf /= mid;
        secondHalf /= (data.length - mid);
        return secondHalf - firstHalf;
    }

    private Map<Integer, Double> predictPeakHours() {
        List<Admission> recent = admissionRepository.findByAdmissionDateBetween(
                LocalDateTime.now().minusDays(30), LocalDateTime.now());
        Map<Integer, Long> hourCounts = new TreeMap<>();
        for (int i = 0; i < 24; i++) hourCounts.put(i, 0L);
        for (Admission a : recent) {
            hourCounts.merge(a.getAdmissionDate().getHour(), 1L, Long::sum);
        }
        long max = hourCounts.values().stream().mapToLong(Long::longValue).max().orElse(1);
        Map<Integer, Double> peaks = new LinkedHashMap<>();
        hourCounts.forEach((hour, count) ->
                peaks.put(hour, Math.round((count * 100.0 / max) * 10) / 10.0));
        return peaks;
    }
}
