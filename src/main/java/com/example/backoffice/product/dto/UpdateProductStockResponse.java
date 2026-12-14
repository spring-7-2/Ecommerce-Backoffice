package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.ProductStatus;
import lombok.Getter;

@Getter
public class UpdateProductStockResponse {

    private final Long productId;
    private final Integer stock;
    private final ProductStatus status;

    public UpdateProductStockResponse(Long productId, Integer stock, ProductStatus status) {
        this.productId = productId;
        this.stock = stock;
        this.status = status;
    }
}


