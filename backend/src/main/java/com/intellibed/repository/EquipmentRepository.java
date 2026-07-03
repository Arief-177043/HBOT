package com.intellibed.repository;

import com.intellibed.entity.Equipment;
import com.intellibed.enums.EquipmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, UUID> {
    List<Equipment> findByEquipmentType(EquipmentType type);
    List<Equipment> findByAvailableTrue();
    List<Equipment> findByInUseTrue();

    @Query("SELECT e FROM Equipment e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(e.serialNumber) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Equipment> search(@Param("query") String query);
}
