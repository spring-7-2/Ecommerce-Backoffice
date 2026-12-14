package com.example.backoffice.admin.dto;

import java.time.LocalDateTime;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;

public record AdminDetailResponseDto(
    String email,
    String name,
    AdminRole role,
    AdminStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static AdminDetailResponseDto from(Admin admin) {
        return new AdminDetailResponseDto(
                admin.getEmail(),
                admin.getName(),
                admin.getRole(),
                admin.getStatus(),
                admin.getCreatedAt(),
                admin.getUpdatedAt()
        );
    }
}
