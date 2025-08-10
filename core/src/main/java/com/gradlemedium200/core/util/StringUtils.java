package com.gradlemedium200.core.util;

/**
 * Utility class for string manipulation and validation.
 * This class provides common string operations like checking for null/empty values,
 * truncation, slug generation, and capitalization.
 */
public final class StringUtils {
    
    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private StringUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Checks if a string is null or empty.
     *
     * @param str the string to check
     * @return true if the string is null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }
    
    /**
     * Checks if a string is null or blank (contains only whitespace).
     *
     * @param str the string to check
     * @return true if the string is null or contains only whitespace, false otherwise
     */
    public static boolean isNullOrBlank(String str) {
        if (str == null) {
            return true;
        }
        
        // Check if the string contains only whitespace
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Truncates a string to the specified maximum length.
     * If the string is shorter than the maximum length, it is returned unchanged.
     *
     * @param str the string to truncate
     * @param maxLength the maximum length of the returned string
     * @return the truncated string
     * @throws IllegalArgumentException if maxLength is negative
     */
    public static String truncate(String str, int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("Maximum length must not be negative");
        }
        
        if (str == null) {
            return null;
        }
        
        return str.length() <= maxLength ? str : str.substring(0, maxLength);
    }
    
    /**
     * Converts a string to a URL-friendly slug.
     * A slug is a string where:
     * - All characters are lowercase
     * - Spaces are replaced with hyphens
     * - Non-alphanumeric characters are removed
     * - Multiple hyphens are collapsed into a single hyphen
     *
     * @param input the string to convert
     * @return the slug, or null if input is null
     */
    public static String toSlug(String input) {
        if (input == null) {
            return null;
        }
        
        // Convert to lowercase
        String slug = input.toLowerCase();
        
        // Replace spaces with hyphens
        slug = slug.replace(' ', '-');
        
        // Remove non-alphanumeric characters (except hyphens)
        slug = slug.replaceAll("[^a-z0-9-]", "");
        
        // Replace multiple hyphens with a single hyphen
        slug = slug.replaceAll("-+", "-");
        
        // Remove leading and trailing hyphens
        slug = slug.replaceAll("^-|-$", "");
        
        return slug;
    }
    
    /**
     * Capitalizes the first letter of a string.
     * If the string is empty, it returns an empty string.
     *
     * @param str the string to capitalize
     * @return the capitalized string, or null if input is null
     */
    public static String capitalize(String str) {
        if (str == null) {
            return null;
        }
        
        if (str.isEmpty()) {
            return str;
        }
        
        // FIXME: This doesn't handle special Unicode characters properly
        return Character.toUpperCase(str.charAt(0)) + 
               (str.length() > 1 ? str.substring(1) : "");
    }
    
    // TODO: Add methods for additional string operations like:
    // - reverseString
    // - countOccurrences
    // - removeAccents
}