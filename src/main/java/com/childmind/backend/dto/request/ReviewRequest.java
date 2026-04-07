package com.childmind.backend.dto.request;

import com.childmind.backend.enums.ReviewType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ReviewRequest {

    @NotNull(message = "Review type is required")
    private ReviewType type;

    @NotNull(message = "Specialist is required")
    private UUID specialistId;

    private UUID sessionId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    private String reviewText;

    public ReviewType getType() { return type; }
    public UUID getSpecialistId() { return specialistId; }
    public UUID getSessionId() { return sessionId; }
    public Integer getRating() { return rating; }
    public String getReviewText() { return reviewText; }

    public void setType(ReviewType type) { this.type = type; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public void setRating(Integer rating) { this.rating = rating; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
}