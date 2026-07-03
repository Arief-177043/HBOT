package com.intellibed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionDto {
    private double tomorrowOccupancy;
    private Map<Integer, Double> peakHours;
    private double icuDemand;
    private int expectedBedShortage;
    private Map<String, Double> wardUtilizationForecast;
    private String methodology;
}
