package com.example.backoffice.dto;

import lombok.Getter;

@Getter
public class CreateProductResponse {

    private final Long id;
    private final String name;
    private final String category;
    private final Integer price;
    private final Integer stock;
    private final String status;

    public CreateProductResponse(Long id, String name, String category, Integer price, Integer stock, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
    }
}
