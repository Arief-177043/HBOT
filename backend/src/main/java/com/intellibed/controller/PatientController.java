package com.intellibed.controller;

import com.intellibed.dto.AdmissionDto;
import com.intellibed.dto.PatientDto;
import com.intellibed.service.AdmissionService;
import com.intellibed.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Patient management endpoints")
public class PatientController {

    private final PatientService patientService;
    private final AdmissionService admissionService;

    @GetMapping
    @Operation(summary = "Get all patients")
    public ResponseEntity<List<PatientDto>> getAll() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get patient by ID")
    public ResponseEntity<PatientDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(patientService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Register a new patient")
    public ResponseEntity<PatientDto> create(@Valid @RequestBody PatientDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.createPatient(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update patient")
    public ResponseEntity<PatientDto> update(@PathVariable UUID id, @Valid @RequestBody PatientDto dto) {
        return ResponseEntity.ok(patientService.updatePatient(id, dto));
    }

    @PostMapping("/{id}/admit")
    @Operation(summary = "Smart admit patient with intelligent bed allocation")
    public ResponseEntity<AdmissionDto> smartAdmit(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID doctorId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(admissionService.smartAdmit(id, doctorId, user.getUsername()));
    }

    @PostMapping("/{id}/admit/{bedId}")
    @Operation(summary = "Admit patient to specific bed")
    public ResponseEntity<AdmissionDto> admitToBed(
            @PathVariable UUID id,
            @PathVariable UUID bedId,
            @RequestParam(required = false) UUID doctorId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(admissionService.admitPatient(id, bedId, doctorId, user.getUsername()));
    }
}
