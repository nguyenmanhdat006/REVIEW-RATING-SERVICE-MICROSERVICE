package com.ecommerce.review_rating.repository;

import com.ecommerce.review_rating.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Page<Review> findByProductIdAndApprovedTrue(String productId, Pageable pageable);

    Page<Review> findByUserId(String userId, Pageable pageable);

    List<Review> findByOrderIdAndUserId(String orderId, String userId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId AND r.approved = true")
    Double getAverageRating(String productId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.productId = :productId AND r.approved = true")
    Long getTotalReviewsByProductId(String productId);
}

