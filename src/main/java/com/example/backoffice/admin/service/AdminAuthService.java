package com.example.backoffice.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminSignupRequestDto;
import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.config.PasswordEncoder;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminAuthService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminResponseDto signup(AdminSignupRequestDto requestDto) {
        if (adminRepository.existsByEmail(requestDto.email().trim().toLowerCase())) {
            throw new BusinessException(ErrorCode.DUPLICATE_ADMIN_EMAIL);
        }

        Admin admin = Admin.builder()
            .name(requestDto.name())
            .email(requestDto.email())
            .password(passwordEncoder.encode(requestDto.password()))
            .phone(requestDto.phone())
            .role(requestDto.role())
            .build();
        
        Admin savedAdmin = adminRepository.save(admin);
        return AdminResponseDto.from(savedAdmin);
    }
}
