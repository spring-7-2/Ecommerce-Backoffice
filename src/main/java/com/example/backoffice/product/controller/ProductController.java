package com.example.backoffice.product.controller;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.sevice.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/api/products")
    public ResponseEntity<ApiResponseDto<CreateProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        CreateProductResponse response = productService.save(request);
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }
}
