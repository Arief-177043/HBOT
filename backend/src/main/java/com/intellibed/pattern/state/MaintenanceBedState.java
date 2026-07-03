package com.intellibed.pattern.state;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.CleaningStatus;
import com.intellibed.exception.IntelliBedException;
import org.springframework.http.HttpStatus;

public class MaintenanceBedState implements BedState {

    @Override
    public void occupy(Bed bed) {
        throw new IntelliBedException("Cannot allocate maintenance bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void discharge(Bed bed) {
        throw new IntelliBedException("Cannot discharge maintenance bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void reserve(Bed bed) {
        throw new IntelliBedException("Cannot reserve maintenance bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startCleaning(Bed bed) {
        throw new IntelliBedException("Cannot clean bed under maintenance", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startDisinfecting(Bed bed) {
        throw new IntelliBedException("Cannot disinfect bed under maintenance", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startInspection(Bed bed) {
        throw new IntelliBedException("Cannot inspect bed under maintenance", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void completeCleaning(Bed bed) {
        throw new IntelliBedException("Bed is not in cleaning", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startMaintenance(Bed bed, String reason) {
        bed.setMaintenanceReason(reason);
    }

    @Override
    public void completeMaintenance(Bed bed) {
        bed.setStatus(BedStatus.FREE);
        bed.setMaintenanceReason(null);
        bed.setMaintenanceExpectedCompletion(null);
        bed.setCleaningStatus(CleaningStatus.COMPLETED);
    }

    @Override
    public void block(Bed bed) {
        bed.setStatus(BedStatus.BLOCKED);
    }

    @Override
    public BedStatus getStatus() {
        return BedStatus.MAINTENANCE;
    }
}
