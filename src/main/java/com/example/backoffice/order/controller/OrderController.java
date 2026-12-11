package com.example.backoffice.order.controller;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.session.SessionUtil;
import com.example.backoffice.order.dto.OrderStatusUpdateRequest;
import com.example.backoffice.order.dto.OrderStatusUpdateResponse;
import com.example.backoffice.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 주문 관리 API 요청을 처리하는 Controller
 *
 * 주문 생성, 조회, 상태 변경 및 취소 요청을 처리한다.
 * 관리자 로그인 인증 및 요청 데이터 검증을 수행한다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    /**
     * 주문 상태 변경 API
     *
     * PATCH /api/orders/{orderId}/status
     *
     * PENDING → SHIPPING
     * SHIPPING → DELIVERED
     */
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponseDto<OrderStatusUpdateResponse>>
    updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusUpdateRequest request,
            HttpServletRequest httpRequest
    ) {
        // 1. 관리자 로그인 여부 확인
        SessionUtil.getLoginAdmin(httpRequest.getSession(false));

        // 2. 주문 상태 변경 Service 호출
        OrderStatusUpdateResponse response =
                orderService.updateOrderStatus(orderId, request);

        // 3. 공통 응답 형식으로 결과 반환
        return ApiResponseDto.ok(
                "주문 상태가 변경되었습니다.",
                response
        );
    }
}