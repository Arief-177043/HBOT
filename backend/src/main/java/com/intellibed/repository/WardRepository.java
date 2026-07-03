package com.intellibed.repository;

import com.intellibed.entity.Ward;
import com.intellibed.enums.WardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WardRepository extends JpaRepository<Ward, UUID> {
    List<Ward> findByFloorId(UUID floorId);
    List<Ward> findByWardType(WardType wardType);
}
