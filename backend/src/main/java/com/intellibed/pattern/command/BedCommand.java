package com.intellibed.pattern.command;

import com.intellibed.entity.Admission;

/**
 * Command Pattern - Encapsulates admission/discharge operations.
 */
public interface BedCommand {
    Admission execute();
    void undo();
    String getDescription();
}
