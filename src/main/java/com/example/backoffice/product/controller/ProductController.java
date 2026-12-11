package com.example.backoffice.product.controller;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.common.session.SessionUtil;
import com.example.backoffice.product.dto.*;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.service.ProductService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/api/products")
    public ResponseEntity<ApiResponseDto<CreateProductResponse>> createProduct(
            HttpSession session,
            @Valid @RequestBody CreateProductRequest request) {

        AdminSessionUserDto admin = SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        CreateProductResponse response = productService.save(admin.adminId(), request);
        return ApiResponseDto.created("상품을 등록했습니다.", response);
    }

    @PatchMapping("/api/products/{productId}")
    public ResponseEntity<ApiResponseDto<UpdateProductResponse>> updateProduct(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request) {

        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductResponse response = productService.update(productId, request);
        return ApiResponseDto.ok("상품 정보를 변경했습니다.", response);
    }

    @PatchMapping("/api/products/{productId}/status")
    public ResponseEntity<ApiResponseDto<UpdateProductStatusResponse>> updateProductStatus(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStatusRequest request) {

        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductStatusResponse response = productService.updateStatus(productId, request);
        return ApiResponseDto.ok("상품 상태를 변경했습니다.", response);
    }

    @PatchMapping("/api/products/{productId}/stock")
    public ResponseEntity<ApiResponseDto<UpdateProductStockResponse>> updateProductStock(
            HttpSession session,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductStockRequest request
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        UpdateProductStockResponse response = productService.updateStock(productId, request);
        return ApiResponseDto.ok("상품 재고를 변경했습니다.", response);
    }

    @DeleteMapping("/api/products/{productId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(
            HttpSession session,
            @PathVariable Long productId
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);
        productService.delete(productId);
        return ApiResponseDto.ok("상품을 삭제했습니다.");
    }

    @GetMapping("/api/products/{productId}")
    public ResponseEntity<ApiResponseDto<GetProductResponse>> getProduct(
            HttpSession session,
            @PathVariable Long productId
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        GetProductResponse response = productService.getProduct(productId);
        return ApiResponseDto.ok("상품을 조회했습니다.", response);
    }

    @GetMapping("/api/products")
    public ResponseEntity<ApiResponseDto<Page<GetProductResponse>>> getProducts(
            HttpSession session,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "order") String order
            ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN, AdminRole.OPERATION_ADMIN);

        Page<GetProductResponse> all = productService.getAll(keyword, page, size, sort, order);
        return ApiResponseDto.ok("리스트를 조회했습니다.", all);
    }
}
