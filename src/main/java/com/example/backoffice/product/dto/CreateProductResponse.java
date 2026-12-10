package com.example.backoffice.product.dto;

import lombok.Getter;

import java.time.LocalDateTime;

import com.example.backoffice.product.entity.ProductCategory;

@Getter
public class CreateProductResponse {

    private final Long id;
    private final String name;
    private final ProductCategory category;
    private final Integer price;
    private final Integer stock;
    private final String status;
    private final LocalDateTime createdAt;

    public CreateProductResponse(Long id, String name, ProductCategory category, Integer price, Integer stock, String status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
    }
}
