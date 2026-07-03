package com.intellibed.service;

import com.intellibed.dto.AllocationResultDto;
import com.intellibed.dto.BedDto;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.entity.Room;
import com.intellibed.entity.Ward;
import com.intellibed.enums.BedStatus;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.mapper.BedMapper;
import com.intellibed.pattern.factory.BedFactory;
import com.intellibed.pattern.strategy.IntelligentBedAllocationStrategy;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.RoomRepository;
import com.intellibed.util.BedLruCache;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BedService {

    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;
    private final BedMapper bedMapper;
    private final BedLruCache bedLruCache;
    private final IntelligentBedAllocationStrategy allocationStrategy;
    private final BedFactory bedFactory;

    private final ConcurrentHashMap<String, Bed> bedLookupCache = new ConcurrentHashMap<>();
    private final Map<UUID, List<Bed>> wardBedMap = new HashMap<>();

    @Transactional(readOnly = true)
    public List<BedDto> getAllBeds(BedStatus status, UUID wardId, String equipment) {
        List<Bed> beds = bedRepository.findAllWithDetails();
        return beds.stream()
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> wardId == null || (b.getWard() != null && b.getWard().getId().equals(wardId)))
                .filter(b -> equipment == null || b.getEquipment().stream()
                        .anyMatch(e -> e.getEquipmentType().name().equalsIgnoreCase(equipment)))
                .map(bedMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BedDto getBedById(UUID id) {
        BedDto cached = bedLruCache.get(id);
        if (cached != null) {
            return cached;
        }
        Bed bed = bedRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));
        bedLruCache.put(bed);
        bedLookupCache.put(bed.getBedNumber(), bed);
        return bedMapper.toDto(bed);
    }

    @Transactional(readOnly = true)
    public Map<UUID, List<BedDto>> getBedsByWard() {
        refreshWardBedMap();
        Map<UUID, List<BedDto>> result = new HashMap<>();
        wardBedMap.forEach((wardId, beds) ->
                result.put(wardId, bedMapper.toDtoList(beds)));
        return result;
    }

    public void refreshWardBedMap() {
        List<Bed> allBeds = bedRepository.findAllWithDetails();
        wardBedMap.clear();
        for (Bed bed : allBeds) {
            Ward ward = bed.getWard();
            if (ward != null) {
                wardBedMap.computeIfAbsent(ward.getId(), k -> new ArrayList<>()).add(bed);
            }
        }
    }

    @Transactional(readOnly = true)
    public AllocationResultDto recommendBed(Patient patient) {
        return allocationStrategy.allocate(patient);
    }

    @Transactional(readOnly = true)
    public EnumMap<BedStatus, Integer> getStatusBreakdown() {
        EnumMap<BedStatus, Integer> breakdown = new EnumMap<>(BedStatus.class);
        for (BedStatus status : BedStatus.values()) {
            breakdown.put(status, (int) bedRepository.countByStatus(status));
        }
        return breakdown;
    }

    public Bed getBedEntity(UUID id) {
        return bedRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IntelliBedException("Bed not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public BedDto createBed(UUID roomId, String bedNumber, com.intellibed.enums.BedType bedType) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IntelliBedException("Room not found", HttpStatus.NOT_FOUND));

        Ward ward = room.getWard();
        long currentBeds = bedRepository.findByWardId(ward.getId()).size();
        if (currentBeds >= ward.getCapacity()) {
            throw new IntelliBedException("Ward capacity cannot exceed limit of " + ward.getCapacity(),
                    HttpStatus.BAD_REQUEST);
        }

        if (bedRepository.existsByRoomIdAndBedNumber(roomId, bedNumber)) {
            throw new IntelliBedException("Duplicate bed number not allowed in room", HttpStatus.BAD_REQUEST);
        }

        Bed newBed = bedFactory.createBed(room, bedNumber, bedType);
        newBed = bedRepository.save(newBed);
        bedLruCache.put(newBed);
        return bedMapper.toDto(newBed);
    }
}
