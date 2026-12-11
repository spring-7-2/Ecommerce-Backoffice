package com.example.backoffice.product.service;

import com.example.backoffice.product.dto.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final AdminRepository adminRepository;

    @Transactional
    public CreateProductResponse save(Long adminId, CreateProductRequest request) {
        Admin admin = adminRepository.findById(adminId).orElseThrow(
                () -> new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED)
        );
        Product product = new Product(
                request.getName(),
                request.getCategory(),
                request.getPrice(),
                request.getStock(),
                request.getStatus(),
                admin
        );
        Product saved = productRepository.save(product);
        return new CreateProductResponse(
                saved.getId(),
                saved.getName(),
                saved.getCategory(),
                saved.getPrice(),
                saved.getStock(),
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }

    @Transactional
    public UpdateProductResponse update(Long productId, UpdateProductRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        if (request.getName() != null) {
            product.updateProductName(request.getName());
        }
        if (request.getCategory() != null) {
            product.updateProductCategory(request.getCategory());
        }
        if (request.getPrice() != null) {
            product.updateProductPrice(request.getPrice());
        }
        return new UpdateProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice()
        );
    }

    @Transactional
    public UpdateProductStatusResponse updateStatus(Long productId, UpdateProductStatusRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        if (request == null || request.getStatus() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        product.updateProductStatus(request.getStatus());
        return new UpdateProductStatusResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getStock(),
                product.getStatus()
        );
    }

    @Transactional
    public UpdateProductStockResponse updateStock(Long productId, UpdateProductStockRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        product.changeStock(request.getStockDelta());

        return new UpdateProductStockResponse(
                product.getId(),
                product.getStock(),
                product.getStatus()
        );
    }

    @Transactional
    public void delete(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        product.delete();
    }

    @Transactional
    public GetProductResponse getProduct(Long productId) {
        Product product = productRepository.findByIdAndIsDeletedFalse(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        return new GetProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getCreatedAt()
        );
    }

    @Transactional
    public Page<GetProductResponse> getAll(String keyword, int page, int size, String sort, String order) {
        PageRequest request = PageRequest.of(page - 1, size);
        return productRepository.searchProducts(keyword, sort, order, request).map(GetProductResponse::from);
    }
}
