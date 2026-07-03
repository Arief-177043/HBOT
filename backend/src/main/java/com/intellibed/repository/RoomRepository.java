package com.intellibed.repository;

import com.intellibed.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
    List<Room> findByWardId(UUID wardId);
    boolean existsByWardIdAndRoomNumber(UUID wardId, String roomNumber);
}
