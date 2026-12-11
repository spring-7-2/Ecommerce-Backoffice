package com.example.backoffice.order.entity;

/**
 * 주문 상태를 관리하는 Enum
 *
 * 일반 상태 변경: PENDING → SHIPPING → DELIVERED
 * 주문 취소: PENDING → CANCELED
 *
 * 배송중, 배송완료 상태에서는 주문을 취소할 수 없다.
 */
public enum OrderStatus {

    // 준비중: 주문 생성 시 설정되는 초기 상태
    PENDING,

    // 배송중: 상품 배송이 시작된 상태
    SHIPPING,

    // 배송완료: 상품 배송이 완료된 상태
    DELIVERED,

    // 취소됨: 주문 취소 및 재고 복구가 완료된 상태
    CANCELED
}