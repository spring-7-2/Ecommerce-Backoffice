package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 주문 생성 결과를 반환하는 응답 DTO
 *
 * 주문 생성이 완료된 후 주문번호, 고객 정보,
 * 상품 정보, 등록 관리자 정보 및 주문 금액을 반환한다.
 *
 * Entity를 직접 반환하지 않고 필요한 정보만 제공한다.
 */
@Getter
@AllArgsConstructor
public class OrderCreateResponse {

    // 주문 고유 식별자
    private final Long orderId;

    // 서버에서 자동 생성한 주문번호
    private final String orderNumber;

    // 주문 고객의 고유 식별자
    private final Long customerId;

    // 주문을 등록한 관리자의 고유 식별자
    private final Long adminId;

    // 주문 상품의 고유 식별자
    private final Long productId;

    // 주문 수량
    private final Integer quantity;

    // 주문 당시 상품 단가
    private final Long unitPrice;

    // 총 주문 금액
    private final Long totalPrice;

    // 주문 상태 (신규 주문은 PENDING)
    private final OrderStatus status;

    // 주문 생성 일시
    private final LocalDateTime createdAt;
}