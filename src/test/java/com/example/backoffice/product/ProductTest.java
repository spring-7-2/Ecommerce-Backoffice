package com.example.backoffice.product;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
public class ProductTest {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @Test
    void 상품목록보기_테스트() {
        PageRequest firstPage = PageRequest.of(0, 10);
        Page<Product> products = productRepository.searchProducts(
                "키보드", "createdAt", "desc", ProductCategory.ELECTRONIC, ProductStatus.ON_SALE, firstPage);

        products.getContent().forEach(product -> System.out.println(product.getName()));

    }

    @BeforeEach
    void setUp() {
        Admin admin = adminRepository.save(new Admin(
                "테스트 관리자",
                "product-test@example.com",
                "test-password",
                "01012345678",
                AdminRole.OPERATION_ADMIN
        ));

        productRepository.saveAndFlush(new Product(
                "무선 키보드",
                ProductCategory.ELECTRONIC,
                39_000,
                10,
                ProductStatus.ON_SALE,
                admin
        ));

        productRepository.saveAndFlush(new Product(
                "아이폰 18",
                ProductCategory.ELECTRONIC,
                1_800_000,
                20,
                ProductStatus.ON_SALE,
                admin
        ));

        productRepository.saveAndFlush(new Product(
                "가방",
                ProductCategory.FASHION,
                50_000,
                10,
                ProductStatus.ON_SALE,
                admin
        ));


    }
}
