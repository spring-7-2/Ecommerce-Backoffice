package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class UpdateProductStatusResponse {

    private final Long id;
    private final String name;
    private final ProductCategory category;
    private final Integer stock;
    private final ProductStatus status;

    public UpdateProductStatusResponse(Long id, String name, ProductCategory category, Integer stock, ProductStatus status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.status = status;
    }
}
