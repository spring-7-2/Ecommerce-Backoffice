package com.example.backoffice.order.repository;

import com.example.backoffice.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 주문 데이터의 조회 및 저장을 담당하는 Repository
 *
 * JpaRepository를 상속하여 기본적인 CRUD 기능을 제공한다.
 * 주문 검색 및 필터링에 필요한 조회 메서드는 추후 추가한다.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 주문번호 중복 여부 확인
    boolean existsByOrderNumber(String orderNumber);
}