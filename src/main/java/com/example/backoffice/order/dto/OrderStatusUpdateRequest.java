package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 주문 상태 변경 요청 데이터를 전달받는 DTO
 *
 * 변경할 주문 상태를 입력받는다.
 * 허용되는 상태 전환은 PENDING → SHIPPING,
 * SHIPPING → DELIVERED이다.
 *
 * 주문 취소는 별도의 주문 취소 API에서 처리한다.
 */
@Getter
@NoArgsConstructor
public class OrderStatusUpdateRequest {

    // 변경할 주문 상태
    @NotNull(message = "변경할 주문 상태는 필수입니다.")
    private OrderStatus status;
}