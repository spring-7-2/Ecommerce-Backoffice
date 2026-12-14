package com.example.backoffice.order.repository;

import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.repository.query.Param;

/**
 * 주문 데이터의 조회 및 저장을 담당하는 Repository
 *
 * JpaRepository를 상속하여 기본적인 CRUD 기능을 제공한다.
 * 주문 검색, 상태 필터링 및 페이징 기능을 제공한다.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 주문번호 중복 여부 확인
    boolean existsByOrderNumber(String orderNumber);
    // 주문 상태 변경 및 취소 시 비관적 쓰기 잠금 적용
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :orderId")
    Optional<Order> findByIdForUpdate(
            @Param("orderId") Long orderId
    );
    /**
     * 주문 목록 검색 및 필터링
     *
     * 주문번호 또는 고객명으로 검색할 수 있다.
     * 고객 ID와 주문 상태를 선택적으로 필터링한다.
     * 검색 조건이 NULL이면 해당 조건을 적용하지 않는다.
     * Pageable을 통해 페이징 및 정렬을 처리한다.
     */
    @Query("""
            SELECT o
            FROM Order o
            JOIN o.customer c
            WHERE (:keyword IS NULL
                OR o.orderNumber LIKE CONCAT('%', :keyword, '%')
                OR c.name LIKE CONCAT('%', :keyword, '%'))
            AND (:customerId IS NULL OR c.id = :customerId)
            AND (:status IS NULL OR o.status = :status)
            """)
    Page<Order> searchOrders(
            @Param("keyword") String keyword,
            @Param("customerId") Long customerId,
            @Param("status") OrderStatus status,
            Pageable pageable
    );

    long countByStatus(OrderStatus status);
    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime start, LocalDateTime end);
    // 논리 삭제 반영 후 아래 코드로 수정
    // long countByIsDeletedFalseAndStatus();
    // long countByIsDeletedFalseAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.status <> :canceledStatus
            """)
    long sumTotalSales(@Param("canceledStatus") OrderStatus canceledStatus);

    @Query("""
            SELECT COALESCE(SUM(o.totalPrice), 0)
            FROM Order o
            WHERE o.createdAt >= :start
            AND o.createdAt < :end
            AND o.status <> :canceledStatus
            """)
    long sumTodaySales(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("canceledStatus") OrderStatus canceledStatus
    );

    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.customer
            ORDER BY o.createdAt DESC, o.id DESC
            """)
    List<Order> findRecentOrders(Pageable pageable);
}
