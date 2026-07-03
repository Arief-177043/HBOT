package com.intellibed.pattern.strategy;

import com.intellibed.dto.AllocationResultDto;
import com.intellibed.dto.BedScoreDto;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.BedType;
import com.intellibed.enums.WardType;
import com.intellibed.repository.BedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Strategy Pattern - Intelligent bed allocation using multi-factor scoring.
 */
@Component
@RequiredArgsConstructor
public class IntelligentBedAllocationStrategy implements BedAllocationStrategy {

    private final BedRepository bedRepository;

    @Override
    public AllocationResultDto allocate(Patient patient) {
        List<Bed> availableBeds = bedRepository.findAvailableBeds(BedStatus.FREE);

        if (availableBeds.isEmpty()) {
            return AllocationResultDto.builder()
                    .success(false)
                    .message("No beds available. Patient added to waiting queue.")
                    .build();
        }

        List<BedScoreDto> scoredBeds = availableBeds.stream()
                .map(bed -> scoreBed(bed, patient))
                .sorted(Comparator.comparingDouble(BedScoreDto::getScore).reversed())
                .toList();

        BedScoreDto best = scoredBeds.get(0);
        List<BedScoreDto> alternatives = scoredBeds.stream()
                .skip(1)
                .limit(3)
                .toList();

        double confidence = Math.min(100.0, best.getScore());

        return AllocationResultDto.builder()
                .success(true)
                .bedId(best.getBedId())
                .bedNumber(best.getBedNumber())
                .wardName(best.getWardName())
                .confidenceScore(confidence)
                .reasoning(best.getReasoning())
                .alternatives(alternatives)
                .message("Best bed allocated with " + String.format("%.1f", confidence) + "% confidence")
                .build();
    }

    private BedScoreDto scoreBed(Bed bed, Patient patient) {
        double score = 0;
        List<String> reasons = new ArrayList<>();

        if (patient.getIcuRequired() && bed.getBedType() == BedType.ICU) {
            score += 30;
            reasons.add("ICU bed matches ICU requirement");
        } else if (!patient.getIcuRequired() && bed.getBedType() != BedType.ICU) {
            score += 15;
            reasons.add("Appropriate non-ICU bed");
        }

        if (patient.getIsolationRequired() && bed.getBedType() == BedType.ISOLATION) {
            score += 25;
            reasons.add("Isolation bed for infection control");
        }

        if (patient.getEmergency()) {
            score += 20;
            reasons.add("Emergency patient priority");
            Ward ward = bed.getWard();
            if (ward != null && ward.getWardType() == WardType.EMERGENCY) {
                score += 10;
                reasons.add("Emergency ward proximity");
            }
        }

        int age = patient.getAge();
        if (age < 18 && bed.getBedType() == BedType.PEDIATRIC) {
            score += 20;
            reasons.add("Pediatric bed for child patient");
        }

        if (age >= 65) {
            Ward ward = bed.getWard();
            if (ward != null && ward.getNurseStationDistance() <= 20) {
                score += 10;
                reasons.add("Close to nurse station for senior citizen");
            }
        }

        Ward ward = bed.getWard();
        if (ward != null) {
            int distance = ward.getNurseStationDistance();
            score += Math.max(0, 15 - (distance / 10.0));
            reasons.add("Nurse station distance: " + distance + "m");
        }

        if (patient.getRequiredEquipment() != null && !patient.getRequiredEquipment().isBlank()) {
            Set<String> required = Arrays.stream(patient.getRequiredEquipment().split(","))
                    .map(String::trim)
                    .map(String::toUpperCase)
                    .collect(Collectors.toSet());
            long matched = bed.getEquipment().stream()
                    .filter(e -> required.contains(e.getEquipmentType().name()))
                    .count();
            if (matched > 0) {
                score += matched * 8;
                reasons.add("Equipment match: " + matched + " items");
            }
        }

        if (patient.getDoctorSpecialty() != null && ward != null) {
            if (ward.getWardType().name().contains(patient.getDoctorSpecialty().toUpperCase().substring(0,
                    Math.min(4, patient.getDoctorSpecialty().length())))) {
                score += 8;
                reasons.add("Ward matches doctor specialty");
            }
        }

        score += (10 - patient.getPriority().getRank());

        return BedScoreDto.builder()
                .bedId(bed.getId())
                .bedNumber(bed.getBedNumber())
                .wardName(ward != null ? ward.getName() : "Unknown")
                .roomNumber(bed.getRoom().getRoomNumber())
                .score(score)
                .reasoning(String.join("; ", reasons))
                .build();
    }

    @Override
    public String getStrategyName() {
        return "INTELLIGENT_MULTI_FACTOR";
    }
}
