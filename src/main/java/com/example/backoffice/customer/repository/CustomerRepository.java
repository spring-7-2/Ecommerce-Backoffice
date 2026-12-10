package com.example.backoffice.customer.repository;

import com.example.backoffice.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    // 이름 또는 이메일 검색
    List<Customer> findByNameContainingOrEmailContaining(
            String keyword1,
            String keyword2
    );
}
