package com.example.backoffice.admin.dto;

import java.time.LocalDateTime;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;

public record AdminListResponseDto(
    Long id,
    String email,
    String name,
    AdminRole role,
    AdminStatus status,
    LocalDateTime createdAt
) {
    public static AdminListResponseDto from(Admin admin) {
        return new AdminListResponseDto(
                admin.getId(),
                admin.getEmail(),
                admin.getName(),
                admin.getRole(),
                admin.getStatus(),
                admin.getCreatedAt()
        );
    }    
}
