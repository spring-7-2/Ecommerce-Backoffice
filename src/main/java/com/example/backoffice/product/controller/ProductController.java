package com.example.backoffice.product.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.security.AdminPrincipal;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.dto.GetProductResponse;
import com.example.backoffice.product.dto.ProductPageResponse;
import com.example.backoffice.product.dto.UpdateProductRequest;
import com.example.backoffice.product.dto.UpdateProductResponse;
import com.example.backoffice.product.dto.UpdateProductStatusRequest;
import com.example.backoffice.product.dto.UpdateProductStatusResponse;
import com.example.backoffice.product.dto.UpdateProductStockRequest;
import com.example.backoffice.product.dto.UpdateProductStockResponse;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<CreateProductResponse>> createProduct(
            @AuthenticationPrincipal AdminPrincipal principal,
            @Valid @RequestBody CreateProductRequest request) {

        Long adminId = principal.adminId();

        CreateProductResponse response = productService.save(adminId, request);
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @PatchMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<UpdateProductResponse>> updateProduct(
            @AuthenticationPrincipal AdminPrincipal principal,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request) {
        UpdateProductResponse response = productService.update(productId, request);
        return ApiResponseDto.ok("상품 정보를 변경했습니다.", response);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @PatchMapping("/{productId}/status")
    public ResponseEntity<ApiResponseDto<UpdateProductStatusResponse>> updateProductStatus(
            @AuthenticationPrincipal AdminPrincipal principal,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStatusRequest request) {
        UpdateProductStatusResponse response = productService.updateStatus(productId, request);
        return ApiResponseDto.ok("상품 상태를 변경했습니다.", response);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @PatchMapping("/{productId}/stock")
    public ResponseEntity<ApiResponseDto<UpdateProductStockResponse>> updateProductStock(
            @AuthenticationPrincipal AdminPrincipal principal,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStockRequest request) {
        UpdateProductStockResponse response = productService.updateStock(productId, request);
        return ApiResponseDto.ok("상품 재고를 변경했습니다.", response);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(
            @AuthenticationPrincipal AdminPrincipal principal,
            @PathVariable Long productId) {
        productService.delete(productId);
        return ApiResponseDto.ok("상품을 삭제했습니다.");
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<GetProductResponse>> getProduct(
            @AuthenticationPrincipal AdminPrincipal principal,
            @PathVariable Long productId) {
        GetProductResponse response = productService.getProduct(productId);
        return ApiResponseDto.ok("상품을 조회했습니다.", response);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponseDto<ProductPageResponse>> getProducts(
            @AuthenticationPrincipal AdminPrincipal principal,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "created") String sort,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) ProductStatus status) {
        ProductPageResponse all = productService.getAll(
                keyword, page, size, sort, order, category, status);
        return ApiResponseDto.ok("리스트를 조회했습니다.", all);
    }
}
