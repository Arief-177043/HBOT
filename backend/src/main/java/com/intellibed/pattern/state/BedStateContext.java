package com.intellibed.pattern.state;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.exception.IntelliBedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class BedStateContext {

    private final Map<BedStatus, BedState> states = new EnumMap<>(BedStatus.class);

    public BedStateContext() {
        FreeBedState freeState = new FreeBedState();
        states.put(BedStatus.FREE, freeState);
        states.put(BedStatus.OCCUPIED, new OccupiedBedState());
        states.put(BedStatus.RESERVED, new ReservedBedState());
        states.put(BedStatus.CLEANING, new CleaningBedState());
        states.put(BedStatus.DISINFECTING, new CleaningBedState());
        states.put(BedStatus.INSPECTION, new CleaningBedState());
        states.put(BedStatus.MAINTENANCE, new MaintenanceBedState());
        states.put(BedStatus.BLOCKED, freeState);
    }

    public BedState getState(Bed bed) {
        BedState state = states.get(bed.getStatus());
        if (state == null) {
            throw new IntelliBedException("Unknown bed status: " + bed.getStatus(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return state;
    }

    public void occupy(Bed bed) {
        getState(bed).occupy(bed);
    }

    public void discharge(Bed bed) {
        getState(bed).discharge(bed);
    }

    public void reserve(Bed bed) {
        getState(bed).reserve(bed);
    }

    public void startCleaning(Bed bed) {
        getState(bed).startCleaning(bed);
    }

    public void startDisinfecting(Bed bed) {
        getState(bed).startDisinfecting(bed);
    }

    public void startInspection(Bed bed) {
        getState(bed).startInspection(bed);
    }

    public void completeCleaning(Bed bed) {
        getState(bed).completeCleaning(bed);
    }

    public void startMaintenance(Bed bed, String reason) {
        getState(bed).startMaintenance(bed, reason);
    }

    public void completeMaintenance(Bed bed) {
        getState(bed).completeMaintenance(bed);
    }

    public void releaseReservation(Bed bed) {
        bed.setStatus(BedStatus.FREE);
    }
}
