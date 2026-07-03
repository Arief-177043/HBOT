package com.intellibed.controller;

import com.intellibed.dto.*;
import com.intellibed.enums.BedStatus;
import com.intellibed.service.AdmissionService;
import com.intellibed.service.BedService;
import com.intellibed.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/beds")
@RequiredArgsConstructor
@Tag(name = "Beds", description = "Bed management endpoints")
public class BedController {

    private final BedService bedService;
    private final PatientService patientService;

    @GetMapping
    @Operation(summary = "Get all beds with optional filters")
    public ResponseEntity<List<BedDto>> getAllBeds(
            @RequestParam(required = false) BedStatus status,
            @RequestParam(required = false) UUID wardId,
            @RequestParam(required = false) String equipment) {
        return ResponseEntity.ok(bedService.getAllBeds(status, wardId, equipment));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bed by ID")
    public ResponseEntity<BedDto> getBed(@PathVariable UUID id) {
        return ResponseEntity.ok(bedService.getBedById(id));
    }

    @GetMapping("/ward-map")
    @Operation(summary = "Get beds grouped by ward")
    public ResponseEntity<Map<UUID, List<BedDto>>> getBedsByWard() {
        return ResponseEntity.ok(bedService.getBedsByWard());
    }

    @GetMapping("/status-breakdown")
    @Operation(summary = "Get bed status breakdown")
    public ResponseEntity<Map<String, Integer>> getStatusBreakdown() {
        var breakdown = bedService.getStatusBreakdown();
        Map<String, Integer> result = new LinkedHashMap<>();
        breakdown.forEach((k, v) -> result.put(k.name(), v));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/recommend/{patientId}")
    @Operation(summary = "Get intelligent bed allocation recommendation")
    public ResponseEntity<AllocationResultDto> recommendBed(@PathVariable UUID patientId) {
        return ResponseEntity.ok(bedService.recommendBed(patientService.getEntity(patientId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new bed")
    public ResponseEntity<BedDto> createBed(
            @RequestParam UUID roomId,
            @RequestParam String bedNumber,
            @RequestParam com.intellibed.enums.BedType bedType) {
        return ResponseEntity.ok(bedService.createBed(roomId, bedNumber, bedType));
    }
}
