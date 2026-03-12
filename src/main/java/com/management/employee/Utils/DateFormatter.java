package com.management.employee.Utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateFormatter {
    private static final DateTimeFormatter VIETNAMESE_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Format LocalDate to Vietnamese date format (dd/MM/yyyy)
     * 
     * @param date the LocalDate to format
     * @return formatted date string in dd/MM/yyyy format, or null if input is null
     */
    public static String formatToVietnamese(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(VIETNAMESE_DATE_FORMAT);
    }

    /**
     * Parse Vietnamese date format (dd/MM/yyyy) to LocalDate
     * 
     * @param dateString the date string in dd/MM/yyyy format
     * @return LocalDate parsed from the string, or null if input is null
     */
    public static LocalDate parseVietnamese(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        String[] arr = dateString.split("/");
        String date = String.format("%02d", Integer.parseInt(arr[0])) + "/" 
            + String.format("%02d", Integer.parseInt(arr[1])) + "/" 
            + arr[2];
        System.out.println(date);
        return LocalDate.parse(date, VIETNAMESE_DATE_FORMAT);
    }

    /**
     * Format LocalDate to ISO date format (yyyy-MM-dd)
     * 
     * @param date the LocalDate to format
     * @return formatted date string in yyyy-MM-dd format, or null if input is null
     */
    public static String formatToISO(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.toString();
    }
}
