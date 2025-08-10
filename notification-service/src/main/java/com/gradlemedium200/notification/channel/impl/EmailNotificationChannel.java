package com.gradlemedium200.notification.channel.impl;

import com.gradlemedium200.notification.channel.NotificationChannel;
import com.gradlemedium200.notification.config.EmailConfig;
import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.model.NotificationPriority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;  // Changed from spring4 to spring5

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;

/**
 * Email-specific notification channel implementation that sends notifications via email.
 * This class uses Spring's JavaMailSender and Thymeleaf template engine to send
 * formatted HTML emails to recipients.
 */
@Service
public class EmailNotificationChannel implements NotificationChannel {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationChannel.class);
    private static final String CHANNEL_TYPE = "EMAIL";
    
    private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine templateEngine;
    private final EmailConfig emailConfig;

    /**
     * Constructor for dependency injection
     * 
     * @param javaMailSender Mail sender for sending emails
     * @param templateEngine Template engine for processing email templates
     * @param emailConfig Configuration for email sending
     */
    @Autowired
    public EmailNotificationChannel(JavaMailSender javaMailSender, 
                                   SpringTemplateEngine templateEngine, 
                                   EmailConfig emailConfig) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
        this.emailConfig = emailConfig;
    }

    /**
     * Sends a notification as an email.
     * 
     * @param message The notification message to send
     * @return true if the email was sent successfully, false otherwise
     */
    @Override
    public boolean send(NotificationMessage message) {
        if (!supportsMessage(message)) {
            logger.warn("Attempted to send non-email message via email channel: {}", message);
            return false;
        }
        
        try {
            MimeMessage mimeMessage = prepareEmailMessage(message);
            
            // Send with higher priority if needed
            if (message.getPriority() == NotificationPriority.HIGH) {
                mimeMessage.setHeader("X-Priority", "1");
                mimeMessage.setHeader("Importance", "High");
            }
            
            javaMailSender.send(mimeMessage);
            
            message.markAsSent();
            logger.info("Email notification sent successfully: subject={}, recipientId={}", 
                    message.getSubject(), message.getRecipientId());
            return true;
        } catch (MailException e) {
            message.markAsFailed("Email delivery failed: " + e.getMessage());
            logger.error("Failed to send email notification: {}", e.getMessage(), e);
            return false;
        } catch (MessagingException e) {
            message.markAsFailed("Email preparation failed: " + e.getMessage());
            logger.error("Failed to prepare email message: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Returns 'EMAIL' as the channel type.
     * 
     * @return String identifier for this channel
     */
    @Override
    public String getChannelType() {
        return CHANNEL_TYPE;
    }

    /**
     * Checks if the message is intended for email channel.
     * 
     * @param message The notification message to check
     * @return true if this channel supports the message, false otherwise
     */
    @Override
    public boolean supportsMessage(NotificationMessage message) {
        if (message == null) {
            return false;
        }
        
        // Check if this message is intended for the email channel
        return CHANNEL_TYPE.equals(message.getChannelType()) &&
               message.getRecipientId() != null &&
               message.getSubject() != null;
    }

    /**
     * Formats the notification message for email delivery.
     * If a template is specified in metadata, it will be used; otherwise, the content is returned as-is.
     * 
     * @param message The notification message to format
     * @return String representation of the formatted message
     */
    @Override
    public String formatMessage(NotificationMessage message) {
        if (message == null || message.getContent() == null) {
            throw new IllegalArgumentException("Cannot format null message or message with null content");
        }
        
        // Check if we should use a template
        String templateName = message.getMetadataValue("emailTemplate", String.class);
        if (templateName != null) {
            // Create context with variables for the template
            Context context = new Context();
            
            // Add standard variables
            Map<String, Object> standardVars = new HashMap<>();
            standardVars.put("subject", message.getSubject());
            standardVars.put("content", message.getContent());
            standardVars.put("recipientId", message.getRecipientId());
            
            // Add all metadata as variables for the template
            if (message.getMetadata() != null) {
                // Create a copy of standardVars so we can modify it inside the loop
                final Map<String, Object> finalStandardVars = new HashMap<>(standardVars);
                
                // Add each metadata item to the variables map
                for (Map.Entry<String, Object> entry : message.getMetadata().entrySet()) {
                    if (entry.getValue() != null) {
                        finalStandardVars.put(entry.getKey(), entry.getValue());
                    }
                }
                
                // Replace standardVars with the updated map
                standardVars = finalStandardVars;
            }
            
            context.setVariables(standardVars);
            
            try {
                // Process the template with the context
                return templateEngine.process(templateName, context);
            } catch (Exception e) {
                logger.error("Failed to process email template {}: {}", templateName, e.getMessage(), e);
                // FIXME: Better error handling for template processing failures
                // Fall back to plain content if template processing fails
                return message.getContent();
            }
        }
        
        // No template specified, return content directly
        // TODO: Implement basic HTML wrapping for plain text content
        return message.getContent();
    }

    /**
     * Prepares a MIME message from a notification message.
     * 
     * @param message The notification message to convert to email
     * @return Prepared MimeMessage ready to send
     * @throws MessagingException if there's an error creating the email
     */
    public MimeMessage prepareEmailMessage(NotificationMessage message) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        
        // Set basic email properties
        helper.setSubject(message.getSubject());
        helper.setFrom(emailConfig.getFromAddress());
        helper.setReplyTo(emailConfig.getReplyToAddress());
        
        // Set recipient - for now we assume the recipientId is the email address
        // In a real implementation, you would look up the user's email from a user service
        String recipientEmail = getEmailForRecipient(message.getRecipientId());
        helper.setTo(recipientEmail);
        
        // Format the message content
        String formattedContent = formatMessage(message);
        
        // Set as HTML if it appears to be HTML content
        boolean isHtml = formattedContent.contains("<html>") || 
                         formattedContent.contains("<body>") || 
                         formattedContent.contains("<div>");
        helper.setText(formattedContent, isHtml);
        
        // Add any attachments if present in metadata
        // TODO: Implement attachment handling
        
        return mimeMessage;
    }
    
    /**
     * Gets the email address for a recipient ID.
     * In a real implementation, this would lookup the email from a user service.
     * 
     * @param recipientId The ID of the recipient as a string
     * @return The email address of the recipient
     */
    private String getEmailForRecipient(String recipientId) {
        // TODO: Implement actual user email lookup from user service
        // This is a placeholder implementation
        
        // Try to parse recipient ID as Long
        String email;
        try {
            Long recipientIdLong = Long.parseLong(recipientId);
            email = recipientIdLong + "@example.com";
        } catch (NumberFormatException e) {
            // If not a number, treat as email address directly
            email = recipientId;
        }
        
        return email;
    }
}