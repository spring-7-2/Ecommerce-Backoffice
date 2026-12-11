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

/**
 * 주문 관리 비즈니스 로직을 담당하는 Service
 *
 * 주문 생성, 조회, 상태 변경 및 취소 기능을 처리한다.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * 주문 상태 변경
     *
     * PENDING → SHIPPING
     * SHIPPING → DELIVERED
     *
     * 허용되지 않은 상태 전환은 Order Entity에서 검증한다.
     */
    @Transactional
    public OrderStatusUpdateResponse updateOrderStatus(
            Long orderId,
            OrderStatusUpdateRequest request
    ) {
        // 1. 주문 존재 여부 확인
        Order order = orderRepository.findById(orderId)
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