package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 주문 목록 조회 시 개별 주문 정보를 반환하는 응답 DTO
 *
 * 관리자가 주문 목록에서 고객, 상품, 주문 금액,
 * 배송 상태 및 등록 관리자 정보를 확인할 수 있도록 한다.
 */
@Getter
@AllArgsConstructor
public class OrderListResponse {

    // 주문 고유 식별자
    private final Long orderId;

    // 주문번호
    private final String orderNumber;

    // 주문 고객의 고유 식별자
    private final Long customerId;

    // 주문 고객의 이름
    private final String customerName;

    // 주문 상품의 고유 식별자
    private final Long productId;

    // 주문 상품명
    private final String productName;

    // 주문 수량
    private final Integer quantity;

    // 총 주문 금액
    private final Long totalPrice;

    // 현재 주문 상태
    private final OrderStatus status;

    // 주문 등록 관리자 ID (고객 직접 주문은 NULL)
    private final Long adminId;

    // 주문 등록 관리자 이름 (고객 직접 주문은 NULL)
    private final String adminName;

    // 주문 등록 관리자 이메일
    private final String adminEmail;

    // 주문 등록 관리자 역할
    private final String adminRole;

    // 주문 생성 일시
    private final LocalDateTime createdAt;
}