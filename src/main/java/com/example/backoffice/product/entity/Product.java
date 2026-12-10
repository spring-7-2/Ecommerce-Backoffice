package com.example.backoffice.product.entity;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "products")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private ProductCategory category;
    private Integer price;
    private Integer stock;
    private String status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    public Product(String name, ProductCategory category, Integer price, Integer stock, String status, Admin admin) {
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
        this.status = productStatus.name();
        syncStatusWithStock();
    }

    private void syncStatusWithStock() {
        if (this.status.equals(ProductStatus.DISCONTINUED.name())) {
            return;
        }
        this.status = this.stock == 0
                ? ProductStatus.SOLD_OUT.name()
                : ProductStatus.ON_SALE.name();
    }

}
