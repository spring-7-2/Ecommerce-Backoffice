package com.example.backoffice.review.entity;

import com.example.backoffice.common.entity.BaseWithDeleteEntity;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.product.entity.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "reviews")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review extends BaseWithDeleteEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    // Order에 product가 아직 없어서 임시 참조
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false)
    private Integer rating;
    @Column(nullable = false, length = 1000)
    private String content;
    private Long deletedBy;

    public Review(Order order, Product product, Integer rating, String content) {
        if (order == null || product == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        if (content == null || content.isBlank() || content.length() > 1000) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        this.order = order;
        this.product = product;
        this.rating = rating;
        this.content = content.trim();
    }

    public void markDeletedBy(Long adminId) {
        this.deletedBy = adminId;
    }
}
