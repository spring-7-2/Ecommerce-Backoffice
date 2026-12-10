package com.example.backoffice.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.admin.dto.AdminListResponseDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminRoleUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminStatusUpdateRequestDto;
import com.example.backoffice.admin.entity.Admin;
import com.example.backoffice.admin.repository.AdminRepository;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AdminRepository adminRepository;

    @Transactional(readOnly = true)
    public Page<AdminListResponseDto> getAdmins(Pageable pageable) {
        return adminRepository.findAll(pageable)
                .map(AdminListResponseDto::from);
    }

    @Transactional
    public AdminResponseDto updateRole(Long loginAdminId, Long targetAdminId, AdminRoleUpdateRequestDto requestDto) {
        validateNotSelf(loginAdminId, targetAdminId);

        Admin admin = adminRepository.findById(targetAdminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        admin.changeRole(requestDto.role());
        return AdminResponseDto.from(admin);
    }

    @Transactional
    public AdminResponseDto updateStatus(Long loginAdminId, Long targetAdminId, AdminStatusUpdateRequestDto requestDto) {
        validateNotSelf(loginAdminId, targetAdminId);

        Admin admin = adminRepository.findById(targetAdminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        admin.changeStatus(requestDto.status());
        return AdminResponseDto.from(admin);
    }

    private void validateNotSelf(Long loginAdminId, Long targetAdminId) {
        if (loginAdminId.equals(targetAdminId)) {
            throw new BusinessException(ErrorCode.SELF_ADMIN_MODIFICATION_NOT_ALLOWED);
        }
    }
}
