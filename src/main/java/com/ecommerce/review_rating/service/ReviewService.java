package com.ecommerce.review_rating.service;

import com.ecommerce.review_rating.dto.request.CreateReviewRequest;
import com.ecommerce.review_rating.dto.request.UpdateReviewRequest;
import com.ecommerce.review_rating.dto.response.PageResponse;
import com.ecommerce.review_rating.dto.response.ReviewResponse;
import com.ecommerce.review_rating.dto.response.ReviewSummaryResponse;
import com.ecommerce.review_rating.entity.Review;
import com.ecommerce.review_rating.exception.ResourceNotFoundException;
import com.ecommerce.review_rating.mapper.ReviewMapper;
import com.ecommerce.review_rating.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;

    public ReviewResponse createReview(CreateReviewRequest request) {
        log.info("Creating review for product: {}", request.getProductId());

        // Get current user from security context
        String userId = getCurrentUserId();

        // Check if user already reviewed this product from same order
        List<Review> existingReviews = reviewRepository.findByOrderIdAndUserId(
                request.getOrderId(), userId);

        if (!existingReviews.isEmpty()) {
            throw new IllegalArgumentException("You have already reviewed this order");
        }

        Review review = Review.builder()
                .productId(request.getProductId())
                .userId(userId)
                .userName(getCurrentUserName())
                .orderId(request.getOrderId())
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .images(request.getImages())
                .verified(true)
                .approved(false) // Admin moderation needed
                .helpfulCount(0)
                .unhelpfulCount(0)
                .build();

        Review savedReview = reviewRepository.save(review);
        log.info("Review created with ID: {}", savedReview.getId());

        return reviewMapper.toResponse(savedReview);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getProductReviews(String productId, int pageNo, int pageSize) {
        log.info("Fetching reviews for product: {} - page: {}, size: {}", productId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("createdAt").descending());
        Page<Review> reviews = reviewRepository.findByProductIdAndApprovedTrue(productId, pageable);

        List<ReviewResponse> content = reviews.getContent()
                .stream()
                .map(reviewMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<ReviewResponse>builder()
                .content(content)
                .pageNo(pageNo)
                .pageSize(pageSize)
                .totalElements(reviews.getTotalElements())
                .totalPages(reviews.getTotalPages())
                .isLast(reviews.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getUserReviews(int pageNo, int pageSize) {
        String userId = getCurrentUserId();
        log.info("Fetching reviews for user: {} - page: {}, size: {}", userId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("createdAt").descending());
        Page<Review> reviews = reviewRepository.findByUserId(userId, pageable);

        List<ReviewResponse> content = reviews.getContent()
                .stream()
                .map(reviewMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<ReviewResponse>builder()
                .content(content)
                .pageNo(pageNo)
                .pageSize(pageSize)
                .totalElements(reviews.getTotalElements())
                .totalPages(reviews.getTotalPages())
                .isLast(reviews.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(UUID reviewId) {
        log.info("Fetching review with ID: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        return reviewMapper.toResponse(review);
    }

    public ReviewResponse updateReview(UUID reviewId, UpdateReviewRequest request) {
        log.info("Updating review with ID: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        String currentUserId = getCurrentUserId();
        if (!review.getUserId().equals(currentUserId)) {
            throw new IllegalArgumentException("You can only update your own reviews");
        }

        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setComment(request.getComment());
        review.setImages(request.getImages());

        Review updatedReview = reviewRepository.save(review);
        log.info("Review updated with ID: {}", updatedReview.getId());

        return reviewMapper.toResponse(updatedReview);
    }

    public void deleteReview(UUID reviewId) {
        log.info("Deleting review with ID: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        String currentUserId = getCurrentUserId();
        if (!review.getUserId().equals(currentUserId)) {
            throw new IllegalArgumentException("You can only delete your own reviews");
        }

        reviewRepository.delete(review);
        log.info("Review deleted with ID: {}", reviewId);
    }

    @Transactional(readOnly = true)
    public ReviewSummaryResponse getProductReviewSummary(String productId) {
        log.info("Fetching review summary for product: {}", productId);

        Double averageRating = reviewRepository.getAverageRating(productId);
        Long totalReviews = reviewRepository.getTotalReviewsByProductId(productId);

        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            ratingDistribution.put(i, 0L);
        }

        // In a real scenario, you would aggregate this from the database
        // For now, using a simplified approach
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
        Page<Review> allReviews = reviewRepository.findByProductIdAndApprovedTrue(productId, pageable);

        allReviews.getContent().forEach(review ->
                ratingDistribution.put(review.getRating(),
                        ratingDistribution.getOrDefault(review.getRating(), 0L) + 1)
        );

        return ReviewSummaryResponse.builder()
                .averageRating(averageRating != null ? averageRating : 0.0)
                .totalReviews(totalReviews != null ? totalReviews : 0L)
                .ratingDistribution(ratingDistribution)
                .build();
    }

    public ReviewResponse moderateReview(UUID reviewId, Boolean approved) {
        log.info("Moderating review with ID: {} - approved: {}", reviewId, approved);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        review.setApproved(approved);
        Review updatedReview = reviewRepository.save(review);

        log.info("Review moderation completed with ID: {}", updatedReview.getId());
        return reviewMapper.toResponse(updatedReview);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "anonymous";
    }

    private String getCurrentUserName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "Anonymous User";
    }
}

