package com.example.backoffice.customer.service;


import com.example.backoffice.customer.dto.CustomerGetResponseDto;
import com.example.backoffice.customer.dto.CustomerUpdateRequest;
import com.example.backoffice.customer.dto.CustomerUpdateResponse;
import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.entity.CustomerStatus;
import com.example.backoffice.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    // 고객 리스트 조회
    @Transactional(readOnly = true)
    public List<CustomerGetResponseDto> getCustomers(String keyword) {
        // 1. 고객 조회
        List<Customer> customers;
        if (keyword == null) {
            customers = customerRepository.findAll();
        } else {
            customers = customerRepository
                    .findByNameContainingOrEmailContaining(
                            keyword,
                            keyword
                    );
        }
        // 2. 고객 Entity를 DTO로 변환
        return customers.stream().map(customer -> new CustomerGetResponseDto(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail(),
                        customer.getPhoneNumber(),
                        customer.getStatus(),
                        customer.getCreatedAt()
                ))
                .toList();
    }

    // 고객 상세 조회
    @Transactional(readOnly = true)
    public CustomerGetResponseDto getCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new IllegalStateException("없는 고객 입니다."));
        return new CustomerGetResponseDto(customer.getId(), customer.getName(), customer.getEmail(), customer.getPhoneNumber(), customer.getStatus(), customer.getCreatedAt());
    }
    // 고객 정보 수정
    @Transactional
    public CustomerUpdateResponse updateCustomer(Long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new IllegalStateException("없는 고객 입니다."));
        customer.update(request.getName(), request.getEmail(), request.getPhoneNumber());
        return new CustomerUpdateResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }
    //고객 상태 변경
    @Transactional
    public CustomerUpdateResponse updateStatus(Long customerId, CustomerStatus customerStatus) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new IllegalStateException("없는 고객 입니다."));
        customer.updateStatus(customerStatus);
        return new CustomerUpdateResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }
    //고객 삭제
    public void delete(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new IllegalStateException("없는 고객 입니다."));
        customerRepository.deleteById(customerId);
    }

}
