package com.intellibed.mapper;

import com.intellibed.dto.EquipmentDto;
import com.intellibed.dto.ReservationDto;
import com.intellibed.dto.UserProfileDto;
import com.intellibed.entity.Equipment;
import com.intellibed.entity.Reservation;
import com.intellibed.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommonMapper {

    EquipmentDto toDto(Equipment equipment);

    List<EquipmentDto> toEquipmentDtoList(List<Equipment> equipment);

    @Mapping(target = "bedId", source = "bed.id")
    @Mapping(target = "bedNumber", source = "bed.bedNumber")
    @Mapping(target = "wardName", source = "bed.room.ward.name")
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", expression = "java(reservation.getPatient().getFullName())")
    ReservationDto toDto(Reservation reservation);

    List<ReservationDto> toReservationDtoList(List<Reservation> reservations);

    UserProfileDto toProfileDto(User user);
}
