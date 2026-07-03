package com.intellibed.pattern.factory;

import com.intellibed.entity.Bed;
import com.intellibed.entity.Room;
import com.intellibed.enums.BedStatus;
import com.intellibed.enums.BedType;
import com.intellibed.enums.CleaningStatus;
import org.springframework.stereotype.Component;

/**
 * Factory Pattern - Creates bed instances based on bed type.
 */
@Component
public class BedFactory {

    public Bed createBed(Room room, String bedNumber, BedType bedType) {
        Bed.BedBuilder builder = Bed.builder()
                .room(room)
                .bedNumber(bedNumber)
                .bedType(bedType)
                .status(BedStatus.FREE)
                .cleaningStatus(CleaningStatus.COMPLETED);

        return switch (bedType) {
            case ICU -> builder.bedType(BedType.ICU).build();
            case PEDIATRIC -> builder.bedType(BedType.PEDIATRIC).build();
            case MATERNITY -> builder.bedType(BedType.MATERNITY).build();
            case ISOLATION -> builder.bedType(BedType.ISOLATION).build();
            case EMERGENCY -> builder.bedType(BedType.EMERGENCY).build();
            case PRIVATE -> builder.bedType(BedType.PRIVATE).build();
            case SEMI_PRIVATE -> builder.bedType(BedType.SEMI_PRIVATE).build();
            default -> builder.bedType(BedType.GENERAL).build();
        };
    }
}
