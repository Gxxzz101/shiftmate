package com.example.shiftmate;

import android.content.Context;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.Locale;

final class ShiftAvailability {
    private ShiftAvailability() {}

    static boolean[][] read(Context context) {
        boolean[][] available = new boolean[8][3];
        DatabaseHelper helper = new DatabaseHelper(context);
        try (Cursor cursor = helper.getAvailability()) {
            while (cursor.moveToNext()) {
                int day = cursor.getInt(cursor.getColumnIndexOrThrow("day_of_week"));
                String period = cursor.getString(cursor.getColumnIndexOrThrow("time_period"));
                int index = periodIndex(period);
                if (day >= 1 && day <= 7 && index >= 0) {
                    available[day][index] = cursor.getInt(cursor.getColumnIndexOrThrow("is_available")) == 1;
                }
            }
        } finally {
            helper.close();
        }
        return available;
    }

    static boolean matches(String workingDays, String shiftTime, boolean[][] available) {
        if (workingDays == null || shiftTime == null) return false;
        String[] days = workingDays.split("(?i)\\s*(?:,|&|/|\\band\\b)\\s*");
        ArrayList<Integer> periods = requiredPeriods(shiftTime);
        if (periods.isEmpty()) return false;
        for (String day : days) {
            int dayIndex = dayIndex(day);
            if (dayIndex < 1) return false;
            for (int period : periods) if (!available[dayIndex][period]) return false;
        }
        return true;
    }

    private static ArrayList<Integer> requiredPeriods(String shift) {
        ArrayList<Integer> result = new ArrayList<>();
        String value = shift.toLowerCase(Locale.ROOT);
        if (value.contains("morning")) result.add(0);
        if (value.contains("afternoon")) result.add(1);
        if (value.contains("evening")) result.add(2);
        if (!result.isEmpty()) return result;

        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "(?i)(\\d{1,2})(?::(\\d{2}))?\\s*(AM|PM)\\s*-\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(AM|PM)")
                .matcher(shift.trim());
        if (!m.matches()) return result;
        int startHour = to24(Integer.parseInt(m.group(1)), m.group(3));
        int endHour = to24(Integer.parseInt(m.group(4)), m.group(6));
        int start = startHour * 60 + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)));
        int end = endHour * 60 + (m.group(5) == null ? 0 : Integer.parseInt(m.group(5)));
        if (end <= start) return result;
        if (start < 720 && end > 0) result.add(0);
        if (start < 1080 && end > 720) result.add(1);
        if (end > 1080 && start < 1440) result.add(2);
        return result;
    }

    private static int to24(int hour, String ampm) {
        hour %= 12;
        return "PM".equalsIgnoreCase(ampm) ? hour + 12 : hour;
    }

    private static int dayIndex(String day) {
        String[] names = {"", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"};
        for (int i = 1; i < names.length; i++) if (names[i].equals(day.trim().toLowerCase(Locale.ROOT))) return i;
        return -1;
    }

    private static int periodIndex(String period) {
        if ("Morning".equalsIgnoreCase(period)) return 0;
        if ("Afternoon".equalsIgnoreCase(period)) return 1;
        if ("Evening".equalsIgnoreCase(period)) return 2;
        return -1;
    }
}
