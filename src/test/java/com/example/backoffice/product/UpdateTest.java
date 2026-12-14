package com.example.backoffice.product;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

public class UpdateTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product(
                "아이폰", ProductCategory.ELECTRONIC, 1_500_000, 5,
                ProductStatus.ON_SALE, mock(Admin.class)
        );
    }

    @Test
    void 재고가_0이_되면_품절로_변경된다() {
        product.changeStock(-5);

        assertEquals(0, product.getStock());
        assertEquals(ProductStatus.SOLD_OUT, product.getStatus());
    }

    @Test
    void 품절_상품에_재고가_들어오면_판매중으로_변경된다() {
        product.changeStock(-5);
        product.changeStock(3);

        assertEquals(3, product.getStock());
        assertEquals(ProductStatus.ON_SALE, product.getStatus());
    }

    @Test
    void 재고가_있는_상품은_수동으로_품절_처리할_수_없다() {
        assertThrows(BusinessException.class,
                () -> product.updateProductStatus(ProductStatus.SOLD_OUT));

        assertEquals(ProductStatus.ON_SALE, product.getStatus());
    }

    @Test
    void 재고가_없는_상품은_수동으로_판매중_처리할_수_없다() {
        product.changeStock(-5);

        assertThrows(BusinessException.class,
                () -> product.updateProductStatus(ProductStatus.ON_SALE));

        assertEquals(ProductStatus.SOLD_OUT, product.getStatus());
    }

    @Test
    void 판매중_상품을_수동으로_단종하면_재고가_0이_되어도_단종을_유지한다() {
        product.updateProductStatus(ProductStatus.DISCONTINUED);
        assertEquals(ProductStatus.DISCONTINUED, product.getStatus());

        product.changeStock(-5);
        assertEquals(0, product.getStock());
        assertEquals(ProductStatus.DISCONTINUED, product.getStatus());
    }

    @Test
    void 품절_상품을_단종하면_재입고_후에도_수동으로_해제할_때까지_단종을_유지한다() {
        product.changeStock(-5);
        product.updateProductStatus(ProductStatus.DISCONTINUED);
        assertEquals(ProductStatus.DISCONTINUED, product.getStatus());

        product.changeStock(3);
        assertEquals(ProductStatus.DISCONTINUED, product.getStatus());

        product.updateProductStatus(ProductStatus.ON_SALE);
        assertEquals(ProductStatus.ON_SALE, product.getStatus());
    }
}

