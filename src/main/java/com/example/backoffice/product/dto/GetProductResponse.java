package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.review.dto.ProductReviewSummaryDto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class GetProductResponse {

    private final String name;
    private final ProductCategory category;
    private final Integer price;
    private final Integer stock;
    private final ProductStatus status;
    private final LocalDateTime createdAt;
    private final String adminName;
    private final String adminEmail;
    private final ProductReviewSummaryDto reviewSummary;

    public GetProductResponse(String name, ProductCategory category, Integer price, Integer stock, ProductStatus status, LocalDateTime createdAt, String adminName, String adminEmail, ProductReviewSummaryDto reviewSummary) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.reviewSummary = reviewSummary;
    }

    public static GetProductResponse from(Product product, ProductReviewSummaryDto reviewSummary) {
        return new GetProductResponse(
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getAdmin().getName(),
                product.getAdmin().getEmail(),
                reviewSummary
        );
    }
}
