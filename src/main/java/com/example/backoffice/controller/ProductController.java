package com.example.backoffice.controller;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.dto.CreateProductRequest;
import com.example.backoffice.dto.CreateProductResponse;
import com.example.backoffice.sevice.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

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
