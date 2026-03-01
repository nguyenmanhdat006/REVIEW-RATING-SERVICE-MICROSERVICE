package com.ecommerce.review_rating.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private UUID id;
    private String productId;
    private String userId;
    private String userName;
    private String orderId;
    private Integer rating;
    private String title;
    private String comment;
    private List<String> images;
    private Boolean verified;
    private Integer helpfulCount;
    private Integer unhelpfulCount;
    private Boolean approved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

