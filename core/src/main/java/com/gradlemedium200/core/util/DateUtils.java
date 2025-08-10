package com.gradlemedium200.core.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for date manipulation and formatting.
 * 
 * This class provides methods to format dates and date-times to strings
 * and to parse strings back to date objects using Java 8 time API.
 */
public final class DateUtils {
    
    /**
     * Default date format pattern (yyyy-MM-dd)
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    
    /**
     * Default datetime format pattern (yyyy-MM-dd HH:mm:ss)
     */
    public static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    // Private constructor to prevent instantiation
    private DateUtils() {
        throw new AssertionError("DateUtils class should not be instantiated");
    }
    
    /**
     * Format a date using the default date format.
     *
     * @param date the date to format, not null
     * @return the formatted date string
     * @throws NullPointerException if date is null
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            throw new NullPointerException("Date cannot be null");
        }
        return formatDate(date, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * Format a date using the specified pattern.
     *
     * @param date the date to format, not null
     * @param pattern the pattern to use for formatting, not null
     * @return the formatted date string
     * @throws NullPointerException if date or pattern is null
     * @throws IllegalArgumentException if pattern is invalid
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            throw new NullPointerException("Date cannot be null");
        }
        
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return date.format(formatter);
        } catch (IllegalArgumentException e) {
            // FIXME: Consider creating a custom exception for format errors
            throw new IllegalArgumentException("Invalid date pattern: " + pattern, e);
        }
    }
    
    /**
     * Format a datetime using the default datetime format.
     *
     * @param dateTime the datetime to format, not null
     * @return the formatted datetime string
     * @throws NullPointerException if dateTime is null
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new NullPointerException("DateTime cannot be null");
        }
        return formatDateTime(dateTime, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * Format a datetime using the specified pattern.
     *
     * @param dateTime the datetime to format, not null
     * @param pattern the pattern to use for formatting, not null
     * @return the formatted datetime string
     * @throws NullPointerException if dateTime or pattern is null
     * @throws IllegalArgumentException if pattern is invalid
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            throw new NullPointerException("DateTime cannot be null");
        }
        
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return dateTime.format(formatter);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid datetime pattern: " + pattern, e);
        }
    }
    
    /**
     * Parse a date string using the default date format.
     *
     * @param dateStr the date string to parse, not null
     * @return the parsed LocalDate
     * @throws NullPointerException if dateStr is null
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null) {
            throw new NullPointerException("Date string cannot be null");
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT);
            return LocalDate.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            // TODO: Add logging of parsing errors
            throw e;
        }
    }
    
    /**
     * Parse a datetime string using the default datetime format.
     *
     * @param dateTimeStr the datetime string to parse, not null
     * @return the parsed LocalDateTime
     * @throws NullPointerException if dateTimeStr is null
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null) {
            throw new NullPointerException("DateTime string cannot be null");
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DEFAULT_DATETIME_FORMAT);
            return LocalDateTime.parse(dateTimeStr, formatter);
        } catch (DateTimeParseException e) {
            // TODO: Add logging of parsing errors
            throw e;
        }
    }
    
    /**
     * Checks if a string can be parsed as a date with the default format.
     * 
     * @param dateStr the string to check
     * @return true if the string can be parsed as a date, false otherwise
     */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        
        try {
            parseDate(dateStr);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    /**
     * Checks if a string can be parsed as a datetime with the default format.
     * 
     * @param dateTimeStr the string to check
     * @return true if the string can be parsed as a datetime, false otherwise
     */
    public static boolean isValidDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return false;
        }
        
        try {
            parseDateTime(dateTimeStr);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}