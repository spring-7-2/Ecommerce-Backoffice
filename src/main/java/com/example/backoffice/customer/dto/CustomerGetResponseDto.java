package com.example.backoffice.customer.dto;

import com.example.backoffice.customer.entity.CustomerStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter

public class CustomerGetResponseDto {

    private final Long id;

    private final String name;
    private final String email;
    private final String phoneNumber;

    private final CustomerStatus status;
    private final LocalDateTime createdAt;


    public CustomerGetResponseDto(Long id, String name, String email, String phoneNumber, CustomerStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.createdAt = createdAt;
    }
}
