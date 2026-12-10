package com.example.backoffice.customer.dto;

import lombok.Getter;

@Getter
public class CustomerUpdateRequest {

    private final String name;
    private final String email;
    private final String phoneNumber;

    public CustomerUpdateRequest(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}
