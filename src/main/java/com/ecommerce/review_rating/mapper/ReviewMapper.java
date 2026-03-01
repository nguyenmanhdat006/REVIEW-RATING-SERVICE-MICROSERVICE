package com.ecommerce.review_rating.mapper;

import com.ecommerce.review_rating.dto.request.CreateReviewRequest;
import com.ecommerce.review_rating.dto.response.ReviewResponse;
import com.ecommerce.review_rating.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }

        return ReviewResponse.builder()
                .id(review.getId())
                .productId(review.getProductId())
                .userId(review.getUserId())
                .userName(review.getUserName())
                .orderId(review.getOrderId())
                .rating(review.getRating())
                .title(review.getTitle())
                .comment(review.getComment())
                .images(review.getImages())
                .verified(review.getVerified())
                .helpfulCount(review.getHelpfulCount())
                .unhelpfulCount(review.getUnhelpfulCount())
                .approved(review.getApproved())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    public Review toEntity(CreateReviewRequest request) {
        if (request == null) {
            return null;
        }

        return Review.builder()
                .productId(request.getProductId())
                .orderId(request.getOrderId())
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .images(request.getImages())
                .build();
    }
}


