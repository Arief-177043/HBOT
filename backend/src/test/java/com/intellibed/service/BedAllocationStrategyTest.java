package com.intellibed.service;

import com.intellibed.dto.AllocationResultDto;
import com.intellibed.entity.Bed;
import com.intellibed.entity.Patient;
import com.intellibed.entity.Room;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.BedType;
import com.intellibed.enums.PatientPriority;
import com.intellibed.pattern.strategy.IntelligentBedAllocationStrategy;
import com.intellibed.repository.BedRepository;
import com.intellibed.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BedAllocationStrategyTest {

    @Mock
    private BedRepository bedRepository;

    @InjectMocks
    private IntelligentBedAllocationStrategy strategy;

    @Test
    void allocateReturnsBestBedWhenAvailable() {
        Room room = Room.builder().roomNumber("R101").build();
        Bed icuBed = Bed.builder()
                .id(UUID.randomUUID())
                .bedNumber("ICU-1")
                .bedType(BedType.ICU)
                .status(BedStatus.FREE)
                .room(room)
                .build();

        when(bedRepository.findAvailableBeds(BedStatus.FREE)).thenReturn(List.of(icuBed));

        Patient patient = Patient.builder()
                .firstName("Test").lastName("Patient")
                .mrn("MRN-TEST")
                .dateOfBirth(LocalDate.of(1980, 1, 1))
                .icuRequired(true)
                .emergency(true)
                .priority(PatientPriority.EMERGENCY)
                .disease("Critical")
                .build();

        AllocationResultDto result = strategy.allocate(patient);

        assertTrue(result.isSuccess());
        assertEquals(icuBed.getId(), result.getBedId());
        assertNotNull(result.getConfidenceScore());
    }

    @Test
    void allocateReturnsFailureWhenNoBeds() {
        when(bedRepository.findAvailableBeds(BedStatus.FREE)).thenReturn(List.of());

        Patient patient = Patient.builder()
                .firstName("Test").lastName("Patient")
                .mrn("MRN-TEST2")
                .dateOfBirth(LocalDate.of(1990, 5, 5))
                .disease("Flu")
                .build();

        AllocationResultDto result = strategy.allocate(patient);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("waiting queue"));
    }
}
