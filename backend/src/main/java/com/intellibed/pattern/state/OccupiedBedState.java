package com.intellibed.pattern.state;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.CleaningStatus;
import com.intellibed.exception.IntelliBedException;
import org.springframework.http.HttpStatus;

public class OccupiedBedState implements BedState {

    @Override
    public void occupy(Bed bed) {
        throw new IntelliBedException("Cannot admit to occupied bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void discharge(Bed bed) {
        bed.setPatient(null);
        bed.setStatus(BedStatus.CLEANING);
        bed.setCleaningStatus(CleaningStatus.PENDING);
    }

    @Override
    public void reserve(Bed bed) {
        throw new IntelliBedException("Cannot reserve occupied bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startCleaning(Bed bed) {
        bed.setStatus(BedStatus.CLEANING);
        bed.setCleaningStatus(CleaningStatus.IN_PROGRESS);
    }

    @Override
    public void startDisinfecting(Bed bed) {
        bed.setStatus(BedStatus.DISINFECTING);
        bed.setCleaningStatus(CleaningStatus.DISINFECTING);
    }

    @Override
    public void startInspection(Bed bed) {
        bed.setStatus(BedStatus.INSPECTION);
        bed.setCleaningStatus(CleaningStatus.INSPECTION);
    }

    @Override
    public void completeCleaning(Bed bed) {
        bed.setStatus(BedStatus.FREE);
        bed.setCleaningStatus(CleaningStatus.COMPLETED);
    }

    @Override
    public void startMaintenance(Bed bed, String reason) {
        throw new IntelliBedException("Cannot start maintenance on occupied bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void completeMaintenance(Bed bed) {
        throw new IntelliBedException("Bed is not under maintenance", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void block(Bed bed) {
        throw new IntelliBedException("Cannot block occupied bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public BedStatus getStatus() {
        return BedStatus.OCCUPIED;
    }
}
