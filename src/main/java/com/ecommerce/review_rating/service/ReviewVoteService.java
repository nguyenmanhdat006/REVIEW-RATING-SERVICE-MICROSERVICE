package com.ecommerce.review_rating.service;

import com.ecommerce.review_rating.dto.request.VoteReviewRequest;
import com.ecommerce.review_rating.entity.Review;
import com.ecommerce.review_rating.entity.ReviewVote;
import com.ecommerce.review_rating.exception.ResourceNotFoundException;
import com.ecommerce.review_rating.repository.ReviewRepository;
import com.ecommerce.review_rating.repository.ReviewVoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReviewVoteService {

    private final ReviewVoteRepository reviewVoteRepository;
    private final ReviewRepository reviewRepository;

    public void voteReview(String reviewId, VoteReviewRequest request) {
        log.info("Voting on review: {} - helpful: {}", reviewId, request.getHelpful());

        // Verify review exists
        Review review = reviewRepository.findById(UUID.fromString(reviewId))
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        String userId = getCurrentUserId();

        // Check if user already voted
        ReviewVote existingVote = reviewVoteRepository.findByReviewIdAndUserId(reviewId, userId)
                .orElse(null);

        if (existingVote != null) {
            // Update existing vote
            Boolean oldHelpful = existingVote.getHelpful();
            existingVote.setHelpful(request.getHelpful());
            reviewVoteRepository.save(existingVote);

            // Adjust counts
            if (oldHelpful && !request.getHelpful()) {
                // Changed from helpful to unhelpful
                review.setHelpfulCount(review.getHelpfulCount() - 1);
                review.setUnhelpfulCount(review.getUnhelpfulCount() + 1);
            } else if (!oldHelpful && request.getHelpful()) {
                // Changed from unhelpful to helpful
                review.setHelpfulCount(review.getHelpfulCount() + 1);
                review.setUnhelpfulCount(review.getUnhelpfulCount() - 1);
            }
        } else {
            // Create new vote
            ReviewVote vote = ReviewVote.builder()
                    .reviewId(reviewId)
                    .userId(userId)
                    .helpful(request.getHelpful())
                    .build();

            reviewVoteRepository.save(vote);

            // Update counts
            if (request.getHelpful()) {
                review.setHelpfulCount(review.getHelpfulCount() + 1);
            } else {
                review.setUnhelpfulCount(review.getUnhelpfulCount() + 1);
            }
        }

        reviewRepository.save(review);
        log.info("Vote recorded successfully for review: {}", reviewId);
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "anonymous";
    }
}

