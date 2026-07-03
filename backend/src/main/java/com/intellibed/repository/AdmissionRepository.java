package com.intellibed.repository;

import com.intellibed.entity.Admission;
import com.intellibed.enums.AdmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, UUID> {
    List<Admission> findByStatus(AdmissionStatus status);
    Optional<Admission> findByPatientIdAndStatus(UUID patientId, AdmissionStatus status);
    Optional<Admission> findByBedIdAndStatus(UUID bedId, AdmissionStatus status);

    @Query("SELECT a FROM Admission a WHERE a.admissionDate >= :start AND a.admissionDate < :end")
    List<Admission> findByAdmissionDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT a FROM Admission a WHERE a.dischargeDate >= :start AND a.dischargeDate < :end")
    List<Admission> findByDischargeDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.admissionDate >= :start AND a.admissionDate < :end")
    long countAdmissionsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.dischargeDate >= :start AND a.dischargeDate < :end")
    long countDischargesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
