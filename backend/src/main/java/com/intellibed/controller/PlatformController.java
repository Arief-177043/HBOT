package com.intellibed.controller;

import com.intellibed.dto.*;
import com.intellibed.entity.CleaningLog;
import com.intellibed.entity.MaintenanceLog;
import com.intellibed.entity.Notification;
import com.intellibed.entity.Patient;
import com.intellibed.service.*;
import com.intellibed.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Platform", description = "Dashboard, analytics, and platform endpoints")
public class PlatformController {

    private final DashboardService dashboardService;
    private final AnalyticsService analyticsService;
    private final PredictionService predictionService;
    private final HospitalService hospitalService;
    private final SearchService searchService;
    private final WaitingQueueService waitingQueueService;
    private final CleaningService cleaningService;
    private final MaintenanceService maintenanceService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get real-time dashboard statistics")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get analytics data")
    public ResponseEntity<AnalyticsDto> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }

    @GetMapping("/predictions")
    @Operation(summary = "Get predictive analytics")
    public ResponseEntity<PredictionDto> getPredictions() {
        return ResponseEntity.ok(predictionService.getPredictions());
    }

    @GetMapping("/hospital/layout")
    @Operation(summary = "Get hospital digital twin layout")
    public ResponseEntity<HospitalLayoutDto> getHospitalLayout() {
        return ResponseEntity.ok(hospitalService.getHospitalLayout());
    }

    @GetMapping("/search")
    @Operation(summary = "Global search across patients, beds, wards, equipment")
    public ResponseEntity<Map<String, Object>> search(@RequestParam String q) {
        return ResponseEntity.ok(searchService.globalSearch(q));
    }

    @GetMapping("/waiting-queue")
    @Operation(summary = "Get patients in waiting queue")
    public ResponseEntity<List<Patient>> getWaitingQueue() {
        return ResponseEntity.ok(waitingQueueService.getWaitingPatients());
    }

    @GetMapping("/cleaning/pending")
    @Operation(summary = "Get pending cleaning tasks")
    public ResponseEntity<List<CleaningLog>> getPendingCleaning() {
        return ResponseEntity.ok(cleaningService.getPendingCleaning());
    }

    @GetMapping("/cleaning/logs")
    @Operation(summary = "Get all cleaning logs")
    public ResponseEntity<List<CleaningLog>> getCleaningLogs() {
        return ResponseEntity.ok(cleaningService.getAllLogs());
    }

    @GetMapping("/cleaning/average-duration")
    @Operation(summary = "Get average cleaning duration")
    public ResponseEntity<Double> getAverageCleaningDuration() {
        return ResponseEntity.ok(cleaningService.getAverageCleaningDuration());
    }

    @PostMapping("/cleaning/{bedId}/start")
    @Operation(summary = "Start bed cleaning")
    public ResponseEntity<CleaningLog> startCleaning(@PathVariable UUID bedId) {
        return ResponseEntity.ok(cleaningService.startCleaning(bedId));
    }

    @PostMapping("/cleaning/{bedId}/disinfect")
    @Operation(summary = "Start disinfection")
    public ResponseEntity<CleaningLog> startDisinfecting(@PathVariable UUID bedId) {
        return ResponseEntity.ok(cleaningService.startDisinfecting(bedId));
    }

    @PostMapping("/cleaning/{bedId}/inspect")
    @Operation(summary = "Start inspection")
    public ResponseEntity<CleaningLog> startInspection(@PathVariable UUID bedId) {
        return ResponseEntity.ok(cleaningService.startInspection(bedId));
    }

    @PostMapping("/cleaning/{bedId}/complete")
    @Operation(summary = "Complete cleaning workflow")
    public ResponseEntity<CleaningLog> completeCleaning(@PathVariable UUID bedId) {
        return ResponseEntity.ok(cleaningService.completeCleaning(bedId));
    }

    @GetMapping("/maintenance/pending")
    @Operation(summary = "Get pending maintenance tasks")
    public ResponseEntity<List<MaintenanceLog>> getPendingMaintenance() {
        return ResponseEntity.ok(maintenanceService.getPendingMaintenance());
    }

    @GetMapping("/maintenance/history")
    @Operation(summary = "Get maintenance history")
    public ResponseEntity<List<MaintenanceLog>> getMaintenanceHistory() {
        return ResponseEntity.ok(maintenanceService.getHistory());
    }

    @PostMapping("/maintenance/{bedId}/start")
    @Operation(summary = "Start bed maintenance")
    public ResponseEntity<MaintenanceLog> startMaintenance(
            @PathVariable UUID bedId,
            @RequestParam String reason,
            @RequestParam(required = false) LocalDateTime expectedCompletion) {
        return ResponseEntity.ok(maintenanceService.startMaintenance(bedId, reason, expectedCompletion));
    }

    @PostMapping("/maintenance/{bedId}/complete")
    @Operation(summary = "Complete maintenance")
    public ResponseEntity<MaintenanceLog> completeMaintenance(
            @PathVariable UUID bedId,
            @RequestParam String resolution) {
        return ResponseEntity.ok(maintenanceService.completeMaintenance(bedId, resolution));
    }

    @GetMapping("/notifications")
    @Operation(summary = "Get user notifications")
    public ResponseEntity<List<Notification>> getNotifications() {
        return ResponseEntity.ok(notificationService.getUserNotifications(securityUtils.getCurrentUserId()));
    }

    @PatchMapping("/notifications/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<Void> markNotificationRead(@PathVariable UUID id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Get audit logs")
    public ResponseEntity<Page<com.intellibed.entity.AuditLog>> getAuditLogs(Pageable pageable) {
        return ResponseEntity.ok(auditService.getAuditLogs(pageable));
    }
}
