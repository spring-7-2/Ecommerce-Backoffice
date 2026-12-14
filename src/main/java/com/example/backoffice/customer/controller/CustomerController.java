package com.example.backoffice.customer.controller;

import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.session.SessionUtil;
import com.example.backoffice.customer.dto.*;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    // 고객 리스트 조회
    @GetMapping
    public ResponseEntity<ApiResponseDto<CustomerGetListResponseDto>> getCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) CustomerStatus status,
            HttpSession session) {
        SessionUtil.getLoginAdmin(session);
        CustomerGetListResponseDto result = customerService.getCustomers(keyword, page, size, sortBy, direction,
                status);
        return ApiResponseDto.ok("조회가 완료되었습니다.", result);
    }

    // 고객 상세 조회
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerGetResponseDto>> getCustomer(@PathVariable Long customerId,
            HttpSession session) {
        SessionUtil.getLoginAdmin(session);
        CustomerGetResponseDto result = customerService.getCustomer(customerId);
        return ApiResponseDto.ok("조회가 완료 되었습니다", result);
    }

    // 고객 정보 수정
    @PatchMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateCustomer(@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateRequest request, HttpSession session) {
        SessionUtil.getLoginAdmin(session);
        CustomerUpdateResponse result = customerService.updateCustomer(customerId, request);
        return ApiResponseDto.ok("수정이 완료 되었습니다", result);
    }

    // 고객 상태 변경
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateStatus(@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateStatusRequest request, HttpSession session) {
        SessionUtil.getLoginAdmin(session);
        CustomerUpdateResponse result = customerService.updateStatus(customerId, request);
        return ApiResponseDto.ok("상태 변경이 완료 되었습니다.", result);
    }

    // 고객 삭제
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long customerId, HttpSession session) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        customerService.delete(customerId);
        return ApiResponseDto.ok("삭제 되었습니다");
    }
}