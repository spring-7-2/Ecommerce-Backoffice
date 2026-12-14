package com.example.backoffice.product.dto;

import com.example.backoffice.product.entity.Product;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class ProductPageResponse {

    private final List<GetProductListResponse> products;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public ProductPageResponse(List<GetProductListResponse> products, int page, int size, long totalElements, int totalPages) {
        this.products = products;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public static ProductPageResponse from(Page<Product> productPage) {
        Page<GetProductListResponse> response = productPage.map(GetProductListResponse::from);

        return new ProductPageResponse(
                response.getContent(),
                response.getNumber() + 1,
                response.getSize(),
                response.getTotalElements(),
                response.getTotalPages()
        );
    }

}