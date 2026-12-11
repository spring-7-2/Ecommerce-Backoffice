package com.example.backoffice.customer.repository;

import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.entity.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    // 이름 또는 이메일 검색
    Page<Customer> findByNameContainingOrEmailContaining(
            String name,
            String email,
            Pageable pageable
    );
    // 상태만 검색
    Page<Customer> findByStatus(
            CustomerStatus status,
            Pageable pageable
    );

    // 이름 또는 이메일 검색 + 상태 필터
    Page<Customer> findByNameContainingAndStatusOrEmailContainingAndStatus(
            String name,
            CustomerStatus nameStatus,
            String email,
            CustomerStatus emailStatus,
            Pageable pageable
    );
    // 이메일 중복 검증
    boolean existsByEmailAndIdNot(String email, Long customerId);
}
