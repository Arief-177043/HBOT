package com.intellibed.service;

import com.intellibed.entity.Bed;
import com.intellibed.entity.MaintenanceLog;
import com.intellibed.entity.User;
import com.intellibed.enums.AuditAction;
import com.intellibed.enums.BedStatus;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.MaintenanceLogRepository;
import com.intellibed.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceLogRepository maintenanceLogRepository;
    private final BedRepository bedRepository;
    private final BedStateContext bedStateContext;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<MaintenanceLog> getPendingMaintenance() {
        return maintenanceLogRepository.findByCompletedFalse();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceLog> getHistory() {
        return maintenanceLogRepository.findAll();
    }

    @Transactional
    public MaintenanceLog startMaintenance(UUID bedId, String reason, LocalDateTime expectedCompletion) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));

        if (bed.getStatus() == BedStatus.OCCUPIED) {
            throw new IntelliBedException("Cannot start maintenance on occupied bed", HttpStatus.BAD_REQUEST);
        }

        bedStateContext.startMaintenance(bed, reason);
        bed.setMaintenanceExpectedCompletion(expectedCompletion);
        bedRepository.save(bed);

        User engineer = securityUtils.getCurrentUser();
        MaintenanceLog log = MaintenanceLog.builder()
                .bed(bed)
                .engineer(engineer)
                .reason(reason)
                .startedAt(LocalDateTime.now())
                .expectedCompletion(expectedCompletion)
                .completed(false)
                .build();

        log = maintenanceLogRepository.save(log);

        auditService.log(AuditAction.MAINTENANCE, "Bed", bedId, engineer.getUsername(),
                "Maintenance started: " + reason, null, BedStatus.MAINTENANCE.name());

        eventPublisher.publishBedUpdate(bed);
        return log;
    }

    @Transactional
    public MaintenanceLog completeMaintenance(UUID bedId, String resolution) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));

        bedStateContext.completeMaintenance(bed);
        bedRepository.save(bed);

        List<MaintenanceLog> logs = maintenanceLogRepository.findByBedIdOrderByStartedAtDesc(bedId);
        MaintenanceLog log = logs.stream().filter(l -> !Boolean.TRUE.equals(l.getCompleted())).findFirst()
                .orElseThrow(() -> new IntelliBedException("No active maintenance log", HttpStatus.NOT_FOUND));

        log.setCompleted(true);
        log.setCompletedAt(LocalDateTime.now());
        log.setResolution(resolution);
        log = maintenanceLogRepository.save(log);

        auditService.log(AuditAction.MAINTENANCE, "Bed", bedId, securityUtils.getCurrentUser().getUsername(),
                "Maintenance completed", BedStatus.MAINTENANCE.name(), BedStatus.FREE.name());

        eventPublisher.publishBedUpdate(bed);
        eventPublisher.publishNotification("Maintenance Complete", "Bed " + bed.getBedNumber() + " maintenance completed");
        return log;
    }
}
