package com.example.backoffice.admin.dto;

import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;

public record AdminSessionUserDto(
    Long adminId,
    String email,
    AdminRole role
) {
    public AdminSessionUserDto(Admin admin) {
        this(
             admin.getId(),
             admin.getEmail(),
             admin.getRole()   
        );
    }
}