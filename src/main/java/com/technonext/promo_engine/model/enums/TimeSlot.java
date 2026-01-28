package com.technonext.promo_engine.model.enums;

import lombok.Getter;

import java.time.LocalTime;

@Getter
public enum TimeSlot {
    MIDNIGHT(LocalTime.of(0, 0), LocalTime.of(6, 0)),
    MORNING(LocalTime.of(6, 0), LocalTime.of(12, 0)),
    AFTERNOON(LocalTime.of(12, 0), LocalTime.of(18, 0)),
    EVENING(LocalTime.of(18, 0), LocalTime.of(23, 59, 59)),
    ALL_DAY(LocalTime.of(0, 0), LocalTime.of(23, 59, 59)),
    CUSTOM(null, null); // For custom time ranges

    private final LocalTime startTime;
    private final LocalTime endTime;

    TimeSlot(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

}
