package com.example.backoffice.order.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.security.AdminPrincipal;
import com.example.backoffice.order.dto.OrderCancelRequest;
import com.example.backoffice.order.dto.OrderCancelResponse;
import com.example.backoffice.order.dto.OrderCreateRequest;
import com.example.backoffice.order.dto.OrderCreateResponse;
import com.example.backoffice.order.dto.OrderDetailResponse;
import com.example.backoffice.order.dto.OrderPageResponse;
import com.example.backoffice.order.dto.OrderStatusUpdateRequest;
import com.example.backoffice.order.dto.OrderStatusUpdateResponse;
import com.example.backoffice.order.entity.OrderStatus;
import com.example.backoffice.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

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
     * 주문 취소 API
     *
     * PATCH /api/orders/{orderId}/cancel
     */
    // 1. 관리자 로그인 여부 확인
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponseDto<OrderCancelResponse>>
    cancelOrder(
            @PathVariable("orderId") Long orderId,
            @Valid @RequestBody OrderCancelRequest request,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        // 2. 주문 취소 Service 호출
        OrderCancelResponse response =
                orderService.cancelOrder(orderId, request);

        // 3. 공통 응답 형식으로 반환
        return ApiResponseDto.ok(
                "주문이 취소되었습니다.",
                response
        );
    }
    /**
     * 주문 상세 조회 API
     *
     * GET /api/orders/{orderId}
     */
    // 1. 관리자 로그인 여부 확인
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponseDto<OrderDetailResponse>>
    getOrder(
            @PathVariable("orderId") Long orderId,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        // 2. 주문 상세 조회 Service 호출
        OrderDetailResponse response =
                orderService.getOrder(orderId);

        // 3. 공통 응답 형식으로 결과 반환
        return ApiResponseDto.ok(
                "주문 상세 정보를 조회했습니다.",
                response
        );
    }
    /**
     * 주문 목록 조회 API
     *
     * GET /api/orders
     */
    // 1. 관리자 로그인 여부 확인
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponseDto<OrderPageResponse>>
    getOrders(
            @RequestParam(name = "keyword", required = false)
            String keyword,

            @RequestParam(name = "customerId", required = false)
            Long customerId,

            @RequestParam(name = "status", required = false)
            OrderStatus status,

            @RequestParam(name = "page", defaultValue = "1")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size,

            @RequestParam(name = "sort", defaultValue = "createdAt,desc")
            String sort,

            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        // 2. 주문 목록 조회 Service 호출
        OrderPageResponse response = orderService.getOrders(
                keyword,
                customerId,
                status,
                page,
                size,
                sort
        );

        // 3. 공통 응답 형식으로 반환
        return ApiResponseDto.ok(
                "주문 목록을 조회했습니다.",
                response
        );
    }
    /**
     * 주문 생성 API
     *
     * POST /api/orders
     */
    // 1. 관리자 로그인 여부 확인
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ApiResponseDto<OrderCreateResponse>>
    createOrder(
            @Valid @RequestBody OrderCreateRequest request,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        Long loginAdminId = principal.adminId();

        // 2. 주문 생성 Service 호출
        OrderCreateResponse response =
                orderService.createOrder(
                        loginAdminId,
                        request
                );

        // 3. 공통 응답 형식으로 결과 반환
        return ApiResponseDto.created(
                "주문이 생성되었습니다.",
                response
        );
    }
    /**
     * 주문 상태 변경 API
     *
     * PATCH /api/orders/{orderId}/status
     *
     * PENDING → SHIPPING
     * SHIPPING → DELIVERED
     */
    // 1. 관리자 로그인 여부 확인
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponseDto<OrderStatusUpdateResponse>>
    updateOrderStatus(
            @PathVariable("orderId") Long orderId,
            @Valid @RequestBody OrderStatusUpdateRequest request,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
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