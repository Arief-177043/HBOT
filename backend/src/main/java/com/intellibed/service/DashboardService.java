package com.intellibed.service;

import com.intellibed.dto.*;
import com.intellibed.entity.AuditLog;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Ward;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.PatientPriority;
import com.intellibed.repository.AdmissionRepository;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final AdmissionRepository admissionRepository;
    private final WaitingQueueService waitingQueueService;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        long total = bedRepository.count();
        long free = bedRepository.countByStatus(BedStatus.FREE);
        long occupied = bedRepository.countByStatus(BedStatus.OCCUPIED);
        long reserved = bedRepository.countByStatus(BedStatus.RESERVED);
        long cleaning = bedRepository.countByStatus(BedStatus.CLEANING)
                + bedRepository.countByStatus(BedStatus.DISINFECTING)
                + bedRepository.countByStatus(BedStatus.INSPECTION);
        long maintenance = bedRepository.countByStatus(BedStatus.MAINTENANCE);

        double occupancy = total > 0 ? ((double) (occupied + reserved) / total) * 100 : 0;

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long todayAdmissions = admissionRepository.countAdmissionsBetween(startOfDay, endOfDay);
        long todayDischarges = admissionRepository.countDischargesBetween(startOfDay, endOfDay);

        long emergencyPatients = patientRepository.findByInWaitingQueueTrue().stream()
                .filter(p -> p.getPriority() == PatientPriority.EMERGENCY || Boolean.TRUE.equals(p.getEmergency()))
                .count();

        Map<String, Long> wardOccupancy = new LinkedHashMap<>();
        List<Bed> allBeds = bedRepository.findAllWithDetails();
        Map<UUID, List<Bed>> byWard = allBeds.stream()
                .filter(b -> b.getWard() != null)
                .collect(Collectors.groupingBy(b -> b.getWard().getId()));

        for (Map.Entry<UUID, List<Bed>> entry : byWard.entrySet()) {
            Ward ward = entry.getValue().get(0).getWard();
            long wardOccupied = entry.getValue().stream()
                    .filter(b -> b.getStatus() == BedStatus.OCCUPIED || b.getStatus() == BedStatus.RESERVED)
                    .count();
            wardOccupancy.put(ward.getName(), wardOccupied);
        }

        EnumMap<BedStatus, Integer> breakdown = new EnumMap<>(BedStatus.class);
        for (BedStatus status : BedStatus.values()) {
            breakdown.put(status, (int) bedRepository.countByStatus(status));
        }

        Map<String, Integer> statusMap = new LinkedHashMap<>();
        breakdown.forEach((k, v) -> statusMap.put(k.name(), v));

        List<ActivityFeedDto> activity = auditService.getRecentLogs().stream()
                .sorted(Comparator.comparing(AuditLog::getCreatedAt).reversed())
                .limit(20)
                .map(log -> ActivityFeedDto.builder()
                        .action(log.getAction().name())
                        .description(log.getDescription())
                        .username(log.getUsername())
                        .timestamp(log.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return DashboardStatsDto.builder()
                .totalBeds(total)
                .freeBeds(free)
                .occupiedBeds(occupied)
                .reservedBeds(reserved)
                .cleaningBeds(cleaning)
                .maintenanceBeds(maintenance)
                .hospitalOccupancy(Math.round(occupancy * 10) / 10.0)
                .patientsWaiting(waitingQueueService.getQueueSize())
                .emergencyPatients(emergencyPatients)
                .todayAdmissions(todayAdmissions)
                .todayDischarges(todayDischarges)
                .wardOccupancy(wardOccupancy)
                .statusBreakdown(statusMap)
                .recentActivity(activity)
                .build();
    }
}
