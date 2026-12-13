package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateProductRequest {

    @NotNull
    private Long adminId;
    @NotBlank(message = "상품명을 입력하세요.")
    private String name;
    @NotBlank(message = "상품 카테고리를 입력하세요.")
    private ProductCategory category;
    @NotNull(message = "가격을 입력하세요.")
    private Integer price;
    @NotBlank(message = "수량을 입력하세요.")
    private Integer stock;
    @NotBlank(message = "상태를 입력하세요.")
    private String status;
}
