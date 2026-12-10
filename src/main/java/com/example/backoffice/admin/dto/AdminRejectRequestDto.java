package com.example.backoffice.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminRejectRequestDto (
    @NotBlank(message = "거절 사유는 반드시 입력해야합니다.")
    @Size(max = 255, message = "거절 사유는 255자 이하여야 합니다.")
    String rejectReason
) {    
}
