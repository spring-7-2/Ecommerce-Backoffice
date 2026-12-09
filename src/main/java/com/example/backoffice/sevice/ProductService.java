package com.example.backoffice.sevice;

import com.example.backoffice.dto.CreateProductRequest;
import com.example.backoffice.dto.CreateProductResponse;
import com.example.backoffice.entity.Product;
import com.example.backoffice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public CreateProductResponse save(CreateProductRequest request) {

        System.out.println("요청 DTO name: " + request.getName());

        Product product = new Product(
                request.getName(),
                request.getCategory(),
                request.getPrice(),
                request.getStock(),
                request.getStatus()
        );

        System.out.println("생성된 Product name: " + product.getName());

        Product saved = productRepository.save(product);
        return new CreateProductResponse(
                saved.getId(),
                saved.getName(),
                saved.getCategory(),
                saved.getPrice(),
                saved.getStock(),
                saved.getStatus()
        );
    }
}
