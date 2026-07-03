package com.intellibed.repository;

import com.intellibed.entity.CleaningLog;
import com.intellibed.enums.CleaningStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CleaningLogRepository extends JpaRepository<CleaningLog, UUID> {
    List<CleaningLog> findByBedIdOrderByStartedAtDesc(UUID bedId);
    List<CleaningLog> findByStatus(CleaningStatus status);

    @Query("SELECT AVG(c.durationMinutes) FROM CleaningLog c WHERE c.durationMinutes IS NOT NULL")
    Double findAverageCleaningDuration();
}
