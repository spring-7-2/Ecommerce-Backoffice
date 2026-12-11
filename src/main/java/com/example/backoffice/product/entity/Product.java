package com.example.backoffice.product.entity;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.common.entity.BaseEntity;
import com.example.backoffice.common.entity.BaseWithDeleteEntity;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "products")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseWithDeleteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private ProductCategory category;
    private Integer price;
    private Integer stock;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    public Product(String name, ProductCategory category, Integer price, Integer stock, ProductStatus status, Admin admin) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.admin = admin;
    }

    public void updateProductName(String name) {
        this.name = name;
    }
    public void updateProductCategory(ProductCategory category) {
        this.category = category;
    }
    public void updateProductPrice(Integer price) {
        this.price = price;
    }


    public void updateProductStatus(ProductStatus productStatus) {
        if (productStatus == null
            || (productStatus == ProductStatus.SOLD_OUT && this.stock > 0)
            || (productStatus == ProductStatus.ON_SALE && this.stock <= 0)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        syncStatusWithStock();
    }

    public void changeStock(int stockDelta){
        long nextStock = (long) this.stock + stockDelta;

        if (nextStock < Integer.MIN_VALUE || nextStock > Integer.MAX_VALUE) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        this.stock = (int) nextStock;
        syncStatusWithStock();
    }

        private void syncStatusWithStock() {
        if (this.status.equals(ProductStatus.DISCONTINUED)) {
            return;
        }
        this.status = this.stock <= 0
                ? ProductStatus.SOLD_OUT
                : ProductStatus.ON_SALE;
    }

}
