package com.example.backoffice.dto;

import lombok.Getter;

@Getter
public class CreateProductRequest {

    private String name;
    private String category;
    private Integer price;
    private Integer stock;
    private String status;
}
