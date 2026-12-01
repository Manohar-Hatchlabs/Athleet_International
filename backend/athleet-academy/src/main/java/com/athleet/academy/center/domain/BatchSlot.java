package com.athleet.academy.center.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcType;
import org.hibernate.type.descriptor.jdbc.LocalTimeJdbcType;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * One training day with its timing (Acadware: Training Days + Timings "Monday 16:00 to 17:00").
 * The times are wall-clock times at the academy, so they are stored exactly as entered: {@link LocalTimeJdbcType} passes the
 * {@code LocalTime} to the driver unchanged, instead of shifting it through {@code hibernate.jdbc.time_zone} (UTC), which is
 * meant for instants. Without this, 16:00 was stored as 10:30 and would move if the server's time zone changed.
 */
@Embeddable
public class BatchSlot {

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    @JdbcType(LocalTimeJdbcType.class)
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @JdbcType(LocalTimeJdbcType.class)
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    protected BatchSlot() {
    }

    public BatchSlot(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
}
