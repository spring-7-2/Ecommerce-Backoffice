package com.example.backoffice.customer.controller;


import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.customer.dto.CustomerGetResponseDto;
import com.example.backoffice.customer.dto.CustomerUpdateRequest;
import com.example.backoffice.customer.dto.CustomerUpdateResponse;
import com.example.backoffice.customer.dto.CustomerUpdateStatusRequest;
import com.example.backoffice.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor

public class CustomerController {

    private final CustomerService customerService;

    // 고객 리스트 조회
    @GetMapping("/api/customers")
    public ResponseEntity<ApiResponseDto<List<CustomerGetResponseDto>>> getCustomers(@RequestParam(required = false) String keyword) {
        List<CustomerGetResponseDto> result = customerService.getCustomers(keyword);
        return ApiResponseDto.ok("조회가 완료 되었습니다",result);
    }

    // 고객 상세 조회
    @GetMapping("/api/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerGetResponseDto>>getCustomer(@PathVariable Long customerId) {
        CustomerGetResponseDto result = customerService.getCustomer(customerId);
        return ApiResponseDto.ok("조회가 완료 되었습니다",result);
    }

    // 고객 정보 수정
    @PatchMapping("/api/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateCustomer(@PathVariable Long customerId, @RequestBody CustomerUpdateRequest request) {
    CustomerUpdateResponse result = customerService.updateCustomer(customerId, request);
    return ApiResponseDto.ok("수정이 완료 되었습니다",result);
    }

    // 고객 상태 변경
    @PatchMapping("/api/customers/{customerId}/status")
    public ResponseEntity<ApiResponseDto<CustomerUpdateResponse>> updateStatus(@PathVariable Long customerId, @RequestBody CustomerUpdateStatusRequest request) {
    CustomerUpdateResponse result = customerService.updateStatus(customerId, request);
    return ApiResponseDto.ok("상태 변경이 완료 되었습니다.",result);
    }

    // 고객 삭제
    @DeleteMapping("/api/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long customerId) {
    customerService.delete(customerId);
    return ApiResponseDto.ok("삭제 되었습니다");
    }

    }



