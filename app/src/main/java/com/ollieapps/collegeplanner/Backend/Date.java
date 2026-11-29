package com.ollieapps.collegeplanner.Backend;

import android.content.Context;
import com.ollieapps.collegeplanner.R;
import java.util.Calendar;

public class Date {
    public String getDayLong(Context c) {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        switch (day) {
            case Calendar.MONDAY:
                return c.getString(R.string.day_monday);
            case Calendar.TUESDAY:
                return c.getString(R.string.day_tuesday);
            case Calendar.WEDNESDAY:
                return c.getString(R.string.day_wednesday);
            case Calendar.THURSDAY:
                return c.getString(R.string.day_thursday);
            case Calendar.FRIDAY:
                return c.getString(R.string.day_friday);
            default:
                return c.getString(R.string.weekend);
        }
    }

    public int getDateInt(Context c) {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.DAY_OF_WEEK);
    }

    public String getDayManual(int i, Context c) {
        switch (i + 1) {
            case Calendar.MONDAY:
                return c.getString(R.string.day_mon);
            case Calendar.TUESDAY:
                return c.getString(R.string.day_tue);
            case Calendar.WEDNESDAY:
                return c.getString(R.string.day_wed);
            case Calendar.THURSDAY:
                return c.getString(R.string.day_thu);
            case Calendar.FRIDAY:
                return c.getString(R.string.day_fri);
            default:
                return c.getString(R.string.weekend);
        }
    }

    /**
     * Converts a stored due date (yyyy-MM-dd or yyyy-M-d) to display format (dd-MM-yyyy).
     */
    public static String formatDueDateForDisplay(String storedDate) {
        if (storedDate == null || storedDate.trim().isEmpty()) {
            return "";
        }
        String[] parts = storedDate.trim().split("-", 3);
        if (parts.length != 3) {
            return storedDate;
        }
        return parts[2].trim() + "-" + parts[1].trim() + "-" + parts[0].trim();
    }
}
