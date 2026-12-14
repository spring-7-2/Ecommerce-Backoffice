package com.example.backoffice.order.service;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.order.dto.OrderCreateRequest;
import com.example.backoffice.order.dto.OrderCreateResponse;
import com.example.backoffice.order.dto.OrderCancelRequest;
import com.example.backoffice.order.dto.OrderCancelResponse;
import com.example.backoffice.order.dto.OrderPageResponse;
import com.example.backoffice.order.dto.OrderDetailResponse;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.order.repository.OrderRepository;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductCategory;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 주문 생성, 조회, 취소 및 재고 변경 단위 테스트
 */
class OrderFlowServiceTest {

    private OrderRepository orderRepository;
    private CustomerRepository customerRepository;
    private ProductRepository productRepository;
    private AdminRepository adminRepository;

    private OrderService orderService;

    private Customer customer;
    private Admin admin;
    private Product product;

    @BeforeEach
    void setUp() {

        orderRepository = mock(OrderRepository.class);
        customerRepository = mock(CustomerRepository.class);
        productRepository = mock(ProductRepository.class);
        adminRepository = mock(AdminRepository.class);

        orderService = new OrderService(
                orderRepository,
                customerRepository,
                productRepository,
                adminRepository
        );

        customer = mock(Customer.class);
        admin = mock(Admin.class);

        // 실제 재고 변경 기능을 검증하기 위한 상품 객체
        product = spy(new Product(
                "테스트 상품",
                ProductCategory.ELECTRONIC,
                10000,
                50,
                ProductStatus.ON_SALE,
                admin
        ));

        doReturn(1L).when(product).getId();
    }

    // 주문 생성 요청 DTO 준비
    private OrderCreateRequest createRequest(int quantity) {

        OrderCreateRequest request =
                mock(OrderCreateRequest.class);

        when(request.getCustomerId()).thenReturn(1L);
        when(request.getProductId()).thenReturn(1L);
        when(request.getQuantity()).thenReturn(quantity);

        return request;
    }

    // 주문 생성에 필요한 Repository 응답 설정
    private void prepareCreation() {

        when(customerRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForOrderStockUpdate(1L))
                .thenReturn(Optional.of(product));

        when(adminRepository.findById(1L))
                .thenReturn(Optional.of(admin));
    }

    // 테스트용 주문 생성
    private Order createOrder() {

        return Order.create(
                "TEST-ORDER-001",
                customer,
                admin,
                product,
                3,
                10000L
        );
    }

    // 주문 취소 요청 DTO 준비
    private OrderCancelRequest cancelRequest() {

        OrderCancelRequest request =
                mock(OrderCancelRequest.class);

        when(request.getCancelReason())
                .thenReturn("고객 요청");

        return request;
    }

    // 1. 정상 주문 생성 및 재고 차감
    @Test
    void createOrderAndDecreaseStock() {

        prepareCreation();

        when(orderRepository.saveAndFlush(any(Order.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        OrderCreateResponse response =
                orderService.createOrder(
                        1L,
                        createRequest(3)
                );

        assertEquals(3, response.getQuantity());
        assertEquals(30000L, response.getTotalPrice());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertEquals(47, product.getStock());

        verify(orderRepository)
                .saveAndFlush(any(Order.class));
    }

    // 2. 재고 부족 시 주문 생성 방지
    @Test
    void cannotCreateOrderWhenStockIsInsufficient() {

        prepareCreation();

        assertThrows(
                BusinessException.class,
                () -> orderService.createOrder(
                        1L,
                        createRequest(51)
                )
        );

        assertEquals(50, product.getStock());

        verify(orderRepository, never())
                .saveAndFlush(any(Order.class));
    }

    // 3. 정상 주문 취소 및 재고 복구
    @Test
    void cancelOrderAndRestoreStock() {

        Order order = createOrder();

        product.changeStock(-3);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForOrderStockUpdate(1L))
                .thenReturn(Optional.of(product));

        OrderCancelResponse response =
                orderService.cancelOrder(
                        1L,
                        cancelRequest()
                );

        assertEquals(OrderStatus.CANCELED, response.getStatus());
        assertEquals("고객 요청", response.getCancelReason());
        assertEquals(50, product.getStock());

        verify(orderRepository).flush();
    }

    // 4. 이미 취소된 주문의 중복 취소 방지
    @Test
    void cannotCancelAlreadyCanceledOrder() {

        Order order = createOrder();

        order.cancel("최초 취소");

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                BusinessException.class,
                () -> orderService.cancelOrder(
                        1L,
                        cancelRequest()
                )
        );

        assertEquals(50, product.getStock());

        assertEquals("최초 취소", order.getCancelReason());

        verifyNoInteractions(productRepository);

        verify(orderRepository, never()).flush();
    }

    // 5. 주문 목록이 없을 때 빈 목록 반환
    @Test
    void getEmptyOrderList() {

        when(orderRepository.searchOrders(
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(Page.empty(PageRequest.of(0, 10)));

        OrderPageResponse response =
                orderService.getOrders(
                        null,
                        null,
                        null,
                        1,
                        10,
                        "createdAt,desc"
                );

        assertTrue(response.getContent().isEmpty());
        assertEquals(0L, response.getTotalElements());
        assertEquals(0, response.getTotalPages());
    }

    // 6. 주문 상세 조회
    @Test
    void getOrderDetail() {

        Order order = createOrder();
        when(admin.getRole()).thenReturn(AdminRole.SUPER_ADMIN);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        OrderDetailResponse response =
                orderService.getOrder(1L);

        assertEquals("TEST-ORDER-001", response.getOrderNumber());
        assertEquals("테스트 상품", response.getProductName());
        assertEquals(3, response.getQuantity());
        assertEquals(10000L, response.getUnitPrice());
        assertEquals(30000L, response.getTotalPrice());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertNull(response.getCancelReason());
    }
}