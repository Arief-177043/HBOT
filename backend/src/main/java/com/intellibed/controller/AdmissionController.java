package com.intellibed.controller;

import com.intellibed.dto.AdmissionDto;
import com.intellibed.service.AdmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admissions")
@RequiredArgsConstructor
@Tag(name = "Admissions", description = "Admission and discharge endpoints")
public class AdmissionController {

    private final AdmissionService admissionService;

    @GetMapping
    @Operation(summary = "Get active admissions")
    public ResponseEntity<List<AdmissionDto>> getActive() {
        return ResponseEntity.ok(admissionService.getActiveAdmissions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admission by ID")
    public ResponseEntity<AdmissionDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(admissionService.getById(id));
    }

    @PostMapping("/{id}/discharge")
    @Operation(summary = "Discharge patient")
    public ResponseEntity<AdmissionDto> discharge(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(admissionService.discharge(id, user.getUsername()));
    }
}
