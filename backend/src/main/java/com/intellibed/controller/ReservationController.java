package com.intellibed.controller;

import com.intellibed.dto.ReservationDto;
import com.intellibed.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Bed reservation endpoints")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    @Operation(summary = "Get active reservations")
    public ResponseEntity<List<ReservationDto>> getActive() {
        return ResponseEntity.ok(reservationService.getActiveReservations());
    }

    @GetMapping("/history")
    @Operation(summary = "Get reservation history")
    public ResponseEntity<List<ReservationDto>> getHistory() {
        return ResponseEntity.ok(reservationService.getHistory());
    }

    @PostMapping
    @Operation(summary = "Create bed reservation")
    public ResponseEntity<ReservationDto> create(
            @RequestParam UUID bedId,
            @RequestParam UUID patientId,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(bedId, patientId, user.getUsername(), notes));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel reservation")
    public ResponseEntity<Void> cancel(@PathVariable UUID id, @AuthenticationPrincipal UserDetails user) {
        reservationService.cancelReservation(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
