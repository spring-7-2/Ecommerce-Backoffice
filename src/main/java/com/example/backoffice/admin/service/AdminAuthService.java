package com.example.backoffice.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.dto.AdminLoginRequestDto;
import com.example.backoffice.admin.dto.AdminRejectRequestDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminSignupRequestDto;
import com.example.backoffice.admin.dto.AdminTokenResponseDto;
import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.config.PasswordEncoder;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.common.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminAuthService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AdminResponseDto signup(AdminSignupRequestDto requestDto) {
        String normalizedEmail = requestDto.email().trim().toLowerCase();
        if (adminRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException(ErrorCode.DUPLICATE_ADMIN_EMAIL);
        }

        Admin admin = Admin.builder()
            .name(requestDto.name())
            .email(normalizedEmail)
            .password(passwordEncoder.encode(requestDto.password()))
            .phone(requestDto.phone())
            .role(requestDto.role())
            .build();
        
        Admin savedAdmin = adminRepository.save(admin);
        return AdminResponseDto.from(savedAdmin);
    }

    @Transactional(readOnly = true)
    public AdminTokenResponseDto login(AdminLoginRequestDto requestDto) {
        String normalizedEmail = requestDto.email().trim().toLowerCase();

        Admin admin = adminRepository.findByEmailAndIsDeletedFalse(normalizedEmail)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_LOGIN_INFO));

        if (!passwordEncoder.matches(requestDto.password(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_LOGIN_INFO);
        }

        validateAdminStatus(admin);

        String accessToken = jwtTokenProvider.createAccessToken(admin.getId(), admin.getEmail(), admin.getRole());

        return AdminTokenResponseDto.of(accessToken);
    }

    @Transactional
    public AdminResponseDto approveAdmin(Long adminId) {
        Admin admin = getValidAdminById(adminId);
        admin.approve();
        return AdminResponseDto.from(admin);
    }

    @Transactional
    public AdminResponseDto rejectAdmin(Long adminId, AdminRejectRequestDto requestDto) {
        Admin admin = getValidAdminById(adminId);
        admin.reject(requestDto.rejectReason());
        return AdminResponseDto.from(admin);
    }
	
    private Admin getAdminById(Long adminId) {
        Admin admin = adminRepository.findById(adminId)
            .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        return admin;
    }
    
    private Admin getValidAdminById(Long adminId) {
        Admin admin = getAdminById(adminId);
        if (admin.isDeleted()) {
            throw new BusinessException(ErrorCode.ADMIN_NOT_FOUND);
        }
        return admin;
    }

    private void validateAdminStatus(Admin admin) {
        switch (admin.getStatus()) {
            case ACTIVE -> {}
            case INACTIVE -> throw new BusinessException(ErrorCode.ADMIN_INACTIVE);
            case PENDING -> throw new BusinessException(ErrorCode.ADMIN_PENDING_APPROVAL);
            case REJECTED -> throw new BusinessException(ErrorCode.ADMIN_REJECTED);
            case SUSPENDED -> throw new BusinessException(ErrorCode.ADMIN_SUSPENDED);
        }
    }
}
