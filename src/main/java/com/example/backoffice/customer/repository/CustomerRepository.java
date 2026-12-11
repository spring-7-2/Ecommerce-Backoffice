package com.example.backoffice.customer.repository;

import com.example.backoffice.customer.entity.Customer;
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
}
