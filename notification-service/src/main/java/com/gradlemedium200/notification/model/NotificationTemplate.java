package com.gradlemedium200.notification.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Model representing a template for notifications with placeholders for dynamic content.
 * This class defines the structure and behavior of notification templates that can be
 * used across various notification channels with variable content.
 */
public class NotificationTemplate {

    private Long id;
    private String name;
    private String description;
    private String subjectTemplate;
    private String contentTemplate;
    private Set<String> channels;
    private Set<String> placeholders;
    private Integer version;
    private boolean active;
    private LocalDateTime lastUpdated;

    /**
     * Default constructor
     */
    public NotificationTemplate() {
        this.channels = new HashSet<>();
        this.placeholders = new HashSet<>();
        this.version = 1;
        this.active = true;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Constructs a notification template with essential fields
     * 
     * @param name Name of the template
     * @param subjectTemplate Template for the notification subject
     * @param contentTemplate Template for the notification content
     */
    public NotificationTemplate(String name, String subjectTemplate, String contentTemplate) {
        this();
        this.name = name;
        this.subjectTemplate = subjectTemplate;
        this.contentTemplate = contentTemplate;
        extractPlaceholders();
    }

    /**
     * Checks if this template is applicable for the specified channel
     * 
     * @param channel The channel to check
     * @return true if the template is applicable for the channel, false otherwise
     */
    public boolean isApplicableForChannel(String channel) {
        if (channel == null || channel.trim().isEmpty()) {
            return false;
        }
        return channels.contains(channel.toLowerCase());
    }

    /**
     * Validates if all required placeholders are provided
     * 
     * @param providedPlaceholders Set of placeholders provided for template rendering
     * @return true if all required placeholders are provided, false otherwise
     */
    public boolean validatePlaceholders(Set<String> providedPlaceholders) {
        if (providedPlaceholders == null) {
            return placeholders.isEmpty();
        }
        
        // Convert both sets to lowercase for case-insensitive comparison
        Set<String> lowerCaseProvided = providedPlaceholders.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        Set<String> lowerCasePlaceholders = placeholders.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        return lowerCaseProvided.containsAll(lowerCasePlaceholders);
    }

    /**
     * Returns a set of required placeholders that are not provided
     * 
     * @param providedPlaceholders Set of placeholders provided for template rendering
     * @return Set of missing placeholders
     */
    public Set<String> getMissingPlaceholders(Set<String> providedPlaceholders) {
        if (providedPlaceholders == null) {
            return new HashSet<>(placeholders);
        }
        
        // Convert provided placeholders to lowercase for case-insensitive comparison
        Set<String> lowerCaseProvided = providedPlaceholders.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        // Find placeholders that aren't in the provided set
        return placeholders.stream()
                .filter(placeholder -> !lowerCaseProvided.contains(placeholder.toLowerCase()))
                .collect(Collectors.toSet());
    }
    
    /**
     * Extracts placeholder values from the template content
     * Placeholders are expected to be in the format ${placeholder}
     */
    private void extractPlaceholders() {
        // FIXME: This is a simple implementation and might not catch all placeholders
        Set<String> extractedPlaceholders = new HashSet<>();
        
        // Extract from subject template
        if (subjectTemplate != null) {
            extractPlaceholdersFromText(subjectTemplate, extractedPlaceholders);
        }
        
        // Extract from content template
        if (contentTemplate != null) {
            extractPlaceholdersFromText(contentTemplate, extractedPlaceholders);
        }
        
        this.placeholders = extractedPlaceholders;
    }
    
    /**
     * Helper method to extract placeholders from a text
     * 
     * @param text The text to extract placeholders from
     * @param placeholderSet The set to add the found placeholders to
     */
    private void extractPlaceholdersFromText(String text, Set<String> placeholderSet) {
        int startIndex = 0;
        while (startIndex < text.length()) {
            int openBrace = text.indexOf("${", startIndex);
            if (openBrace == -1) {
                break;
            }
            
            int closeBrace = text.indexOf("}", openBrace);
            if (closeBrace == -1) {
                break;
            }
            
            String placeholder = text.substring(openBrace + 2, closeBrace);
            placeholderSet.add(placeholder);
            startIndex = closeBrace + 1;
        }
    }

    /**
     * Adds a channel to the list of applicable channels
     * 
     * @param channel The channel to add
     */
    public void addChannel(String channel) {
        if (channel != null && !channel.trim().isEmpty()) {
            this.channels.add(channel.toLowerCase());
            this.lastUpdated = LocalDateTime.now();
        }
    }
    
    /**
     * Removes a channel from the list of applicable channels
     * 
     * @param channel The channel to remove
     * @return true if the channel was removed, false if it wasn't in the set
     */
    public boolean removeChannel(String channel) {
        if (channel != null && !channel.trim().isEmpty()) {
            boolean removed = this.channels.remove(channel.toLowerCase());
            if (removed) {
                this.lastUpdated = LocalDateTime.now();
            }
            return removed;
        }
        return false;
    }

    /**
     * Updates the version of the template
     */
    public void incrementVersion() {
        this.version++;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public void setSubjectTemplate(String subjectTemplate) {
        this.subjectTemplate = subjectTemplate;
        extractPlaceholders();
        this.lastUpdated = LocalDateTime.now();
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public void setContentTemplate(String contentTemplate) {
        this.contentTemplate = contentTemplate;
        extractPlaceholders();
        this.lastUpdated = LocalDateTime.now();
    }

    public Set<String> getChannels() {
        return Collections.unmodifiableSet(channels);
    }

    public void setChannels(Set<String> channels) {
        if (channels != null) {
            this.channels = channels.stream()
                    .filter(Objects::nonNull)
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
        } else {
            this.channels = new HashSet<>();
        }
        this.lastUpdated = LocalDateTime.now();
    }

    public Set<String> getPlaceholders() {
        return Collections.unmodifiableSet(placeholders);
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        if (version != null && version > 0) {
            this.version = version;
            this.lastUpdated = LocalDateTime.now();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationTemplate that = (NotificationTemplate) o;
        return active == that.active &&
               Objects.equals(id, that.id) &&
               Objects.equals(name, that.name) &&
               Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, version);
    }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", version=" + version +
                ", active=" + active +
                ", channels=" + channels +
                ", placeholders=" + placeholders +
                '}';
    }
}