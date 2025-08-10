package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for ProductReview entities.
 * Represents a product review submitted by a user, including metadata and moderation status.
 * 
 * This DTO is used for transferring product review data between service and presentation layers.
 */
@Data
public class ProductReviewDTO {

    /**
     * ID of the review
     */
    private Long id;
    
    /**
     * ID of the reviewed product
     */
    private Long productId;
    
    /**
     * Name of the reviewed product
     */
    private String productName;
    
    /**
     * ID of the user who wrote the review
     */
    private Long userId;
    
    /**
     * Name of the user who wrote the review
     */
    private String userName;
    
    /**
     * Username of the reviewer
     */
    private String username;
    
    /**
     * Rating given to the product (typically 1-5)
     */
    private int rating;
    
    /**
     * Title of the review
     */
    private String title;
    
    /**
     * Content of the review
     */
    private String content;
    
    /**
     * Comment on the review
     */
    private String comment;
    
    /**
     * Date and time when the review was submitted
     */
    private LocalDateTime reviewDate;
    
    /**
     * Flag indicating if this is a verified purchase review
     */
    private boolean verified;
    
    /**
     * Number of users who found this review helpful
     */
    private int helpfulVotes;
    
    /**
     * Flag indicating if the review has been approved by moderators
     */
    private boolean approved;
    
    // TODO: Add validation constraints for rating range (1-5)
    // TODO: Consider adding methods to handle helpful vote increments/decrements
    
    /**
     * Determines if the review should be highlighted based on rating and helpful votes
     * 
     * @return true if review is highlighted
     */
    public boolean isHighlighted() {
        return rating >= 4 && helpfulVotes >= 5;
    }
    
    /**
     * Returns a shortened preview of the content for UI display
     * 
     * @param maxLength maximum length of the preview
     * @return shortened content preview
     */
    public String getContentPreview(int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Check if this review is recent (less than 30 days old)
     * 
     * @return true if review is recent
     */
    public boolean isRecent() {
        if (reviewDate == null) {
            return false;
        }
        return reviewDate.isAfter(LocalDateTime.now().minusDays(30));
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
    
    // FIXME: Consider proper date formatting for different locales when displaying the review date
}