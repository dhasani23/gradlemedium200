package com.gradlemedium200.webapi.model.request;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Request model for sending notifications.
 * Contains information about the notification recipient, template to use, and template variables.
 */
public class NotificationRequest {

    @NotNull(message = "Recipient ID is required")
    private Long recipientId;

    @NotBlank(message = "Template name is required")
    private String templateName;

    private Map<String, Object> variables = new HashMap<>();

    @NotBlank(message = "Channel type is required")
    private String channelType;

    private String priority = "MEDIUM";

    /**
     * Default constructor
     */
    public NotificationRequest() {
    }

    /**
     * Constructor with all fields
     *
     * @param recipientId The ID of the notification recipient
     * @param templateName The name of the template to use
     * @param variables The variables to use in the template
     * @param channelType The type of channel to send the notification through
     */
    public NotificationRequest(Long recipientId, String templateName, 
            Map<String, Object> variables, String channelType) {
        this.recipientId = recipientId;
        this.templateName = templateName;
        this.variables = variables;
        this.channelType = channelType;
    }

    /**
     * Get the recipient ID
     *
     * @return The recipient ID
     */
    public Long getRecipientId() {
        return recipientId;
    }

    /**
     * Set the recipient ID
     *
     * @param recipientId The recipient ID
     */
    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    /**
     * Get the template name
     *
     * @return The template name
     */
    public String getTemplateName() {
        return templateName;
    }

    /**
     * Set the template name
     *
     * @param templateName The template name
     */
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    /**
     * Get the template variables
     *
     * @return The template variables
     */
    public Map<String, Object> getVariables() {
        return variables;
    }

    /**
     * Set the template variables
     *
     * @param variables The template variables
     */
    public void setVariables(Map<String, Object> variables) {
        this.variables = variables;
    }

    /**
     * Get the channel type
     *
     * @return The channel type
     */
    public String getChannelType() {
        return channelType;
    }

    /**
     * Set the channel type
     *
     * @param channelType The channel type
     */
    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    /**
     * Get the notification priority
     *
     * @return The notification priority
     */
    public String getPriority() {
        return priority;
    }

    /**
     * Set the notification priority
     *
     * @param priority The notification priority
     */
    public void setPriority(String priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "NotificationRequest{" +
                "recipientId=" + recipientId +
                ", templateName='" + templateName + '\'' +
                ", variables=" + variables +
                ", channelType='" + channelType + '\'' +
                ", priority='" + priority + '\'' +
                '}';
    }
}