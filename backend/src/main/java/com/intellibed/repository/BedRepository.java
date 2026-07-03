package com.intellibed.repository;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.BedType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BedRepository extends JpaRepository<Bed, UUID> {

    @Query("SELECT b FROM Bed b JOIN FETCH b.room r JOIN FETCH r.ward w WHERE b.id = :id")
    Optional<Bed> findByIdWithDetails(@Param("id") UUID id);

    @Query("SELECT b FROM Bed b JOIN FETCH b.room r JOIN FETCH r.ward w LEFT JOIN FETCH b.patient LEFT JOIN FETCH b.equipment LEFT JOIN FETCH b.reservations res LEFT JOIN FETCH res.patient")
    List<Bed> findAllWithDetails();

    List<Bed> findByStatus(BedStatus status);

    List<Bed> findByBedType(BedType bedType);

    boolean existsByRoomIdAndBedNumber(UUID roomId, String bedNumber);

    @Query("SELECT b FROM Bed b JOIN b.room r WHERE r.ward.id = :wardId")
    List<Bed> findByWardId(@Param("wardId") UUID wardId);

    @Query("SELECT COUNT(b) FROM Bed b WHERE b.status = :status")
    long countByStatus(@Param("status") BedStatus status);

    @Query("SELECT b FROM Bed b JOIN FETCH b.room r JOIN FETCH r.ward w WHERE b.status = :status")
    List<Bed> findAvailableBeds(@Param("status") BedStatus status);

    @Query("SELECT b FROM Bed b JOIN b.room r WHERE r.ward.id = :wardId AND b.bedNumber LIKE %:query%")
    List<Bed> searchByWardAndBedNumber(@Param("wardId") UUID wardId, @Param("query") String query);
}
