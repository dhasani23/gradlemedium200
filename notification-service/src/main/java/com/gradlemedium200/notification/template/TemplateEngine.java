package com.gradlemedium200.notification.template;

import com.gradlemedium200.notification.model.NotificationTemplate;

import java.util.Map;

/**
 * Interface for processing notification templates.
 * Provides methods for retrieving, validating, and processing templates
 * for various notification channels.
 */
public interface TemplateEngine {

    /**
     * Processes a template with the provided variables for a specific channel.
     * The method substitutes the variable placeholders in the template with actual values.
     *
     * @param templateName The name of the template to process
     * @param variables A map of variable names and their values to be used in the template
     * @param channelType The type of notification channel (EMAIL, SMS, IN_APP, etc.)
     * @return The processed template as a string with variables substituted
     * @throws IllegalArgumentException If the template does not exist or is not active
     * @throws IllegalStateException If the template is not compatible with the specified channel
     */
    String processTemplate(String templateName, Map<String, Object> variables, String channelType);

    /**
     * Gets an active template by name.
     * 
     * @param templateName The name of the template to retrieve
     * @return The active notification template with the given name
     * @throws IllegalArgumentException If no active template with the given name exists
     */
    NotificationTemplate getTemplate(String templateName);

    /**
     * Validates if the provided variables satisfy template requirements.
     * Checks if all required placeholders in the template have corresponding variables.
     *
     * @param templateName The name of the template to validate against
     * @param variables A map of variable names and their values to be validated
     * @return true if all required variables are provided, false otherwise
     * @throws IllegalArgumentException If the template does not exist or is not active
     */
    boolean validateTemplateVariables(String templateName, Map<String, Object> variables);
}