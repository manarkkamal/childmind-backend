package com.childmind.backend.dto.response;

import com.childmind.backend.enums.ReviewType;
import java.time.LocalDateTime;
import java.util.UUID;

public class ReviewResponse {

    private UUID id;
    private ReviewType type;
    private UUID parentId;
    private String parentName;
    private UUID specialistId;
    private String specialistName;
    private UUID sessionId;
    private Integer rating;
    private String reviewText;
    private LocalDateTime createdAt;

    public UUID getId() { return id; }
    public ReviewType getType() { return type; }
    public UUID getParentId() { return parentId; }
    public String getParentName() { return parentName; }
    public UUID getSpecialistId() { return specialistId; }
    public String getSpecialistName() { return specialistName; }
    public UUID getSessionId() { return sessionId; }
    public Integer getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(UUID id) { this.id = id; }
    public void setType(ReviewType type) { this.type = type; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }
    public void setParentName(String parentName) { this.parentName = parentName; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public void setSpecialistName(String specialistName) { this.specialistName = specialistName; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public void setRating(Integer rating) { this.rating = rating; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}