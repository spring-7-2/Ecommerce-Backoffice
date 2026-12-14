package com.example.backoffice.admin.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminInfoUpdateRequestDto(
    @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
    @Pattern(regexp = "^(?!\\s*$).+", message = "이름은 공백만 입력할 수 없습니다.")
    String name,
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    @Pattern(regexp = "^(?!\\s*$).+", message = "이메일은 공백만 입력할 수 없습니다.")
    String email,
    @Pattern(regexp = "^010-\\d{4}-\\d{4}$", message = "전화번호는 010-XXXX-XXXX 형식이어야 합니다.")
    String phone
) {
    @AssertTrue(message = "이름, 이메일, 전화번호 중 하나는 입력해야 합니다.")
    public boolean isNameOrEmailOrPhoneProvided() {
        return hasText(name) || hasText(email) || hasText(phone);
    }

    private boolean hasText(String string) {
        return string != null && !string.isBlank();
    }
}
