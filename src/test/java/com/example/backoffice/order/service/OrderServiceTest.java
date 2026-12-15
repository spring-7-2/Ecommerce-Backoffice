package com.example.backoffice.order.service;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.order.dto.OrderStatusUpdateRequest;
import com.example.backoffice.order.dto.OrderStatusUpdateResponse;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.order.repository.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 주문 Service 단위 테스트
 *
 * Mockito를 활용하여 실제 데이터베이스 연결 없이
 * 주문 상태 변경 및 예외 처리 기능을 검증한다.
 */
class OrderServiceTest {

    private OrderRepository orderRepository;
    private OrderService orderService;

    // 각 테스트 실행 전에 새로운 객체를 생성한다.
    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);

        orderService = new OrderService(
                orderRepository,
                mock(CustomerRepository.class),
                mock(ProductRepository.class),
                mock(AdminRepository.class)
        );
    }

    // 테스트용 주문 객체 생성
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

    // 테스트용 상태 변경 요청 DTO 생성
    private OrderStatusUpdateRequest createRequest(
            OrderStatus status
    ) {
        OrderStatusUpdateRequest request =
                mock(OrderStatusUpdateRequest.class);

        when(request.getStatus()).thenReturn(status);

        return request;
    }

    // 준비중인 주문을 배송중으로 변경
    @Test
    void updateOrderStatusToShipping() {
        Order order = createOrder();

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        OrderStatusUpdateResponse response =
                orderService.updateOrderStatus(
                        1L,
                        createRequest(OrderStatus.SHIPPING)
                );

        assertEquals(OrderStatus.SHIPPING, response.getStatus());
        assertEquals(OrderStatus.SHIPPING, order.getStatus());
        assertEquals("TEST-ORDER-001", response.getOrderNumber());

        verify(orderRepository).findByIdForUpdate(1L);
        verify(orderRepository).flush();
    }

    // 배송중인 주문을 배송완료로 변경
    @Test
    void updateOrderStatusToDelivered() {
        Order order = createOrder();
        order.updateStatus(OrderStatus.SHIPPING);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        OrderStatusUpdateResponse response =
                orderService.updateOrderStatus(
                        1L,
                        createRequest(OrderStatus.DELIVERED)
                );

        assertEquals(OrderStatus.DELIVERED, response.getStatus());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());

        verify(orderRepository).flush();
    }

    // 존재하지 않는 주문의 상태 변경 요청
    @Test
    void cannotUpdateOrderNotFound() {
        when(orderRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        OrderStatusUpdateRequest request =
                createRequest(OrderStatus.SHIPPING);

        assertThrows(
                BusinessException.class,
                () -> orderService.updateOrderStatus(999L, request)
        );

        verify(orderRepository).findByIdForUpdate(999L);
        verify(orderRepository, never()).flush();
    }

    // 준비중인 주문을 배송완료로 직접 변경할 수 없다.
    @Test
    void cannotSkipOrderStatus() {
        Order order = createOrder();

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        OrderStatusUpdateRequest request =
                createRequest(OrderStatus.DELIVERED);

        assertThrows(
                BusinessException.class,
                () -> orderService.updateOrderStatus(1L, request)
        );

        assertEquals(OrderStatus.PENDING, order.getStatus());

        verify(orderRepository, never()).flush();
    }

    // 취소된 주문은 배송중으로 변경할 수 없다.
    @Test
    void cannotUpdateCanceledOrder() {
        Order order = createOrder();
        order.cancel("고객 요청");

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        OrderStatusUpdateRequest request =
                createRequest(OrderStatus.SHIPPING);

        assertThrows(
                BusinessException.class,
                () -> orderService.updateOrderStatus(1L, request)
        );

        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertEquals("고객 요청", order.getCancelReason());

        verify(orderRepository, never()).flush();
    }
}
