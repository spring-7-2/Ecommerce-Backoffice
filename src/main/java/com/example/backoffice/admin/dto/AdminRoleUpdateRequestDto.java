package com.example.backoffice.admin.dto;

import com.example.backoffice.admin.entity.AdminRole;

import jakarta.validation.constraints.NotNull;

public record AdminRoleUpdateRequestDto(
    @NotNull(message = "변경할 역할은 필수입니다.")
    AdminRole role
) {    
}
