package com.example.backoffice.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 주문 생성 요청 데이터를 전달받는 DTO
 *
 * 고객 ID, 상품 ID, 주문 수량을 입력받는다.
 * 주문번호, 상품 단가, 총 주문 금액 및 등록 관리자 정보는
 * 클라이언트에서 입력받지 않고 서버에서 처리한다.
 */
@Getter
@NoArgsConstructor
public class OrderCreateRequest {

    // 주문 고객의 고유 식별자
    @NotNull(message = "고객 ID는 필수입니다.")
    @Min(value = 1, message = "고객 ID는 1 이상이어야 합니다.")
    private Long customerId;

    // 주문 상품의 고유 식별자
    @NotNull(message = "상품 ID는 필수입니다.")
    @Min(value = 1, message = "상품 ID는 1 이상이어야 합니다.")
    private Long productId;

    // 주문 수량 (최소 1개 이상)
    @NotNull(message = "주문 수량은 필수입니다.")
    @Min(value = 1, message = "주문 수량은 1 이상이어야 합니다.")
    private Integer quantity;
}