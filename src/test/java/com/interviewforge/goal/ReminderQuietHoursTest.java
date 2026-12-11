package com.interviewforge.goal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReminderQuietHoursTest {
    @Test
    void movesOvernightQuietHourDeliveryToTheNextMorning() {
        var preferences = new UserReminderPreferences(UUID.randomUUID(), Instant.EPOCH);
        preferences.update(true, "Asia/Kolkata", LocalTime.of(22, 0), LocalTime.of(7, 0), true, true, 7, Instant.EPOCH);
        Instant duringQuietHours = Instant.parse("2026-12-11T18:00:00Z"); // 23:30 local

        Instant scheduled = ReminderService.afterQuietHours(duringQuietHours, preferences, ZoneId.of("Asia/Kolkata"));

        assertEquals(Instant.parse("2026-12-12T01:30:00Z"), scheduled); // 07:00 local
    }

    @Test
    void leavesDeliveryTimeAloneOutsideQuietHours() {
        var preferences = new UserReminderPreferences(UUID.randomUUID(), Instant.EPOCH);
        preferences.update(true, "Asia/Kolkata", LocalTime.of(22, 0), LocalTime.of(7, 0), true, true, 7, Instant.EPOCH);
        Instant outsideQuietHours = Instant.parse("2026-12-11T08:00:00Z"); // 13:30 local

        assertEquals(outsideQuietHours,
                ReminderService.afterQuietHours(outsideQuietHours, preferences, ZoneId.of("Asia/Kolkata")));
    }
}
