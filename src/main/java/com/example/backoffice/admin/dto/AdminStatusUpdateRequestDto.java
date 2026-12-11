package com.example.backoffice.admin.dto;

import com.example.backoffice.admin.entity.AdminStatus;

import jakarta.validation.constraints.NotNull;

public record AdminStatusUpdateRequestDto(
        @NotNull(message = "변경할 상태는 필수입니다.")
        AdminStatus status
) {
}