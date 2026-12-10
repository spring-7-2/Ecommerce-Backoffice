package com.example.backoffice.product.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UpdateProductStockRequest {

    @NotNull(message = "재고 증감량을 입력하세요.")
    private Integer stockDelta;
}
