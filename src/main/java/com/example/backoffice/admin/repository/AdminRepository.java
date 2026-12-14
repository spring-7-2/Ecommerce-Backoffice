package com.example.backoffice.admin.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    boolean existsByEmail(String email);
    Optional<Admin> findByEmail(String email);
    long countByIsDeletedFalse();
    long countByIsDeletedFalseAndStatus(AdminStatus status);
    Page<Admin> findAllByIsDeletedFalse(Pageable pageable);
    Page<Admin> findAllByRoleAndIsDeletedFalse(AdminRole role, Pageable pageable);
    Page<Admin> findAllByStatusAndIsDeletedFalse(AdminStatus status, Pageable pageable);
    Page<Admin> findAllByRoleAndStatusAndIsDeletedFalse(AdminRole role, AdminStatus status, Pageable pageable);
}