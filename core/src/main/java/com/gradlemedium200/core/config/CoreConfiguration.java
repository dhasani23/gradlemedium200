package com.gradlemedium200.core.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gradlemedium200.core.event.EventPublisher;
import com.gradlemedium200.core.event.EventPublisherImpl;
import com.gradlemedium200.core.security.SecurityContext;
import com.gradlemedium200.core.security.SecurityContextImpl;
import com.gradlemedium200.core.validation.EmailValidator;
import com.gradlemedium200.core.validation.PasswordValidator;
import com.gradlemedium200.core.validation.UserValidator;

/**
 * Spring configuration class for core module.
 * <p>
 * This configuration class defines beans for the core module components including security,
 * event publishing, object mapping, and validation. It serves as the central configuration
 * for dependency injection of core components.
 * </p>
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@Configuration
public class CoreConfiguration {

    /**
     * Bean definition for SecurityContext.
     * <p>
     * Creates and configures a SecurityContextImpl instance which provides
     * security-related functionality including authentication and authorization.
     * </p>
     * 
     * @return configured SecurityContext instance
     */
    @Bean
    public SecurityContext securityContext() {
        SecurityContextImpl securityContext = new SecurityContextImpl();
        
        // TODO: Configure additional security settings when needed
        
        return securityContext;
    }

    /**
     * Bean definition for EventPublisher.
     * <p>
     * Creates and configures an EventPublisherImpl instance which manages the
     * publication of domain events throughout the application.
     * </p>
     * 
     * @param applicationEventPublisher the Spring ApplicationEventPublisher
     * @return configured EventPublisher instance
     */
    @Bean
    public EventPublisher eventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        if (applicationEventPublisher == null) {
            throw new IllegalArgumentException("ApplicationEventPublisher cannot be null");
        }
        
        return new EventPublisherImpl(applicationEventPublisher);
    }

    /**
     * Bean definition for ObjectMapper.
     * <p>
     * Creates and configures a Jackson ObjectMapper for JSON serialization and deserialization
     * with appropriate settings for date/time handling and other serialization features.
     * </p>
     * 
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Register JavaTimeModule for proper handling of Java 8 date/time types
        objectMapper.registerModule(new JavaTimeModule());
        
        // Disable writing dates as timestamps (use ISO-8601 format instead)
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        
        // FIXME: Consider setting proper serialization/deserialization settings for all required types
        
        // Enable or disable additional features as needed
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // TODO: Add additional configuration for custom serializers/deserializers if needed
        
        return objectMapper;
    }

    /**
     * Bean definition for EmailValidator.
     * <p>
     * Creates an EmailValidator instance for validating email addresses
     * throughout the application.
     * </p>
     * 
     * @return EmailValidator instance
     */
    @Bean
    public EmailValidator emailValidator() {
        return new EmailValidator();
    }

    /**
     * Bean definition for PasswordValidator.
     * <p>
     * Creates a PasswordValidator instance for validating passwords
     * according to security requirements.
     * </p>
     * 
     * @return PasswordValidator instance
     */
    @Bean
    public PasswordValidator passwordValidator() {
        return new PasswordValidator();
    }

    /**
     * Bean definition for UserValidator.
     * <p>
     * Creates and configures a UserValidator instance for validating user objects.
     * This validator depends on EmailValidator and PasswordValidator for validating
     * specific user properties.
     * </p>
     * 
     * @param emailValidator validator for email validation
     * @param passwordValidator validator for password validation
     * @return configured UserValidator instance
     */
    @Bean
    public UserValidator userValidator(EmailValidator emailValidator, PasswordValidator passwordValidator) {
        if (emailValidator == null) {
            throw new IllegalArgumentException("EmailValidator cannot be null");
        }
        
        if (passwordValidator == null) {
            throw new IllegalArgumentException("PasswordValidator cannot be null");
        }
        
        return new UserValidator(emailValidator, passwordValidator);
    }
}