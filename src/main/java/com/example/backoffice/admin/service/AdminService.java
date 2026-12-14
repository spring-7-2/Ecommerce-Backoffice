package com.example.backoffice.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.dto.AdminDetailResponseDto;
import com.example.backoffice.admin.dto.AdminInfoUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminListResponseDto;
import com.example.backoffice.admin.dto.AdminPasswordUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminRoleUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminStatusUpdateRequestDto;
import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.config.PasswordEncoder;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.common.session.ActiveSessionStore;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final PasswordEncoder passwordEncoder;
    private final AdminRepository adminRepository;
    private final ActiveSessionStore activeSessionStore;

    @Transactional(readOnly = true)
    public Page<AdminListResponseDto> getAdmins(String keyword, AdminRole role, AdminStatus status, Pageable pageable) {
        String normalizedKeyword = (keyword != null) ? keyword.trim() : null;
        return adminRepository.searchAdmins(normalizedKeyword, role, status, pageable)
            .map(AdminListResponseDto::from);
    }

    @Transactional(readOnly = true)
    public AdminDetailResponseDto getAdmin(Long adminId) {
        Admin admin = getValidAdminById(adminId);
        return AdminDetailResponseDto.from(admin);
    }

    @Transactional
    public AdminResponseDto updateRole(Long loginAdminId, Long targetAdminId, AdminRoleUpdateRequestDto requestDto) {
        validateNotSelf(loginAdminId, targetAdminId);

        Admin admin = getValidAdminById(targetAdminId);

        admin.changeRole(requestDto.role());
        activeSessionStore.updateAdmin(targetAdminId, admin);
        return AdminResponseDto.from(admin);
    }

    @Transactional
    public AdminResponseDto updateStatus(Long loginAdminId, Long targetAdminId, AdminStatusUpdateRequestDto requestDto) {
        validateNotSelf(loginAdminId, targetAdminId);

        Admin admin = getValidAdminById(targetAdminId);

        admin.changeStatus(requestDto.status());
        if (requestDto.status() == AdminStatus.ACTIVE) {
            activeSessionStore.updateAdmin(targetAdminId, admin);
        } else {
            activeSessionStore.invalidateAdmin(targetAdminId);
        }

        return AdminResponseDto.from(admin);
    }

    @Transactional
    public void updatePassword(Long adminId, AdminPasswordUpdateRequestDto requestDto) {
        Admin admin = getValidAdminById(adminId);

        if(!passwordEncoder.matches(requestDto.currentPassword(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }
        if (passwordEncoder.matches(requestDto.newPassword(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.SAME_PASSWORD_NOT_ALLOWED);
        }

        admin.changePassword(passwordEncoder.encode(requestDto.newPassword()));
    }

    @Transactional
    public AdminResponseDto updateInfo(Long adminId, AdminInfoUpdateRequestDto requestDto) {
        Admin admin = getValidAdminById(adminId);

        String normalizedEmail = null;
        if (requestDto.email() != null) {
            normalizedEmail = requestDto.email().trim().toLowerCase();
            if (!normalizedEmail.isBlank() && !admin.getEmail().equals(normalizedEmail) && adminRepository.existsByEmail(normalizedEmail)) {
                throw new BusinessException(ErrorCode.DUPLICATE_ADMIN_EMAIL);
            }
        }

        admin.updateInfo(requestDto.name(), normalizedEmail, requestDto.phone());
        return AdminResponseDto.from(admin);
    }

    @Transactional
    public void deleteAdmin(Long loginAdminId, Long targetAdminId) {
        validateNotSelf(loginAdminId, targetAdminId);
        Admin admin = getValidAdminById(targetAdminId);
        admin.delete();
        activeSessionStore.invalidateAdmin(targetAdminId);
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

    private void validateNotSelf(Long loginAdminId, Long targetAdminId) {
        if (loginAdminId.equals(targetAdminId)) {
            throw new BusinessException(ErrorCode.SELF_ADMIN_MODIFICATION_NOT_ALLOWED);
        }
    }
}
