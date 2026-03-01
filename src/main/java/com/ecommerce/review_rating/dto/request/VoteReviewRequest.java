package com.ecommerce.review_rating.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoteReviewRequest {

    @NotNull(message = "Helpful flag is required")
    private Boolean helpful; // true = helpful, false = unhelpful
}

