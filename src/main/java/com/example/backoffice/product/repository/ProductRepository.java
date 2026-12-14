package com.example.backoffice.product.repository;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByIdAndIsDeletedFalse(Long productId);
    // 주문 생성 및 취소 시 상품 재고 동시성 제어
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :productId")
    Optional<Product> findByIdForOrderStockUpdate(
            @Param("productId") Long productId
    );
    @Query(
            value = """
                select p
                from Product p
                where p.isDeleted = false
                  and (:keyword is null
                       or lower(p.name) like lower(concat('%', :keyword, '%')))
                  and (:category is null or p.category = :category)
                  and (:status is null or p.status = :status)
                order by
                    case when :sort = 'price' and :order = 'asc' then p.price end asc,
                    case when :sort = 'price' and :order = 'desc' then p.price end desc,
                    case when :sort = 'stock' and :order = 'asc' then p.stock end asc,
                    case when :sort = 'stock' and :order = 'desc' then p.stock end desc,
                    case when :sort = 'created' and :order = 'asc' then p.createdAt end asc,
                    case when :sort = 'created' and :order = 'desc' then p.createdAt end desc,
                    p.id asc
                """,
            countQuery = """
                select count(p)
                from Product p
                where p.isDeleted = false
                  and (:keyword is null
                       or lower(p.name) like lower(concat('%', :keyword, '%')))
                  and (:category is null or p.category = :category)
                  and (:status is null or p.status = :status)
                """
    )
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("sort") String sort,
            @Param("order") String order,
            @Param("category") ProductCategory category,
            @Param("status") ProductStatus status,
            Pageable pageable
    );

    List<Product> admin(Admin admin);
    long countByIsDeletedFalse();
    long countByIsDeletedFalseAndStockLessThanEqual(Integer stock);
    long countByIsDeletedFalseAndCategory(ProductCategory category);
}

