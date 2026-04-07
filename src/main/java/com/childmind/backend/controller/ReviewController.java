package com.childmind.backend.controller;

import com.childmind.backend.dto.request.ReviewRequest;
import com.childmind.backend.dto.response.ReviewResponse;
import com.childmind.backend.security.CurrentUserService;
import com.childmind.backend.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final CurrentUserService currentUserService;

    public ReviewController(ReviewService reviewService, CurrentUserService currentUserService) {
        this.reviewService = reviewService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/{parentId}")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable UUID parentId,
            @Valid @RequestBody ReviewRequest request) {
        currentUserService.requireCurrentUserId(parentId);
        return ResponseEntity.ok(reviewService.addReview(parentId, request));
    }

    @GetMapping("/specialist/{specialistId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsBySpecialist(
            @PathVariable UUID specialistId) {
        return ResponseEntity.ok(reviewService.getReviewsBySpecialist(specialistId));
    }

    @GetMapping("/specialist/{specialistId}/rating")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable UUID specialistId) {
        return ResponseEntity.ok(reviewService.getAverageRating(specialistId));
    }
}