package com.example.backoffice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateProductRequest {

    private Long adminId;
    @NotBlank
    private String name;
    @NotBlank(message = "상품 카테고리를 입력하세요.")
    private String category;

    private Integer price;
    private Integer stock;
    private String status;
}
