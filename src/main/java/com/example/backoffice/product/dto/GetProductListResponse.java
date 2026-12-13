package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class GetProductListResponse {

    private final Long id;
    private final String name;
    private final ProductCategory category;
    private final Integer price;
    private final Integer stock;
    private final ProductStatus status;
    private final LocalDateTime createdAt;
    private final String adminName;

    public GetProductListResponse(Long id, String name, ProductCategory category, Integer price, Integer stock, ProductStatus status, LocalDateTime createdAt, String adminName) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
        this.adminName = adminName;
    }

    public static GetProductListResponse from(Product product) {
        return new GetProductListResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getAdmin().getName()
        );
    }
}
