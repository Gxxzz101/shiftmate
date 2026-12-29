package com.example.shiftmate;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ShiftAvailabilityTest {
    @Test
    public void requiresAllPeriodsAndDaysOfTheJob() {
        boolean[][] availability = new boolean[8][3];
        availability[6][0] = true;
        availability[6][1] = true;
        availability[7][0] = true;

        assertFalse(ShiftAvailability.matches("Saturday, Sunday", "9:00 AM - 2:00 PM", availability));
        availability[7][1] = true;
        assertTrue(ShiftAvailability.matches("Saturday, Sunday", "9:00 AM - 2:00 PM", availability));
    }

    @Test
    public void reportsNoMatchForEmptyAvailabilityOrUnrecognisedShift() {
        boolean[][] availability = new boolean[8][3];
        assertFalse(ShiftAvailability.matches("Monday", "Afternoon", availability));
        availability[1][1] = true;
        assertTrue(ShiftAvailability.matches("Monday", "Afternoon", availability));
        assertFalse(ShiftAvailability.matches("Monday", "Contact employer", availability));
    }
}
