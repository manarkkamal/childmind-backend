package com.childmind.backend.entity;

import com.childmind.backend.enums.ReviewType;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reviews",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"parent_id", "specialist_id", "type"})
        })
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewType type;

    @ManyToOne
    @JoinColumn(name = "parent_id", nullable = false)
    private User parent;

    @ManyToOne
    @JoinColumn(name = "specialist_id", nullable = false)
    private Specialist specialist;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private Session session;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String reviewText;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public ReviewType getType() { return type; }
    public User getParent() { return parent; }
    public Specialist getSpecialist() { return specialist; }
    public Session getSession() { return session; }
    public Integer getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(UUID id) { this.id = id; }
    public void setType(ReviewType type) { this.type = type; }
    public void setParent(User parent) { this.parent = parent; }
    public void setSpecialist(Specialist specialist) { this.specialist = specialist; }
    public void setSession(Session session) { this.session = session; }
    public void setRating(Integer rating) { this.rating = rating; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}