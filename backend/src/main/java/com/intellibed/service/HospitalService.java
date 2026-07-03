package com.intellibed.service;

import com.intellibed.dto.*;
import com.intellibed.entity.*;
import com.intellibed.mapper.BedMapper;
import com.intellibed.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final BedMapper bedMapper;

    @Transactional(readOnly = true)
    public HospitalLayoutDto getHospitalLayout() {
        Hospital hospital = hospitalRepository.findAll().stream().findFirst()
                .orElse(null);
        if (hospital == null) {
            return HospitalLayoutDto.builder().floors(List.of()).build();
        }

        List<FloorLayoutDto> floors = hospital.getFloors().stream()
                .sorted(java.util.Comparator.comparing(Floor::getFloorNumber))
                .map(floor -> FloorLayoutDto.builder()
                        .id(floor.getId())
                        .floorNumber(floor.getFloorNumber())
                        .name(floor.getName())
                        .wards(floor.getWards().stream()
                                .map(ward -> WardLayoutDto.builder()
                                        .id(ward.getId())
                                        .name(ward.getName())
                                        .wardType(ward.getWardType())
                                        .capacity(ward.getCapacity())
                                        .rooms(ward.getRooms().stream()
                                                .map(room -> RoomLayoutDto.builder()
                                                        .id(room.getId())
                                                        .roomNumber(room.getRoomNumber())
                                                        .beds(bedMapper.toDtoList(room.getBeds()))
                                                        .build())
                                                .collect(Collectors.toList()))
                                        .build())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());

        return HospitalLayoutDto.builder()
                .hospitalId(hospital.getId())
                .hospitalName(hospital.getName())
                .floors(floors)
                .build();
    }

    @Transactional(readOnly = true)
    public Hospital getHospital(UUID id) {
        return hospitalRepository.findById(id).orElse(null);
    }
}
