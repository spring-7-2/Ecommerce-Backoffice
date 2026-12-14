package com.example.backoffice.admin.dto;

import java.time.LocalDateTime;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;

public record AdminListResponseDto(
    Long id,
    String name,
    String email,
    String phone,
    AdminRole role,
    AdminStatus status,
    LocalDateTime createdAt,
    LocalDateTime approvedAt
) {
    public static AdminListResponseDto from(Admin admin) {
        return new AdminListResponseDto(
                admin.getId(),
                admin.getName(),
                admin.getEmail(),
                admin.getPhone(),
                admin.getRole(),
                admin.getStatus(),
                admin.getCreatedAt(),
                admin.getApprovedAt()
        );
    }    
}
