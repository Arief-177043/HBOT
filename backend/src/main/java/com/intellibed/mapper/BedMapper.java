package com.intellibed.mapper;

import com.intellibed.dto.*;
import com.intellibed.entity.*;
import org.mapstruct.*;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface BedMapper {

    @Mapping(target = "roomId", source = "room.id")
    @Mapping(target = "roomNumber", source = "room.roomNumber")
    @Mapping(target = "wardId", source = "room.ward.id")
    @Mapping(target = "wardName", source = "room.ward.name")
    @Mapping(target = "floorName", source = "room.ward.floor.name")
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", expression = "java(bed.getPatient() != null ? bed.getPatient().getFullName() : null)")
    @Mapping(target = "reservationId", expression = "java(activeReservationId(bed))")
    @Mapping(target = "reservationPatientName", expression = "java(activeReservationPatientName(bed))")
    BedDto toDto(Bed bed);

    List<BedDto> toDtoList(List<Bed> beds);

    default UUID activeReservationId(Bed bed) {
        if (bed.getReservations() == null) return null;
        return bed.getReservations().stream()
                .filter(r -> r.getStatus() == com.intellibed.enums.ReservationStatus.ACTIVE)
                .map(Reservation::getId)
                .findFirst().orElse(null);
    }

    default String activeReservationPatientName(Bed bed) {
        if (bed.getReservations() == null) return null;
        return bed.getReservations().stream()
                .filter(r -> r.getStatus() == com.intellibed.enums.ReservationStatus.ACTIVE)
                .map(r -> r.getPatient().getFullName())
                .findFirst().orElse(null);
    }
}
