package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UpdateProductStatusRequest {

    @NotNull(message = "상태를 입력하세요.")
    private ProductStatus status;
}
