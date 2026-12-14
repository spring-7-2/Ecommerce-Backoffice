package com.example.backoffice.customer.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.backoffice.customer.entity.Customer;
import com.example.backoffice.customer.entity.CustomerStatus;

import java.util.Optional;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {


    Optional<Customer> findByIdAndIsDeletedFalse(Long customerId);


    // 이름,이메일 검색 x + 상태 필터 x
    Page<Customer> findByIsDeletedFalse(Pageable pageable);

    // 이름,이메일 검색 x + 상태 필터 o
    Page<Customer> findByStatusAndIsDeletedFalse(
            CustomerStatus status,
            Pageable pageable
    );

    // 이름 또는 이메일 검색 o + 상태 필터 x
    Page<Customer> findByNameContainingAndIsDeletedFalseOrEmailContainingAndIsDeletedFalse(
            String name,
            String email,
            Pageable pageable
    );

    // 이름 또는 이메일 검색 o + 상태 필터 o
    Page<Customer> findByNameContainingAndStatusAndIsDeletedFalseOrEmailContainingAndStatusAndIsDeletedFalse(
            String name,
            CustomerStatus nameStatus,
            String email,
            CustomerStatus emailStatus,
            Pageable pageable
    );
    // 이메일 중복 검증
    boolean existsByEmailAndIdNot(String email, Long customerId);

    long countByIsDeletedFalse();
    long countByIsDeletedFalseAndStatus(CustomerStatus status);
}
