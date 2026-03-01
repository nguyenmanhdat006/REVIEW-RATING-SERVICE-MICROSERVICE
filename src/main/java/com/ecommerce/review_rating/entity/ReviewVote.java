package com.ecommerce.review_rating.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "review_votes", indexes = {
    @Index(name = "idx_review_id", columnList = "review_id"),
    @Index(name = "idx_user_id_review_id", columnList = "user_id, review_id", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewVote {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private String reviewId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private Boolean helpful; // true = helpful, false = unhelpful

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

