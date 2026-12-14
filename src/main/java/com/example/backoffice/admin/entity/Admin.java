package com.example.backoffice.admin.entity;

import java.time.LocalDateTime;

import com.example.backoffice.common.entity.BaseWithDeleteEntity;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "admins")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin extends BaseWithDeleteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String name;
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    @Column(nullable = false, length = 255)
    private String password;
    @Column(nullable = false, length = 20)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AdminRole role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AdminStatus status;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    @Column(length = 255)
    private String rejectReason;

    @Builder
    public Admin(String name, String email, String password, String phone, AdminRole role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
        this.status = AdminStatus.PENDING;
    }

    public void approve() {
        validatePending();
        this.status = AdminStatus.ACTIVE;
        this.approvedAt = LocalDateTime.now();
    }

    public void reject(String rejectReason) {
        validatePending();
        this.status = AdminStatus.REJECTED;
        this.rejectedAt = LocalDateTime.now();
        this.rejectReason = rejectReason.trim();
    }

    public void changeRole(AdminRole newRole) {
        validateApprovedAdmin();
        if(this.role == newRole) {
            throw new BusinessException(ErrorCode.INVALID_ADMIN_ROLE_CHANGE);
        }
        this.role = newRole;
    }

    public void changeStatus(AdminStatus newStatus) {        
        validateApprovedAdmin();
        if (newStatus == AdminStatus.PENDING || newStatus == AdminStatus.REJECTED) {
            throw new BusinessException(ErrorCode.INVALID_ADMIN_STATUS_TRANSITION);
        }
        if (this.status == newStatus) {
            throw new BusinessException(ErrorCode.INVALID_ADMIN_STATUS_TRANSITION);
        }
        this.status = newStatus;
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    public void updateInfo(String name, String email, String phone) {
        this.name = updateIfPresent(this.name, name);
        this.email = updateIfPresent(this.email, email);
        this.phone = updateIfPresent(this.phone, phone);
    }

    private void validatePending() {
        if (this.status != AdminStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_ADMIN_STATUS_TRANSITION);
        }
    }

    private void validateApprovedAdmin() {
        if (this.status == AdminStatus.PENDING || this.status == AdminStatus.REJECTED) {
            throw new BusinessException(ErrorCode.INVALID_ADMIN_STATUS_TRANSITION);
        }
    }

    private String updateIfPresent(String oldString, String newString) {
        return (newString != null && !newString.isBlank()) ? newString : oldString;
    }
}
