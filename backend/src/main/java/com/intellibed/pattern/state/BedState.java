package com.intellibed.pattern.state;

import com.intellibed.entity.Bed;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.CleaningStatus;
import com.intellibed.exception.IntelliBedException;
import org.springframework.http.HttpStatus;

/**
 * State Pattern - Manages bed lifecycle transitions.
 */
public interface BedState {
    void occupy(Bed bed);
    void discharge(Bed bed);
    void reserve(Bed bed);
    void startCleaning(Bed bed);
    void startDisinfecting(Bed bed);
    void startInspection(Bed bed);
    void completeCleaning(Bed bed);
    void startMaintenance(Bed bed, String reason);
    void completeMaintenance(Bed bed);
    void block(Bed bed);
    BedStatus getStatus();
}
