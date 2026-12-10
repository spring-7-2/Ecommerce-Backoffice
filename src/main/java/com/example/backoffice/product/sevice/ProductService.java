package com.example.backoffice.product.sevice;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.product.dto.CreateProductRequest;
import com.example.backoffice.product.dto.CreateProductResponse;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final AdminRepository adminRepository;

    @Transactional
    public CreateProductResponse save(CreateProductRequest request, Long adminId) {
        Admin admin = adminRepository.findById(request.getAdminId()).orElseThrow(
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
}
