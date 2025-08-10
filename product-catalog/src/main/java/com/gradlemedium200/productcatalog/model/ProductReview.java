package com.gradlemedium200.productcatalog.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.gradlemedium200.core.model.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing product reviews.
 * 
 * Product reviews are user-generated content that provide feedback and ratings
 * for products in the catalog. Reviews include a rating, textual content,
 * and metadata about the reviewer and the review's status.
 */
@Entity
@Table(name = "product_reviews")
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductReview extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private String userName;
    
    /**
     * Rating given to the product, typically on a scale of 1-5.
     */
    @Column(nullable = false)
    private int rating;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String content;
    
    /**
     * Comment for the review
     */
    @Column(length = 2000)
    private String comment;
    
    /**
     * Username of the reviewer
     */
    @Column(name = "username")
    private String username;
    
    @Column(nullable = false)
    private LocalDateTime reviewDate;
    
    /**
     * Flag indicating if this is a verified purchase review.
     * Verified purchase reviews come from users who actually bought the product.
     */
    private boolean verified;
    
    /**
     * Number of users who found this review helpful.
     */
    private int helpfulVotes;
    
    /**
     * Flag indicating if the review has been approved by moderators.
     * Only approved reviews should be visible to end users.
     */
    private boolean approved;
    
    /**
     * Default constructor initializes reviewDate to current time.
     */
    public ProductReview() {
        this.reviewDate = LocalDateTime.now();
        this.helpfulVotes = 0;
        this.approved = false;
    }
    
    /**
     * Checks if the review is positive (rating above 3).
     * 
     * @return true if the review is positive, false otherwise
     */
    public boolean isPositive() {
        return rating > 3;
    }
    
    /**
     * Increments the helpful votes counter.
     * This method is called when a user marks the review as helpful.
     */
    public void incrementHelpfulVotes() {
        this.helpfulVotes++;
    }
    
    /**
     * Marks the review as approved by moderators.
     * Approved reviews are visible to all users.
     */
    public void approve() {
        this.approved = true;
    }
    
    /**
     * Marks the review as rejected/not approved.
     * Rejected reviews are not visible to general users.
     */
    public void reject() {
        this.approved = false;
    }
    
    /**
     * Checks if the review contains potentially inappropriate content.
     * 
     * This is a placeholder method that would typically implement
     * content moderation logic or integrate with moderation services.
     * 
     * @return true if the content might be inappropriate, false otherwise
     * @todo Implement actual content moderation logic or integration
     */
    public boolean mightContainInappropriateContent() {
        // This would be implemented with more sophisticated logic
        // such as keyword detection or integration with content moderation APIs
        if (content == null || content.isEmpty()) {
            return false;
        }
        
        // Very basic check for demonstration purposes
        String lowercaseContent = content.toLowerCase();
        return lowercaseContent.contains("inappropriate") || 
               lowercaseContent.contains("offensive");
    }
    
    /**
     * Updates the review content and resets the approval status.
     * 
     * When a review's content is updated, it should go through the
     * approval process again to ensure the new content is appropriate.
     * 
     * @param newTitle the updated review title
     * @param newContent the updated review content
     */
    public void updateContent(String newTitle, String newContent) {
        this.title = newTitle;
        this.content = newContent;
        
        // Reset approval status since content changed
        this.approved = false;
        
        // FIXME: Should we keep the original review date or update it?
        // Currently keeping the original date, but might need to track
        // both original and last updated dates separately.
    }
    
    /**
     * Returns a shortened version of the review content for preview purposes.
     * 
     * @param maxLength maximum length of the returned content
     * @return shortened content with ellipsis if truncated
     */
    public String getContentPreview(int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        
        return content.substring(0, maxLength) + "...";
    }
    
    /**
     * Get the comment.
     * 
     * @return the comment
     */
    public String getComment() {
        return comment;
    }
    
    /**
     * Set the comment.
     * 
     * @param comment the comment to set
     */
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    /**
     * Get the username.
     * 
     * @return the username
     */
    public String getUsername() {
        return username != null ? username : userName;
    }
    
    /**
     * Set the username.
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
}