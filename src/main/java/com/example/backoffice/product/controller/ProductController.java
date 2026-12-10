package com.example.backoffice.product.controller;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.sevice.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
            @SessionAttribute(value = "LOGIN_ADMIN", required = false)
            AdminSessionUserDto loginAdmin,
            @Valid @RequestBody CreateProductRequest request) {
        if (loginAdmin == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        CreateProductResponse response = productService.save(request, loginAdmin.adminId());
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }
}
