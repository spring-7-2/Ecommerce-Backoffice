package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 주문 취소 결과를 반환하는 응답 DTO
 *
 * 주문 상태 변경, 취소 사유 저장 및 상품 재고 복구가
 * 정상적으로 완료된 이후 취소 결과를 반환한다.
 */
@Getter
@AllArgsConstructor
public class OrderCancelResponse {

    // 주문 고유 식별자
    private final Long orderId;

    // 주문번호
    private final String orderNumber;

    // 취소된 주문 상태 (CANCELED)
    private final OrderStatus status;

    // 주문 취소 사유
    private final String cancelReason;

    // 주문 최종 수정 일시
    private final LocalDateTime updatedAt;
}