package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductCategory;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class UpdateProductResponse {

    private final Long id;
    private final String name;
    private final ProductCategory category;
    private final Integer price;

    public UpdateProductResponse(Long id, String name, ProductCategory category, Integer price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }
}
