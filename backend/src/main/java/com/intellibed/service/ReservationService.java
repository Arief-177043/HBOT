package com.intellibed.service;

import com.intellibed.dto.ReservationDto;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.entity.Reservation;
import com.intellibed.entity.User;
import com.intellibed.enums.AuditAction;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.ReservationStatus;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.mapper.CommonMapper;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.pattern.singleton.AppConfiguration;
import com.intellibed.pattern.state.BedStateContext;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.PatientRepository;
import com.intellibed.repository.ReservationRepository;
import com.intellibed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final CommonMapper commonMapper;
    private final BedStateContext bedStateContext;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;
    private final AppConfiguration appConfiguration;

    private final Set<UUID> activeReservationIds = new HashSet<>();

    @Transactional
    public ReservationDto createReservation(UUID bedId, UUID patientId, String username, String notes) {
        Bed bed = bedRepository.findByIdWithDetails(bedId)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));

        if (bed.getStatus() != BedStatus.FREE) {
            throw new IntelliBedException("Cannot reserve occupied or unavailable bed", HttpStatus.BAD_REQUEST);
        }

        if (reservationRepository.existsByBedIdAndStatus(bedId, ReservationStatus.ACTIVE)) {
            throw new IntelliBedException("Bed already has active reservation", HttpStatus.BAD_REQUEST);
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IntelliBedException("Patient not found", HttpStatus.NOT_FOUND));

        reservationRepository.findByPatientIdAndStatus(patientId, ReservationStatus.ACTIVE)
                .ifPresent(r -> {
                    throw new IntelliBedException("Patient already has active reservation", HttpStatus.BAD_REQUEST);
                });

        User reservedBy = userRepository.findByUsername(username).orElse(null);
        LocalDateTime now = LocalDateTime.now();

        bedStateContext.reserve(bed);
        bedRepository.save(bed);

        Reservation reservation = Reservation.builder()
                .bed(bed)
                .patient(patient)
                .reservedBy(reservedBy)
                .reservedAt(now)
                .expiresAt(now.plusMinutes(appConfiguration.getReservationExpiryMinutes()))
                .notes(notes)
                .status(ReservationStatus.ACTIVE)
                .build();

        reservation = reservationRepository.save(reservation);
        activeReservationIds.add(reservation.getId());

        auditService.log(AuditAction.RESERVATION, "Reservation", reservation.getId(), username,
                "Bed " + bed.getBedNumber() + " reserved for " + patient.getFullName(),
                BedStatus.FREE.name(), BedStatus.RESERVED.name());

        eventPublisher.publishBedUpdate(bed);
        return commonMapper.toDto(reservation);
    }

    @Transactional
    public void cancelReservation(UUID reservationId, String username) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IntelliBedException("Reservation not found", HttpStatus.NOT_FOUND));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IntelliBedException("Reservation is not active", HttpStatus.BAD_REQUEST);
        }

        Bed bed = reservation.getBed();
        bedStateContext.releaseReservation(bed);
        bedRepository.save(bed);

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        activeReservationIds.remove(reservationId);

        auditService.log(AuditAction.RESERVATION, "Reservation", reservationId, username,
                "Reservation cancelled", ReservationStatus.ACTIVE.name(), ReservationStatus.CANCELLED.name());

        eventPublisher.publishBedUpdate(bed);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getActiveReservations() {
        return commonMapper.toReservationDtoList(
                reservationRepository.findByStatus(ReservationStatus.ACTIVE));
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getHistory() {
        return commonMapper.toReservationDtoList(reservationRepository.findAll());
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void expireReservations() {
        List<Reservation> expired = reservationRepository.findExpiredReservations(LocalDateTime.now());
        for (Reservation reservation : expired) {
            Bed bed = reservation.getBed();
            bedStateContext.releaseReservation(bed);
            bedRepository.save(bed);

            reservation.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);
            activeReservationIds.remove(reservation.getId());

            eventPublisher.publishNotification("Reservation Expiring",
                    "Reservation for bed " + bed.getBedNumber() + " has expired");
            eventPublisher.publishBedUpdate(bed);
        }
    }
}
