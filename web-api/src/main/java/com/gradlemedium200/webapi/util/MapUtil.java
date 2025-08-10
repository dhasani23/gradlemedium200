package com.gradlemedium200.webapi.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for map operations to provide functionality similar to Java 9+ Map.of() methods
 * in a Java 8 environment
 */
public class MapUtil {

    /**
     * Create an immutable map with a single key-value pair
     * 
     * @param <K> Type of keys
     * @param <V> Type of values
     * @param k1 First key
     * @param v1 First value
     * @return Immutable map with the provided key-value pair
     */
    public static <K, V> Map<K, V> of(K k1, V v1) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Create an immutable map with two key-value pairs
     * 
     * @param <K> Type of keys
     * @param <V> Type of values
     * @param k1 First key
     * @param v1 First value
     * @param k2 Second key
     * @param v2 Second value
     * @return Immutable map with the provided key-value pairs
     */
    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Create an immutable map with three key-value pairs
     * 
     * @param <K> Type of keys
     * @param <V> Type of values
     * @param k1 First key
     * @param v1 First value
     * @param k2 Second key
     * @param v2 Second value
     * @param k3 Third key
     * @param v3 Third value
     * @return Immutable map with the provided key-value pairs
     */
    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Create an immutable map with four key-value pairs
     * 
     * @param <K> Type of keys
     * @param <V> Type of values
     * @param k1 First key
     * @param v1 First value
     * @param k2 Second key
     * @param v2 Second value
     * @param k3 Third key
     * @param v3 Third value
     * @param k4 Fourth key
     * @param v4 Fourth value
     * @return Immutable map with the provided key-value pairs
     */
    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Create an immutable map with five key-value pairs
     * 
     * @param <K> Type of keys
     * @param <V> Type of values
     * @param k1 First key
     * @param v1 First value
     * @param k2 Second key
     * @param v2 Second value
     * @param k3 Third key
     * @param v3 Third value
     * @param k4 Fourth key
     * @param v4 Fourth value
     * @param k5 Fifth key
     * @param v5 Fifth value
     * @return Immutable map with the provided key-value pairs
     */
    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        map.put(k5, v5);
        return Collections.unmodifiableMap(map);
    }
    
    /**
     * Private constructor to prevent instantiation
     */
    private MapUtil() {
        // Utility class should not be instantiated
        throw new UnsupportedOperationException("Utility class");
    }
}