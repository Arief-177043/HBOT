package com.intellibed.dto;

import com.intellibed.enums.WardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WardLayoutDto {
    private UUID id;
    private String name;
    private WardType wardType;
    private Integer capacity;
    private List<RoomLayoutDto> rooms;
}
