package com.example.backoffice.customer.dto;

import com.example.backoffice.customer.entity.CustomerStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CustomerUpdateStatusRequest {
    // 상태는 객체이므로 NotNull을 사용해  null 여부 확인
    @NotNull(message = "고객 상태는 필수 입력값입니다.")
    private CustomerStatus status;
}
