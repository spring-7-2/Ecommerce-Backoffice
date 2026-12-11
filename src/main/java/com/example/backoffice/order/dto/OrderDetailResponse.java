package com.example.backoffice.order.dto;

import com.example.backoffice.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 주문 상세 조회 결과를 반환하는 응답 DTO
 *
 * 주문 정보, 고객 정보, 상품 정보 및 등록 관리자 정보를 제공한다.
 * 취소된 주문의 경우 주문 취소 사유도 함께 반환한다.
 */
@Getter
@AllArgsConstructor
public class OrderDetailResponse {

    // 주문 고유 식별자
    private final Long orderId;

    // 주문번호
    private final String orderNumber;

    // 주문 고객의 고유 식별자
    private final Long customerId;

    // 주문 고객의 이름
    private final String customerName;

    // 주문 고객의 이메일
    private final String customerEmail;

    // 주문 상품의 고유 식별자
    private final Long productId;

    // 주문 상품명
    private final String productName;

    // 주문 수량
    private final Integer quantity;

    // 주문 당시 상품 단가
    private final Long unitPrice;

    // 총 주문 금액
    private final Long totalPrice;

    // 현재 주문 상태
    private final OrderStatus status;

    // 주문 등록 관리자 ID (고객 직접 주문은 NULL)
    private final Long adminId;

    // 주문 등록 관리자 이름
    private final String adminName;

    // 주문 등록 관리자 이메일
    private final String adminEmail;

    // 주문 등록 관리자 역할
    private final String adminRole;

    // 주문 취소 사유 (취소되지 않은 주문은 NULL)
    private final String cancelReason;

    // 주문 생성 일시
    private final LocalDateTime createdAt;

    // 주문 최종 수정 일시
    private final LocalDateTime updatedAt;
}