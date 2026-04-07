package com.childmind.backend.service;

import com.childmind.backend.dto.request.ReviewRequest;
import com.childmind.backend.dto.response.ReviewResponse;
import com.childmind.backend.entity.Review;
import com.childmind.backend.entity.Session;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.entity.User;
import com.childmind.backend.enums.ReviewType;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.ReviewRepository;
import com.childmind.backend.repository.SessionRepository;
import com.childmind.backend.repository.SpecialistRepository;
import com.childmind.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final SpecialistRepository specialistRepository;
    private final SessionRepository sessionRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         UserRepository userRepository,
                         SpecialistRepository specialistRepository,
                         SessionRepository sessionRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.specialistRepository = specialistRepository;
        this.sessionRepository = sessionRepository;
    }

    public ReviewResponse addReview(UUID parentId, ReviewRequest request) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new ApiException("Parent not found", HttpStatus.NOT_FOUND));

        Specialist specialist = specialistRepository.findById(request.getSpecialistId())
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));

        Review review = new Review();
        review.setType(request.getType());
        review.setParent(parent);
        review.setSpecialist(specialist);
        review.setRating(request.getRating());
        review.setReviewText(request.getReviewText());

        if (request.getType() == ReviewType.SESSION && request.getSessionId() != null) {
            Session session = sessionRepository.findById(request.getSessionId())
                    .orElseThrow(() -> new ApiException("Session not found", HttpStatus.NOT_FOUND));
            review.setSession(session);
        }

        reviewRepository.save(review);
        return mapToResponse(review);
    }

    public List<ReviewResponse> getReviewsBySpecialist(UUID specialistId) {
        return reviewRepository.findBySpecialistId(specialistId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Double getAverageRating(UUID specialistId) {
        Double avg = reviewRepository.getAverageRatingBySpecialistId(specialistId, ReviewType.SPECIALIST);
        return avg != null ? avg : 0.0;
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setType(review.getType());
        response.setParentId(review.getParent().getId());
        response.setParentName(review.getParent().getFullName());
        response.setSpecialistId(review.getSpecialist().getId());
        response.setSpecialistName(review.getSpecialist().getUser().getFullName());
        response.setRating(review.getRating());
        response.setReviewText(review.getReviewText());
        response.setCreatedAt(review.getCreatedAt());
        if (review.getSession() != null) {
            response.setSessionId(review.getSession().getId());
        }
        return response;
    }
}