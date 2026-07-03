package com.intellibed.service;

import com.intellibed.dto.BedDto;
import com.intellibed.dto.EquipmentDto;
import com.intellibed.dto.PatientDto;
import com.intellibed.dto.UserProfileDto;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Ward;
import com.intellibed.mapper.BedMapper;
import com.intellibed.mapper.CommonMapper;
import com.intellibed.mapper.PatientMapper;
import com.intellibed.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final BedRepository bedRepository;
    private final WardRepository wardRepository;
    private final EquipmentRepository equipmentRepository;
    private final PatientMapper patientMapper;
    private final BedMapper bedMapper;
    private final CommonMapper commonMapper;

    @Transactional(readOnly = true)
    public Map<String, Object> globalSearch(String query) {
        if (query == null || query.isBlank()) {
            return Map.of("patients", List.of(), "doctors", List.of(), "beds", List.of(),
                    "wards", List.of(), "equipment", List.of());
        }

        List<PatientDto> patients = patientMapper.toDtoList(patientRepository.search(query));
        List<UserProfileDto> doctors = userRepository.search(query).stream()
                .map(commonMapper::toProfileDto).toList();
        List<BedDto> beds = bedRepository.findAllWithDetails().stream()
                .filter(b -> b.getBedNumber().toLowerCase().contains(query.toLowerCase())
                        || (b.getWard() != null && b.getWard().getName().toLowerCase().contains(query.toLowerCase())))
                .map(bedMapper::toDto).toList();
        List<Map<String, Object>> wards = wardRepository.findAll().stream()
                .filter(w -> w.getName().toLowerCase().contains(query.toLowerCase()))
                .map(w -> Map.<String, Object>of("id", w.getId(), "name", w.getName(), "type", w.getWardType()))
                .toList();
        List<EquipmentDto> equipment = commonMapper.toEquipmentDtoList(equipmentRepository.search(query));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("patients", patients);
        result.put("doctors", doctors);
        result.put("beds", beds);
        result.put("wards", wards);
        result.put("equipment", equipment);
        return result;
    }
}
