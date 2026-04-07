package com.childmind.backend.repository;

import com.childmind.backend.entity.Review;
import com.childmind.backend.enums.ReviewType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findBySpecialistId(UUID specialistId);
    List<Review> findByParentId(UUID parentId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.specialist.id = :specialistId AND r.type = :type")
    Double getAverageRatingBySpecialistId(UUID specialistId, ReviewType type);
}