package com.intellibed.repository;

import com.intellibed.entity.Reservation;
import com.intellibed.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    List<Reservation> findByStatus(ReservationStatus status);
    Optional<Reservation> findByBedIdAndStatus(UUID bedId, ReservationStatus status);
    Optional<Reservation> findByPatientIdAndStatus(UUID patientId, ReservationStatus status);
    boolean existsByBedIdAndStatus(UUID bedId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'ACTIVE' AND r.expiresAt <= :now")
    List<Reservation> findExpiredReservations(@Param("now") LocalDateTime now);
}
