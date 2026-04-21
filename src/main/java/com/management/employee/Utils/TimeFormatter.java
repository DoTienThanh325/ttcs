package com.management.employee.Utils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TimeFormatter {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Format LocalTime to HH:mm:ss format
     * 
     * @param time the LocalTime to format
     * @return formatted time string in HH:mm:ss format, or null if input is null
     */
    public static String formatTime(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_FORMAT);
    }

    /**
     * Parse HH:mm:ss format to LocalTime
     * 
     * @param timeString the time string in HH:mm:ss format
     * @return LocalTime parsed from the string, or null if input is null or invalid
     */
    public static LocalTime parseTime(String timeString) {
        if (timeString == null || timeString.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(timeString, TIME_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extract time from LocalDateTime and format to HH:mm:ss format
     * 
     * @param dateTime the LocalDateTime to extract time from
     * @return formatted time string in HH:mm:ss format, or null if input is null
     */
    public static String formatTimeFromDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.toLocalTime().format(TIME_FORMAT);
    }
}
