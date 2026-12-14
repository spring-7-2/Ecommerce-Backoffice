package com.example.backoffice.review.dto;

import java.time.LocalDateTime;

import com.example.backoffice.review.entity.Review;

public record RecentReviewDto(
        String customerName,
        Integer rating,
        String content,
        LocalDateTime createdAt
) {
    public static RecentReviewDto from(Review review) {
        return new RecentReviewDto(
                review.getOrder().getCustomer().getName(),
                review.getRating(),
                review.getContent(),
                review.getCreatedAt()
        );
    }
}