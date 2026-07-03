package com.intellibed.service;

import com.intellibed.entity.Bed;
import com.intellibed.entity.CleaningLog;
import com.intellibed.entity.User;
import com.intellibed.enums.AuditAction;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.CleaningStatus;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.CleaningLogRepository;
import com.intellibed.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CleaningService {

    private final CleaningLogRepository cleaningLogRepository;
    private final BedRepository bedRepository;
    private final BedStateContext bedStateContext;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<CleaningLog> getPendingCleaning() {
        return cleaningLogRepository.findByStatus(CleaningStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<CleaningLog> getAllLogs() {
        return cleaningLogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Double getAverageCleaningDuration() {
        Double avg = cleaningLogRepository.findAverageCleaningDuration();
        return avg != null ? avg : 0.0;
    }

    @Transactional
    public CleaningLog startCleaning(UUID bedId) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));

        if (bed.getStatus() != BedStatus.CLEANING && bed.getStatus() != BedStatus.FREE) {
            bedStateContext.startCleaning(bed);
        }

        User cleaner = securityUtils.getCurrentUser();
        CleaningLog log = CleaningLog.builder()
                .bed(bed)
                .cleaner(cleaner)
                .status(CleaningStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        bedRepository.save(bed);
        log = cleaningLogRepository.save(log);

        auditService.log(AuditAction.CLEANING, "Bed", bedId, cleaner.getUsername(),
                "Cleaning started for bed " + bed.getBedNumber(), null, CleaningStatus.IN_PROGRESS.name());

        eventPublisher.publishBedUpdate(bed);
        return log;
    }

    @Transactional
    public CleaningLog startDisinfecting(UUID bedId) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));
        bedStateContext.startDisinfecting(bed);
        bedRepository.save(bed);

        CleaningLog log = getOrCreateLog(bed);
        log.setStatus(CleaningStatus.DISINFECTING);
        return cleaningLogRepository.save(log);
    }

    @Transactional
    public CleaningLog startInspection(UUID bedId) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));
        bedStateContext.startInspection(bed);
        bedRepository.save(bed);

        CleaningLog log = getOrCreateLog(bed);
        log.setStatus(CleaningStatus.INSPECTION);
        return cleaningLogRepository.save(log);
    }

    @Transactional
    public CleaningLog completeCleaning(UUID bedId) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));
        bedStateContext.completeCleaning(bed);
        bed.setLastCleanedAt(LocalDateTime.now());
        bedRepository.save(bed);

        CleaningLog log = getOrCreateLog(bed);
        log.setStatus(CleaningStatus.COMPLETED);
        log.setCompletedAt(LocalDateTime.now());
        log.setDurationMinutes(ChronoUnit.MINUTES.between(log.getStartedAt(), log.getCompletedAt()));
        log.setDisinfectionCompleted(true);
        log = cleaningLogRepository.save(log);

        auditService.log(AuditAction.CLEANING, "Bed", bedId, securityUtils.getCurrentUser().getUsername(),
                "Cleaning completed for bed " + bed.getBedNumber(), null, BedStatus.FREE.name());

        eventPublisher.publishBedUpdate(bed);
        eventPublisher.publishNotification("Cleaning Complete", "Bed " + bed.getBedNumber() + " is now available");
        return log;
    }

    private CleaningLog getOrCreateLog(Bed bed) {
        List<CleaningLog> logs = cleaningLogRepository.findByBedIdOrderByStartedAtDesc(bed.getId());
        if (!logs.isEmpty() && logs.get(0).getCompletedAt() == null) {
            return logs.get(0);
        }
        return CleaningLog.builder()
                .bed(bed)
                .cleaner(securityUtils.getCurrentUser())
                .status(CleaningStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();
    }
}
