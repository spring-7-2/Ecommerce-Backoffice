package com.example.backoffice.order.entity;

import com.example.backoffice.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.admin.entity.Admin;
/**
 * 주문 정보를 관리하는 Entity
 *
 * 하나의 주문에는 한 종류의 상품만 포함되며,
 * 동일한 상품의 주문 개수는 quantity 필드로 관리한다.
 *
 * BaseEntity를 상속하여 생성 일시와 수정 일시를 관리한다.
 */
@Getter
@Entity
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

    // 주문 고유 식별자 (PK, 자동 증가)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 주문번호 (중복 및 NULL 허용 불가)
    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber;
    // 주문한 고객 정보 (고객 1 : 주문 N)
    // 모든 주문에는 반드시 고객 정보가 존재해야 한다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // 주문을 등록한 관리자 정보 (관리자 1 : 주문 N)
    // 고객이 직접 주문한 경우 관리자 정보는 NULL을 허용한다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = true)
    private Admin admin;

    // 주문 수량
    @Column(nullable = false)
    private Integer quantity;

    // 주문 당시 상품 단가
    // 상품 가격이 변경되더라도 기존 주문의 단가는 유지한다.
    @Column(nullable = false)
    private Long unitPrice;

    // 총 주문 금액 (주문 당시 상품 단가 × 주문 수량)
    @Column(nullable = false)
    private Long totalPrice;

    // 주문 상태 (준비중, 배송중, 배송완료, 취소됨)
    // Enum 값을 문자열 형태로 데이터베이스에 저장한다.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    // 주문 취소 사유 (취소되지 않은 주문은 NULL)
    @Column(length = 255)
    private String cancelReason;

    /**
     * 주문 객체를 생성하는 정적 팩토리 메서드
     *
     * 주문 당시 상품 단가와 수량을 기준으로 총 금액을 계산하고,
     * 신규 주문의 초기 상태를 PENDING(준비중)으로 설정한다.
     */
    /**
     * 주문 객체를 생성하는 정적 팩토리 메서드
     *
     * 주문한 고객과 등록 관리자 정보를 연결한다.
     * 주문 당시 상품 단가와 수량을 기준으로 총 금액을 계산하고,
     * 신규 주문의 초기 상태를 PENDING(준비중)으로 설정한다.
     */
    public static Order create(
            String orderNumber,
            Customer customer,
            Admin admin,
            Integer quantity,
            Long unitPrice
    ) {
        Order order = new Order();

        order.orderNumber = orderNumber;
        order.customer = customer;
        order.admin = admin;
        order.quantity = quantity;
        order.unitPrice = unitPrice;
        order.totalPrice = unitPrice * quantity;
        order.status = OrderStatus.PENDING;

        return order;
    }
}