package com.example.backoffice.product.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.session.SessionUtil;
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

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponseDto<CreateProductResponse>> createProduct(
            HttpSession session,
            @Valid @RequestBody CreateProductRequest request) {

        AdminSessionUserDto admin = SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        CreateProductResponse response = productService.save(admin.adminId(), request);
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }

    @PatchMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<UpdateProductResponse>> updateProduct(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request) {

        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductResponse response = productService.update(productId, request);
        return ApiResponseDto.ok("상품 정보를 변경했습니다.", response);
    }

    @PatchMapping("/{productId}/status")
    public ResponseEntity<ApiResponseDto<UpdateProductStatusResponse>> updateProductStatus(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStatusRequest request) {

        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductStatusResponse response = productService.updateStatus(productId, request);
        return ApiResponseDto.ok("상품 상태를 변경했습니다.", response);
    }

    @PatchMapping("/{productId}/stock")
    public ResponseEntity<ApiResponseDto<UpdateProductStockResponse>> updateProductStock(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStockRequest request) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductStockResponse response = productService.updateStock(productId, request);
        return ApiResponseDto.ok("상품 재고를 변경했습니다.", response);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(
            HttpSession session,
            @PathVariable Long productId) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);
        productService.delete(productId);
        return ApiResponseDto.ok("상품을 삭제했습니다.");
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponseDto<GetProductResponse>> getProduct(
            HttpSession session,
            @PathVariable Long productId) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        GetProductResponse response = productService.getProduct(productId);
        return ApiResponseDto.ok("상품을 조회했습니다.", response);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<ProductPageResponse>> getProducts(
            HttpSession session,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "created") String sort,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) ProductStatus status) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        ProductPageResponse all = productService.getAll(
                keyword, page, size, sort, order, category, status);
        return ApiResponseDto.ok("리스트를 조회했습니다.", all);
    }
}
