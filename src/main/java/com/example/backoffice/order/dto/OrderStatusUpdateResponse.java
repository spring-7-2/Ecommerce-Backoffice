package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 주문 상태 변경 결과를 반환하는 응답 DTO
 *
 * 주문 식별 정보, 변경된 주문 상태 및
 * 주문 최종 수정 일시를 제공한다.
 */
@Getter
@AllArgsConstructor
public class OrderStatusUpdateResponse {

    // 주문 고유 식별자
    private final Long orderId;

    // 주문번호
    private final String orderNumber;

    // 변경된 주문 상태
    private final OrderStatus status;

    // 주문 최종 수정 일시
    private final LocalDateTime updatedAt;
}