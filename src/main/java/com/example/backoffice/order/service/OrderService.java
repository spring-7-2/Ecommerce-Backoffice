package com.example.backoffice.order.service;

import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.order.dto.OrderStatusUpdateRequest;
import com.example.backoffice.order.dto.OrderStatusUpdateResponse;
import com.example.backoffice.order.entity.Order;
import com.example.backoffice.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.repository.CustomerRepository;
import com.example.backoffice.product.entity.Product;
import com.example.backoffice.product.entity.ProductStatus;
import com.example.backoffice.product.repository.ProductRepository;
import com.example.backoffice.order.dto.OrderCreateRequest;
import com.example.backoffice.order.dto.OrderCreateResponse;
import com.example.backoffice.order.dto.OrderListResponse;
import com.example.backoffice.order.dto.OrderPageResponse;
import com.example.backoffice.order.dto.OrderDetailResponse;
import com.example.backoffice.order.dto.OrderCancelRequest;
import com.example.backoffice.order.dto.OrderCancelResponse;
import com.example.backoffice.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;
import com.example.backoffice.order.util.OrderNumberGenerator;

/**
 * 주문 관리 비즈니스 로직을 담당하는 Service
 *
 * 주문 생성, 조회, 상태 변경 및 취소 기능을 처리한다.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final AdminRepository adminRepository;
    /**
     * 주문 취소
     *
     * 준비중인 주문만 취소할 수 있으며,
     * 주문 취소 시 상품 재고를 복구한다.
     */
    @Transactional
    public OrderCancelResponse cancelOrder(
            Long orderId,
            OrderCancelRequest request
    ) {

        // 1. 주문 조회 및 비관적 쓰기 잠금
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ORDER_NOT_FOUND
                ));

        // 2. 주문 상태 검증 및 취소 사유 저장
        order.cancel(request.getCancelReason());

        // 3. 상품 재고 복구
        // 3. 상품 잠금 조회 및 재고 복구
        Product product = productRepository
                .findByIdForOrderStockUpdate(
                        order.getProduct().getId()
                )
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND
                ));

        product.changeStock(order.getQuantity());

        // 4. 변경 사항 DB 반영 및 수정 일시 갱신
        orderRepository.flush();

        // 5. 주문 취소 응답 DTO 반환
        return new OrderCancelResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getCancelReason(),
                order.getUpdatedAt()
        );
    }
    /**
     * 주문 상세 조회
     *
     * 주문, 고객, 상품 및 관리자 정보를 반환한다.
     */
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrder(Long orderId) {

        // 1. 주문 존재 여부 확인
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ORDER_NOT_FOUND
                ));

        // 2. 고객, 상품, 관리자 정보 확인
        Customer customer = order.getCustomer();
        Product product = order.getProduct();
        Admin admin = order.getAdmin();

        // 3. 주문 상세 응답 DTO 반환
        return new OrderDetailResponse(
                order.getId(),
                order.getOrderNumber(),
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                product.getId(),
                product.getName(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalPrice(),
                order.getStatus(),
                admin == null ? null : admin.getId(),
                admin == null ? null : admin.getName(),
                admin == null ? null : admin.getEmail(),
                admin == null ? null : admin.getRole().name(),
                order.getCancelReason(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
    /**
     * 주문 목록 조회
     *
     * 검색, 고객별 필터, 상태 필터,
     * 페이징 및 정렬 기능을 제공한다.
     */
    @Transactional(readOnly = true)
    public OrderPageResponse getOrders(
            String keyword,
            Long customerId,
            OrderStatus status,
            int page,
            int size,
            String sort
    ) {

        // 1. 페이징 입력값 검증
        if (page < 1 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 2. 정렬 조건 분리
        String[] sortParts = sort.split(",", -1);

        if (sortParts.length != 2) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        String sortField = sortParts[0];
        String sortDirection = sortParts[1];

        // 3. 허용된 정렬 항목 검증
        if (!List.of("createdAt", "updatedAt", "totalPrice", "id")
                .contains(sortField)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 4. 정렬 방향 검증
        if (!sortDirection.equalsIgnoreCase("asc")
                && !sortDirection.equalsIgnoreCase("desc")) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 5. 페이징 및 정렬 설정
        PageRequest pageRequest = PageRequest.of(
                page - 1,
                size,
                Sort.by(
                        Sort.Direction.fromString(sortDirection),
                        sortField
                )
        );

        // 6. 검색어 공백 처리
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }

        // 7. 주문 조회
        Page<Order> orders = orderRepository.searchOrders(
                keyword,
                customerId,
                status,
                pageRequest
        );

        // 8. 주문 Entity를 응답 DTO로 변환
        List<OrderListResponse> content = orders.getContent()
                .stream()
                .map(order -> {
                    Admin admin = order.getAdmin();

                    return new OrderListResponse(
                            order.getId(),
                            order.getOrderNumber(),
                            order.getCustomer().getId(),
                            order.getCustomer().getName(),
                            order.getProduct().getId(),
                            order.getProduct().getName(),
                            order.getQuantity(),
                            order.getTotalPrice(),
                            order.getStatus(),
                            admin == null ? null : admin.getId(),
                            admin == null ? null : admin.getName(),
                            admin == null ? null : admin.getEmail(),
                            admin == null ? null : admin.getRole().name(),
                            order.getCreatedAt()
                    );
                })
                .toList();

        // 9. 주문 목록 및 페이징 정보 반환
        return new OrderPageResponse(
                content,
                page,
                size,
                orders.getTotalElements(),
                orders.getTotalPages()
        );
    }
    /**
     * 주문 상태 변경
     *
     * PENDING → SHIPPING
     * SHIPPING → DELIVERED
     *
     * 허용되지 않은 상태 전환은 Order Entity에서 검증한다.
     */
    /**
     * 신규 주문 생성
     *
     * 고객과 상품 정보를 확인한 후
     * 주문 금액을 계산하고 상품 재고를 차감한다.
     */
    @Transactional
    public OrderCreateResponse createOrder(
            Long adminId,
            OrderCreateRequest request
    ) {

        // 1. 주문 고객 확인
        Customer customer = customerRepository
                .findByIdAndIsDeletedFalse(request.getCustomerId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.CUSTOMER_NOT_FOUND
                ));

        // 2. 주문 상품 확인
        Product product = productRepository
                .findByIdForOrderStockUpdate(request.getProductId())
                .filter(item -> !item.isDeleted())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND
                ));

        // 3. 등록 관리자 확인
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ADMIN_UNAUTHORIZED
                ));

        // 4. 판매 가능한 상품인지 확인
        if (product.getStatus() != ProductStatus.ON_SALE) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 5. 주문 가능한 재고인지 확인
        if (product.getStock() < request.getQuantity()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        // 6. 주문 객체 생성
        Order order = Order.create(
                OrderNumberGenerator.generate(),
                customer,
                admin,
                product,
                request.getQuantity(),
                product.getPrice().longValue()
        );

        // 7. 상품 재고 차감
        product.changeStock(-request.getQuantity());

        // 8. 주문 저장
        Order savedOrder = orderRepository.saveAndFlush(order);

        // 9. 응답 DTO 반환
        return new OrderCreateResponse(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                customer.getId(),
                admin.getId(),
                product.getId(),
                savedOrder.getQuantity(),
                savedOrder.getUnitPrice(),
                savedOrder.getTotalPrice(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt()
        );
    }
    @Transactional
    public OrderStatusUpdateResponse updateOrderStatus(
            Long orderId,
            OrderStatusUpdateRequest request
    ) {
        // 1. 주문 존재 여부 확인
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ORDER_NOT_FOUND
                ));

        // 2. 주문 상태 변경 및 상태 전환 규칙 검증
        order.updateStatus(request.getStatus());

        // 3. 변경 사항을 DB에 반영하고 수정 일시 갱신
        orderRepository.flush();

        // 4. 상태 변경 결과를 응답 DTO로 반환
        return new OrderStatusUpdateResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getUpdatedAt()
        );
    }
}