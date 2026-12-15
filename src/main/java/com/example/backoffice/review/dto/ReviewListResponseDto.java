package com.example.backoffice.review.dto;

import java.time.LocalDateTime;

import com.example.backoffice.review.entity.Review;

public record ReviewListResponseDto(
    Long id,
    String orderNumber,
    String customerName,
    String productName,
    Integer rating,
    String content,
    LocalDateTime createdAt
) {
    public static ReviewListResponseDto from(Review review) {
        return new ReviewListResponseDto(
                review.getId(),
                review.getOrder().getOrderNumber(),
                review.getOrder().getCustomer().getName(),
                review.getOrder().getProduct().getName(),
                review.getRating(),
                review.getContent(),
                review.getCreatedAt()
        );
    }
}
