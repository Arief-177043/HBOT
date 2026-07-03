package com.intellibed.pattern.strategy;

import com.intellibed.dto.AllocationResultDto;
import com.intellibed.entity.Patient;

/**
 * Strategy Pattern - Bed allocation strategy interface.
 */
public interface BedAllocationStrategy {
    AllocationResultDto allocate(Patient patient);
    String getStrategyName();
}
