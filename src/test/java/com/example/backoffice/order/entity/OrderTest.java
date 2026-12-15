package com.example.backoffice.order.entity;

import com.example.backoffice.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import com.example.backoffice.product.entity.Product;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * 주문 상태 변경 및 취소 규칙을 검증하는 테스트 클래스
 */
class OrderTest {

    // 테스트에 사용할 주문 객체 생성
    private Order createOrder() {
        return Order.create(
                "TEST-ORDER-001",
                null,
                null,
                mock(Product.class),
                2,
                10000L
        );
    }
    // 신규 주문의 초기 상태 검증
    @Test
    void createOrderStatus() {
        Order order = createOrder();

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    // 준비중에서 배송중으로 변경
    @Test
    void updateStatusToShipping() {
        Order order = createOrder();

        order.updateStatus(OrderStatus.SHIPPING);

        assertEquals(OrderStatus.SHIPPING, order.getStatus());
    }

    // 준비중에서 배송완료로 바로 변경할 수 없는지 검증
    @Test
    void invalidStatusTransition() {
        Order order = createOrder();

        assertThrows(
                BusinessException.class,
                () -> order.updateStatus(OrderStatus.DELIVERED)
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }
    // 배송중에서 배송완료로 변경
    @Test
    void updateStatusToDelivered() {
        Order order = createOrder();

        order.updateStatus(OrderStatus.SHIPPING);
        order.updateStatus(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    // 배송중에서 준비중으로 되돌릴 수 없는지 검증
    @Test
    void cannotReturnToPending() {
        Order order = createOrder();

        order.updateStatus(OrderStatus.SHIPPING);

        assertThrows(
                BusinessException.class,
                () -> order.updateStatus(OrderStatus.PENDING)
        );

        assertEquals(OrderStatus.SHIPPING, order.getStatus());
    }
    // 준비중인 주문을 정상적으로 취소
    @Test
    void cancelPendingOrder() {
        Order order = createOrder();

        order.cancel("고객 요청");

        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertEquals("고객 요청", order.getCancelReason());
    }

    // 배송중인 주문은 취소할 수 없는지 검증
    @Test
    void cannotCancelShippingOrder() {
        Order order = createOrder();

        order.updateStatus(OrderStatus.SHIPPING);

        assertThrows(
                BusinessException.class,
                () -> order.cancel("고객 요청")
        );

        assertEquals(OrderStatus.SHIPPING, order.getStatus());
        assertNull(order.getCancelReason());
    }

    // 이미 취소된 주문은 다시 취소할 수 없는지 검증
    @Test
    void cannotCancelAlreadyCanceledOrder() {
        Order order = createOrder();

        order.cancel("최초 취소 사유");

        assertThrows(
                BusinessException.class,
                () -> order.cancel("두 번째 취소 요청")
        );

        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertEquals("최초 취소 사유", order.getCancelReason());
    }
    // 취소 사유가 NULL인 경우 취소 차단
    @Test
    void cannotCancelWithNullReason() {
        Order order = createOrder();

        assertThrows(
                BusinessException.class,
                () -> order.cancel(null)
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNull(order.getCancelReason());
    }

    // 취소 사유가 공백인 경우 취소 차단
    @Test
    void cannotCancelWithBlankReason() {
        Order order = createOrder();

        assertThrows(
                BusinessException.class,
                () -> order.cancel("   ")
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNull(order.getCancelReason());
    }

    // 취소 사유가 255자를 초과하는 경우 취소 차단
    @Test
    void cannotCancelWithTooLongReason() {
        Order order = createOrder();

        String cancelReason = "가".repeat(256);

        assertThrows(
                BusinessException.class,
                () -> order.cancel(cancelReason)
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNull(order.getCancelReason());
    }
}