package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateProductRequest {

    @NotBlank(message = "상품명을 입력하세요.")
    private String name;
    @NotNull(message = "상품 카테고리를 입력하세요.")
    private ProductCategory category;
    @NotNull(message = "가격을 입력하세요.")
    private Integer price;
    @NotNull(message = "수량을 입력하세요.")
    private Integer stock;
    @NotNull(message = "상태를 입력하세요.")
    private ProductStatus status;
}
