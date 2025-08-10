package com.gradlemedium200.webapi.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gradlemedium200.webapi.filter.CorsFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;

import java.util.Arrays;

/**
 * Configuration class for the web API module, setting up beans and properties for API functionality.
 * This class provides configuration for CORS handling, JSON serialization, REST client, and API properties.
 */
@Configuration
public class ApiConfig {

    /**
     * Create and configure CORS filter bean.
     * Sets up allowed origins, methods, headers and other CORS settings.
     *
     * @return configured CorsFilter instance
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsFilter corsFilter = new CorsFilter();
        corsFilter.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://gradlemedium200.com"));
        corsFilter.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        corsFilter.setAllowedHeaders(Arrays.asList(
            "Content-Type", 
            "Authorization", 
            "X-Requested-With", 
            "X-Auth-Token",
            "Access-Control-Allow-Origin",
            "Access-Control-Allow-Headers"
        ));
        
        // TODO: Make origins configurable from properties
        return corsFilter;
    }

    /**
     * Configure ObjectMapper for JSON serialization/deserialization.
     * Customizes JSON handling with specific modules and features.
     *
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Register JavaTimeModule to handle Java 8 date/time types
        objectMapper.registerModule(new JavaTimeModule());
        
        // Disable serializing dates as timestamps (use ISO-8601 format instead)
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Enable pretty printing for development 
        // FIXME: Should be disabled in production for better performance
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        return objectMapper;
    }

    /**
     * Configure RestTemplate for external API calls.
     * Sets up timeouts and other client HTTP properties.
     *
     * @return configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate(clientHttpRequestFactory());
    }

    /**
     * Creates a ClientHttpRequestFactory with custom timeout settings.
     *
     * @return ClientHttpRequestFactory with connection and read timeouts
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        
        // Set appropriate timeouts
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(7000);
        
        return factory;
    }

    /**
     * Configure API properties bean to centralize API configuration.
     *
     * @return ApiProperties instance with API configuration
     */
    @Bean
    public ApiProperties apiProperties() {
        ApiProperties properties = new ApiProperties();
        properties.setDefaultPageSize(20);
        properties.setMaxPageSize(100);
        properties.setApiVersion("v1");
        properties.setRateLimitEnabled(true);
        properties.setRateLimitRequests(100);
        properties.setRateLimitTimeWindowMinutes(60);
        
        // TODO: Load these values from application.yml
        return properties;
    }
}