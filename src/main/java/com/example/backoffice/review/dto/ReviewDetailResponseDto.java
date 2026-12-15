package com.example.backoffice.review.dto;

import java.time.LocalDateTime;

import com.example.backoffice.review.entity.Review;

public record ReviewDetailResponseDto(    
    String productName,
    String customerName,
    String customerEmail,
    LocalDateTime createdAt,
    Integer rating,
    String content
) {
    public static ReviewDetailResponseDto from(Review review) {
        return new ReviewDetailResponseDto(
                review.getOrder().getProduct().getName(),
                review.getOrder().getCustomer().getName(),
                review.getOrder().getCustomer().getEmail(),
                review.getCreatedAt(),
                review.getRating(),
                review.getContent()
        );
    }
}
