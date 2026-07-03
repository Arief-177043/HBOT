package com.intellibed.mapper;

import com.intellibed.dto.*;
import com.intellibed.entity.*;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    @Mapping(target = "age", expression = "java(patient.getAge())")
    @Mapping(target = "fullName", expression = "java(patient.getFullName())")
    PatientDto toDto(Patient patient);

    Patient toEntity(PatientDto dto);

    List<PatientDto> toDtoList(List<Patient> patients);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(PatientDto dto, @MappingTarget Patient patient);
}
