package com.example.backoffice.customer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.jwt.JwtUtil;
import com.example.backoffice.customer.dto.CustomerGetListResponseDto;
import com.example.backoffice.customer.dto.CustomerGetResponseDto;
import com.example.backoffice.customer.dto.CustomerUpdateRequest;
import com.example.backoffice.customer.dto.CustomerUpdateResponse;
import com.example.backoffice.customer.dto.CustomerUpdateStatusRequest;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.service.CustomerService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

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
            HttpServletRequest httpRequest) {
        JwtUtil.getLoginAdminId(httpRequest);
        CustomerGetListResponseDto result = customerService.getCustomers(keyword, page, size, sortBy, direction,
                status);
        return ApiResponseDto.ok("조회가 완료되었습니다.", result);
    }

    // 고객 상세 조회
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerGetResponseDto>> getCustomer(@PathVariable Long customerId,
            HttpServletRequest httpRequest) {
        JwtUtil.getLoginAdminId(httpRequest);
        CustomerGetResponseDto result = customerService.getCustomer(customerId);
        return ApiResponseDto.ok("조회가 완료 되었습니다", result);
    }

    // 고객 정보 수정
    @PatchMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateCustomer(@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateRequest request, HttpServletRequest httpRequest) {
        JwtUtil.getLoginAdminId(httpRequest);
        CustomerUpdateResponse result = customerService.updateCustomer(customerId, request);
        return ApiResponseDto.ok("수정이 완료 되었습니다", result);
    }

    // 고객 상태 변경
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateStatus(@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateStatusRequest request, HttpServletRequest httpRequest) {
        JwtUtil.getLoginAdminId(httpRequest);
        CustomerUpdateResponse result = customerService.updateStatus(customerId, request);
        return ApiResponseDto.ok("상태 변경이 완료 되었습니다.", result);
    }

    // 고객 삭제
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long customerId, HttpServletRequest httpRequest) {
        JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        customerService.delete(customerId);
        return ApiResponseDto.ok("삭제 되었습니다");
    }
}