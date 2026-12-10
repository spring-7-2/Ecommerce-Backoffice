package com.example.backoffice.product.controller;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.dto.UpdateProductRequest;
import com.example.backoffice.product.dto.UpdateProductResponse;
import com.example.backoffice.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/api/products")
    public ResponseEntity<ApiResponseDto<CreateProductResponse>> createProduct(
            @SessionAttribute(value = "LOGIN_ADMIN", required = false)
            AdminSessionUserDto loginAdmin,
            @Valid @RequestBody CreateProductRequest request) {
        if (loginAdmin == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        CreateProductResponse response = productService.save(loginAdmin.adminId(), request);
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }

    @PatchMapping("/api/products/{productId}")
    public ResponseEntity<ApiResponseDto<UpdateProductResponse>> updateProduct(
            @SessionAttribute(value = "LOGIN_ADMIN", required = false)
            AdminSessionUserDto loginAdmin,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request) {
        if (loginAdmin == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        UpdateProductResponse response = productService.update(productId, request);
        return ApiResponseDto.ok("상품 정보를 수정했습니다.", response);
    }
}
