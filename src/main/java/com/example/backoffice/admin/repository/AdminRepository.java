package com.example.backoffice.admin.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    boolean existsByEmail(String email);
    Optional<Admin> findByEmailAndIsDeletedFalse(String email);
    @Query("""
        select o from Admin o
        where o.isDeleted = false
          and (:role is null or o.role = :role)
          and (:status is null or o.status = :status)
          and (:keyword is null or :keyword = ''
               or lower(o.name) like lower(concat('%', :keyword, '%'))
               or lower(o.email) like lower(concat('%', :keyword, '%')))
        """)
    Page<Admin> searchAdmins(
            @Param("keyword") String keyword,
            @Param("role") AdminRole role,
            @Param("status") AdminStatus status,
            Pageable pageable
    );
    Optional<Admin> findByEmail(String email);
    long countByIsDeletedFalse();
    long countByIsDeletedFalseAndStatus(AdminStatus status);
    Page<Admin> findAllByIsDeletedFalse(Pageable pageable);
    Page<Admin> findAllByRoleAndIsDeletedFalse(AdminRole role, Pageable pageable);
    Page<Admin> findAllByStatusAndIsDeletedFalse(AdminStatus status, Pageable pageable);
    Page<Admin> findAllByRoleAndStatusAndIsDeletedFalse(AdminRole role, AdminStatus status, Pageable pageable);
}