package com.example.backoffice.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 주문 취소 요청 데이터를 전달받는 DTO
 *
 * 주문 취소 사유는 필수 입력 항목이며,
 * 최대 255자까지 입력할 수 있다.
 *
 * 주문 취소 가능 여부 및 상품 재고 복구는
 * Service에서 처리한다.
 */
@Getter
@NoArgsConstructor
public class OrderCancelRequest {

    // 주문 취소 사유
    @NotBlank(message = "주문 취소 사유는 필수입니다.")
    @Size(max = 255, message = "주문 취소 사유는 255자 이하여야 합니다.")
    private String cancelReason;
}