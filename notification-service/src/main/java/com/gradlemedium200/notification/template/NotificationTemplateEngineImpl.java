package com.gradlemedium200.notification.template;

import com.gradlemedium200.notification.model.NotificationTemplate;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service implementation that processes templates with dynamic content for notifications.
 * Uses the Velocity template engine to process templates and replace placeholders with
 * actual values from the provided variables.
 */
@Service
public class NotificationTemplateEngineImpl implements TemplateEngine {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateEngineImpl.class);
    
    private final TemplateRepository templateRepository;
    private final VelocityEngine velocityEngine;

    /**
     * Constructor with required dependencies.
     * 
     * @param templateRepository Repository for retrieving templates
     * @param velocityEngine Engine for processing Velocity templates
     */
    @Autowired
    public NotificationTemplateEngineImpl(TemplateRepository templateRepository, VelocityEngine velocityEngine) {
        this.templateRepository = templateRepository;
        this.velocityEngine = velocityEngine;
    }

    /**
     * Processes a template with the provided variables for a specific channel.
     * The method validates the template existence, channel compatibility, and required variables
     * before processing the template content.
     *
     * @param templateName The name of the template to process
     * @param variables A map of variable names and their values to be used in the template
     * @param channelType The type of notification channel (EMAIL, SMS, IN_APP, etc.)
     * @return The processed template as a string with variables substituted
     * @throws IllegalArgumentException If the template does not exist or is not active
     * @throws IllegalStateException If the template is not compatible with the specified channel
     */
    @Override
    public String processTemplate(String templateName, Map<String, Object> variables, String channelType) {
        logger.debug("Processing template '{}' for channel '{}'", templateName, channelType);
        
        // Get the template and validate it
        NotificationTemplate template = getTemplate(templateName);
        
        // Validate template for channel compatibility
        if (!template.isApplicableForChannel(channelType)) {
            logger.error("Template '{}' is not compatible with channel '{}'", templateName, channelType);
            throw new IllegalStateException(
                    String.format("Template '%s' is not compatible with channel '%s'", templateName, channelType));
        }
        
        // Validate that all required variables are provided
        if (!validateTemplateVariables(template, variables)) {
            Set<String> missingVars = template.getMissingPlaceholders(variables.keySet());
            logger.error("Missing required variables for template '{}': {}", templateName, missingVars);
            throw new IllegalArgumentException(
                    String.format("Missing required variables for template '%s': %s", templateName, missingVars));
        }
        
        // Process the content template with variables
        String content = processVelocityTemplate(template.getContentTemplate(), variables);
        
        logger.debug("Template '{}' processed successfully for channel '{}'", templateName, channelType);
        return content;
    }

    /**
     * Gets an active template by name.
     * 
     * @param templateName The name of the template to retrieve
     * @return The active notification template with the given name
     * @throws IllegalArgumentException If no active template with the given name exists
     */
    @Override
    public NotificationTemplate getTemplate(String templateName) {
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        
        NotificationTemplate template = templateRepository.findByNameAndActiveTrue(templateName);
        
        if (template == null) {
            logger.error("No active template found with name: {}", templateName);
            throw new IllegalArgumentException("No active template found with name: " + templateName);
        }
        
        logger.debug("Retrieved template: {}", template);
        return template;
    }

    /**
     * Validates if the provided variables satisfy template requirements.
     * Checks if all required placeholders in the template have corresponding variables.
     *
     * @param templateName The name of the template to validate against
     * @param variables A map of variable names and their values to be validated
     * @return true if all required variables are provided, false otherwise
     * @throws IllegalArgumentException If the template does not exist or is not active
     */
    @Override
    public boolean validateTemplateVariables(String templateName, Map<String, Object> variables) {
        NotificationTemplate template = getTemplate(templateName);
        return validateTemplateVariables(template, variables);
    }
    
    /**
     * Helper method to validate template variables against a specific template instance.
     * 
     * @param template The template to validate variables against
     * @param variables Map of variables to validate
     * @return true if all required variables are provided, false otherwise
     */
    private boolean validateTemplateVariables(NotificationTemplate template, Map<String, Object> variables) {
        if (variables == null) {
            variables = new HashMap<>();
        }
        
        // Convert variable keys to a set for validation
        Set<String> variableKeys = variables.keySet();
        
        return template.validatePlaceholders(variableKeys);
    }

    /**
     * Processes a Velocity template string with the provided variables.
     * This method handles the actual template processing using the Velocity engine.
     *
     * @param templateContent The Velocity template content to process
     * @param variables Map of variables to use in template processing
     * @return The processed template with variables substituted
     */
    public String processVelocityTemplate(String templateContent, Map<String, Object> variables) {
        if (templateContent == null || templateContent.trim().isEmpty()) {
            return "";
        }
        
        try {
            // Create Velocity context and add variables
            VelocityContext context = new VelocityContext();
            if (variables != null) {
                for (Map.Entry<String, Object> entry : variables.entrySet()) {
                    context.put(entry.getKey(), entry.getValue());
                }
            }
            
            // Process the template
            StringWriter writer = new StringWriter();
            boolean success = velocityEngine.evaluate(context, writer, "NotificationTemplate", 
                    new StringReader(templateContent));
            
            if (!success) {
                logger.warn("Velocity template processing did not indicate success, but will return result anyway");
            }
            
            return writer.toString();
        } catch (Exception e) {
            logger.error("Error processing Velocity template: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing template", e);
        }
    }
    
    /**
     * Processes the subject part of a template with variables.
     * This is a convenience method used when both subject and content need to be processed.
     * 
     * @param template The template containing the subject
     * @param variables Map of variables to use in template processing
     * @return The processed subject template
     */
    public String processSubject(NotificationTemplate template, Map<String, Object> variables) {
        if (template.getSubjectTemplate() == null || template.getSubjectTemplate().trim().isEmpty()) {
            // If subject template is empty, use the template name as a fallback
            return template.getName();
        }
        
        return processVelocityTemplate(template.getSubjectTemplate(), variables);
    }
    
    /**
     * Creates a new template with specified content.
     * This is a convenience method for testing or dynamic template creation.
     * 
     * @param name Template name
     * @param subject Subject template content
     * @param content Main content template
     * @param channels Set of channels this template applies to
     * @return The newly created and saved template
     * 
     * @throws IllegalArgumentException if a template with the same name already exists
     */
    // TODO: Consider if this method should be part of a different service or needs additional validation
    public NotificationTemplate createTemplate(String name, String subject, String content, Set<String> channels) {
        if (templateRepository.existsByNameAndActiveTrue(name)) {
            throw new IllegalArgumentException("Template with name '" + name + "' already exists");
        }
        
        NotificationTemplate template = new NotificationTemplate(name, subject, content);
        if (channels != null) {
            template.setChannels(channels);
        }
        
        // FIXME: Add validation for template content to ensure it's valid Velocity syntax
        
        return templateRepository.save(template);
    }
}