package com.intellibed.mapper;

import com.intellibed.dto.*;
import com.intellibed.entity.*;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AdmissionMapper {

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", expression = "java(admission.getPatient().getFullName())")
    @Mapping(target = "bedId", source = "bed.id")
    @Mapping(target = "bedNumber", source = "bed.bedNumber")
    @Mapping(target = "wardName", source = "bed.room.ward.name")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", expression = "java(admission.getDoctor() != null ? admission.getDoctor().getFullName() : null)")
    AdmissionDto toDto(Admission admission);

    List<AdmissionDto> toDtoList(List<Admission> admissions);
}
