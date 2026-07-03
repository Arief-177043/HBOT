package com.intellibed.pattern.state;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.CleaningStatus;
import com.intellibed.exception.IntelliBedException;
import org.springframework.http.HttpStatus;

public class ReservedBedState implements BedState {

    @Override
    public void occupy(Bed bed) {
        bed.setStatus(BedStatus.OCCUPIED);
    }

    @Override
    public void discharge(Bed bed) {
        throw new IntelliBedException("Cannot discharge reserved bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void reserve(Bed bed) {
        throw new IntelliBedException("Bed is already reserved", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startCleaning(Bed bed) {
        throw new IntelliBedException("Cannot clean reserved bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startDisinfecting(Bed bed) {
        throw new IntelliBedException("Cannot disinfect reserved bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startInspection(Bed bed) {
        throw new IntelliBedException("Cannot inspect reserved bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void completeCleaning(Bed bed) {
        throw new IntelliBedException("Bed is not in cleaning", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void startMaintenance(Bed bed, String reason) {
        throw new IntelliBedException("Cannot maintain reserved bed", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void completeMaintenance(Bed bed) {
        throw new IntelliBedException("Bed is not under maintenance", HttpStatus.BAD_REQUEST);
    }

    @Override
    public void block(Bed bed) {
        bed.setStatus(BedStatus.BLOCKED);
    }

    @Override
    public BedStatus getStatus() {
        return BedStatus.RESERVED;
    }
}
