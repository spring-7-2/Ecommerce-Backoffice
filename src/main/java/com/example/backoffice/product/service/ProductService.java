package com.example.backoffice.product.sevice;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.dto.UpdateProductRequest;
import com.example.backoffice.product.dto.UpdateProductResponse;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                request.getCategory().name(),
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
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
        );
        if (request.getName() != null) {
            product.updateProductName(request.getName());
        }
        if (request.getCategory() != null) {
            product.updateProductCategory(request.getCategory().name());
        }
        if (request.getPrice() != null) {
            product.updateProductPrice(request.getPrice());
        }
        return new UpdateProductResponse(
                product.getId(),
                product.getName(),
                ProductCategory.valueOf(product.getName()),
                product.getPrice()
        );
    }
}
