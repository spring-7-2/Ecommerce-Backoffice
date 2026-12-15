package com.example.backoffice.customer.service;

import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.customer.dto.*;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    // 고객 리스트 조회
    @Transactional(readOnly = true)
    public CustomerGetListResponseDto getCustomers(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction,
            CustomerStatus status) {
        // 정렬 기준 설정
        Sort sort;
        if (direction.equalsIgnoreCase("asc")) {
            sort = Sort.by(sortBy).ascending();
        } else if (direction.equalsIgnoreCase("desc")) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        // 페이징 입력값 검증
        if (page < 1 || size < 1) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        // 정렬 기준 필드 검증
        if (!sortBy.equals("name") &&
                !sortBy.equals("email") &&
                !sortBy.equals("createdAt")) {

            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        // 1. 고객 조회
        Page<Customer> customers;
        if (keyword == null || keyword.isBlank()) {
            if (status == null) {
                // 1. 전체 고객 조회
                customers = customerRepository.findByIsDeletedFalse(pageable);
            } else {
                // 2. 상태만 검색
                customers = customerRepository.findByStatusAndIsDeletedFalse(
                        status, pageable);
            }
        } else {

            if (status == null) {
                // 3. 이름 또는 이메일 검색
                customers = customerRepository
                        .findByNameContainingAndIsDeletedFalseOrEmailContainingAndIsDeletedFalse(
                                keyword, keyword, pageable);
            } else {
                // 4. 이름 또는 이메일 검색 + 상태 필터
                customers = customerRepository
                        .findByNameContainingAndStatusAndIsDeletedFalseOrEmailContainingAndStatusAndIsDeletedFalse(
                                keyword, status, keyword, status, pageable);
            }
        }
        // 2. 고객 Entity를 DTO로 변환
        List<CustomerGetResponseDto> result = customers.stream()
                .map(customer -> new CustomerGetResponseDto(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail(),
                        customer.getPhoneNumber(),
                        customer.getStatus(),
                        customer.getCreatedAt()))
                .toList();
        // 3. 페이징 정보 생성
        CustomerGetListResponseDto.Pagination pagination = new CustomerGetListResponseDto.Pagination(
                customers.getNumber() + 1,
                customers.getSize(),
                customers.getTotalElements(),
                customers.getTotalPages());

        return new CustomerGetListResponseDto(result, pagination);
    }

    // 고객 상세 조회
    @Transactional(readOnly = true)
    public CustomerGetResponseDto getCustomer(Long customerId) {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        return new CustomerGetResponseDto(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getStatus(),
                customer.getCreatedAt());
    }

    // 고객 정보 수정
    @Transactional
    public CustomerUpdateResponse updateCustomer(Long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));

        // 이메일 중복 검증
        String normalizedEmail = null;
        if (request.getEmail() != null) {
            normalizedEmail = request.getEmail().trim().toLowerCase();
            if (!normalizedEmail.isBlank()
                    && customerRepository.existsByEmailAndIdNot(request.getEmail(), customerId)) {
                throw new BusinessException(ErrorCode.DUPLICATE_ADMIN_EMAIL);
            }
        }
        customer.update(request.getName(), request.getEmail(), request.getPhoneNumber());
        return new CustomerUpdateResponse(customer.getId(), customer.getName(), customer.getEmail(),
                customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt());
    }

    // 고객 상태 변경
    @Transactional
    public CustomerUpdateResponse updateStatus(Long customerId, CustomerUpdateStatusRequest request) {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        customer.updateStatus(request.getStatus());
        return new CustomerUpdateResponse(customer.getId(), customer.getName(), customer.getEmail(),
                customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt());
    }

    // 고객 삭제
    @Transactional
    public void delete(Long customerId) {
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(customerId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.CUSTOMER_NOT_FOUND));
        customer.delete();
    }

}
