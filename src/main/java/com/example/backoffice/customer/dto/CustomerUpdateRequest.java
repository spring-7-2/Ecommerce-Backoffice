package com.example.backoffice.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class CustomerUpdateRequest {

    // @Pattern 은 null을 제외한 공백이나 빈 문자열 검증
    @Pattern(regexp = ".*\\S.*", message = "이름은 공백일 수 없습니다.")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "이메일은 공백일 수 없습니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    @Pattern(regexp = ".*\\S.*", message = "전화번호는 공백일 수 없습니다.")
    private String phoneNumber;

    public CustomerUpdateRequest(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}
