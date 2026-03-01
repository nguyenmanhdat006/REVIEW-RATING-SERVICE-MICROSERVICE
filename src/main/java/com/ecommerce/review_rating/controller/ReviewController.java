package com.ecommerce.review_rating.controller;

import com.ecommerce.review_rating.dto.request.CreateReviewRequest;
import com.ecommerce.review_rating.dto.request.UpdateReviewRequest;
import com.ecommerce.review_rating.dto.request.VoteReviewRequest;
import com.ecommerce.review_rating.dto.response.ApiResponse;
import com.ecommerce.review_rating.dto.response.PageResponse;
import com.ecommerce.review_rating.dto.response.ReviewResponse;
import com.ecommerce.review_rating.dto.response.ReviewSummaryResponse;
import com.ecommerce.review_rating.service.ReviewService;
import com.ecommerce.review_rating.service.ReviewVoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewVoteService reviewVoteService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @Valid @RequestBody CreateReviewRequest request) {
        log.info("POST /reviews - Create review");
        ReviewResponse response = reviewService.createReview(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response, "Review created successfully"));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getProductReviews(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("GET /reviews/product/{} - Get product reviews", productId);
        PageResponse<ReviewResponse> response = reviewService.getProductReviews(productId, pageNo, pageSize);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/user/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getUserReviews(
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("GET /reviews/user/me - Get user reviews");
        PageResponse<ReviewResponse> response = reviewService.getUserReviews(pageNo, pageSize);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewById(
            @PathVariable UUID id) {
        log.info("GET /reviews/{} - Get review by ID", id);
        ReviewResponse response = reviewService.getReviewById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReviewRequest request) {
        log.info("PUT /reviews/{} - Update review", id);
        ReviewResponse response = reviewService.updateReview(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Review updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<?>> deleteReview(
            @PathVariable UUID id) {
        log.info("DELETE /reviews/{} - Delete review", id);
        reviewService.deleteReview(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Review deleted successfully"));
    }

    @PostMapping("/{id}/vote")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<?>> voteReview(
            @PathVariable String id,
            @Valid @RequestBody VoteReviewRequest request) {
        log.info("POST /reviews/{}/vote - Vote review", id);
        reviewVoteService.voteReview(id, request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Vote recorded successfully"));
    }

    @GetMapping("/product/{productId}/summary")
    public ResponseEntity<ApiResponse<ReviewSummaryResponse>> getProductReviewSummary(
            @PathVariable String productId) {
        log.info("GET /reviews/product/{}/summary - Get review summary", productId);
        ReviewSummaryResponse response = reviewService.getProductReviewSummary(productId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/{id}/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ReviewResponse>> moderateReview(
            @PathVariable UUID id,
            @RequestParam Boolean approved) {
        log.info("PUT /reviews/{}/moderate - Moderate review, approved: {}", id, approved);
        ReviewResponse response = reviewService.moderateReview(id, approved);
        return ResponseEntity.ok(ApiResponse.ok(response, "Review moderation completed"));
    }
}

