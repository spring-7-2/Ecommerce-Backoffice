package com.example.backoffice.customer.dto;

import com.example.backoffice.customer.entity.CustomerStatus;
import lombok.Getter;

@Getter
public class CustomerUpdateStatusRequest {
    private CustomerStatus status;
}
