package com.gradlemedium200.core.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for JSON serialization and deserialization operations.
 * Provides methods to convert between Java objects and JSON strings.
 * 
 * @since 1.0
 */
public final class JsonUtils {

    private static final Logger LOGGER = Logger.getLogger(JsonUtils.class.getName());
    
    /**
     * ObjectMapper instance for JSON operations.
     * Configured to:
     * - Indent output for better readability
     * - Handle date/time formatting properly
     */
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private JsonUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Converts a Java object to a JSON string.
     *
     * @param object The object to convert to JSON
     * @return JSON string representation of the object
     * @throws IllegalArgumentException if the object cannot be converted to JSON
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Failed to convert object to JSON", e);
            throw new IllegalArgumentException("Could not convert object to JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Converts a JSON string to an object of the specified class.
     *
     * @param <T> The type of object to convert to
     * @param json The JSON string to convert
     * @param clazz The class of the object to convert to
     * @return An object of type T
     * @throws IllegalArgumentException if the JSON cannot be parsed or converted
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to parse JSON to object", e);
            throw new IllegalArgumentException("Could not parse JSON to object: " + e.getMessage(), e);
        }
    }

    /**
     * Converts a JSON string to a list of objects of the specified class.
     *
     * @param <T> The type of objects in the list
     * @param json The JSON string to convert
     * @param elementType The class of the elements in the list
     * @return A list of objects of type T
     * @throws IllegalArgumentException if the JSON cannot be parsed or converted
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> elementType) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        
        try {
            JavaType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, elementType);
            return objectMapper.readValue(json, listType);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to parse JSON to list", e);
            throw new IllegalArgumentException("Could not parse JSON to list: " + e.getMessage(), e);
        }
    }

    /**
     * Converts a JSON string to a map with keys and values of the specified classes.
     *
     * @param <K> The type of keys in the map
     * @param <V> The type of values in the map
     * @param json The JSON string to convert
     * @param keyType The class of the keys in the map
     * @param valueType The class of the values in the map
     * @return A map with keys of type K and values of type V
     * @throws IllegalArgumentException if the JSON cannot be parsed or converted
     */
    public static <K, V> Map<K, V> fromJsonToMap(String json, Class<K> keyType, Class<V> valueType) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyMap();
        }
        
        try {
            JavaType mapType = objectMapper.getTypeFactory().constructMapType(Map.class, keyType, valueType);
            return objectMapper.readValue(json, mapType);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to parse JSON to map", e);
            throw new IllegalArgumentException("Could not parse JSON to map: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets the ObjectMapper instance used by this utility class.
     * This can be useful when more complex operations are needed.
     * 
     * @return The ObjectMapper instance
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
    
    /**
     * Converts a JSON string to an object using a TypeReference.
     * Useful for complex generic types.
     *
     * @param <T> The type to convert to
     * @param json The JSON string to convert
     * @param typeReference The TypeReference describing the type
     * @return An object of type T
     * @throws IllegalArgumentException if the JSON cannot be parsed or converted
     * 
     * @see com.fasterxml.jackson.core.type.TypeReference
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to parse JSON using TypeReference", e);
            throw new IllegalArgumentException("Could not parse JSON: " + e.getMessage(), e);
        }
    }
    
    // TODO: Add support for reading JSON from files and input streams
    
    // FIXME: Handle custom serialization and deserialization for complex objects
}