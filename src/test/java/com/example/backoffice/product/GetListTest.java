package com.example.backoffice.product;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.product.dto.ProductPageResponse;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void 두_번째_페이지의_상품과_페이징_정보를_반환한다() {
        // 준비: 전체 11개 중 두 번째 페이지에 상품 1개가 있다고 가정
        Product product = mock(Product.class);
        Admin admin = mock(Admin.class);

        when(product.getId()).thenReturn(11L);
        when(product.getName()).thenReturn("키보드");
        when(product.getAdmin()).thenReturn(admin);
        when(admin.getName()).thenReturn("테스트 관리자");

        PageRequest secondPage = PageRequest.of(1, 10);
        when(productRepository.searchProducts(
                null, "created", "desc", null, null, secondPage
        )).thenReturn(new PageImpl<>(List.of(product), secondPage, 11));

        // 실행: API 기준 두 번째 페이지를 요청
        ProductPageResponse response =
                productService.getAll(null, 2, 10, "created", "desc", null, null);

        // 검증: 응답의 페이지 번호는 1부터 시작
        assertEquals(2, response.getPage());
        assertEquals(10, response.getSize());
        assertEquals(11L, response.getTotalElements());
        assertEquals(2, response.getTotalPages());

        assertEquals(1, response.getProducts().size());
        assertEquals("키보드", response.getProducts().get(0).getName());
        assertEquals("테스트 관리자", response.getProducts().get(0).getAdminName());

        verify(productRepository).searchProducts(
                null, "created", "desc", null, null, secondPage
        );
    }
}
