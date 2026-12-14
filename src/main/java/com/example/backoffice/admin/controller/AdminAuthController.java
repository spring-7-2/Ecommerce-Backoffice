package com.example.backoffice.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.dto.AdminLoginRequestDto;
import com.example.backoffice.admin.dto.AdminRejectRequestDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.dto.AdminSignupRequestDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.service.AdminAuthService;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.session.ActiveSessionStore;
import com.example.backoffice.common.session.SessionUtil;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admins")
public class AdminAuthController {
    private final AdminAuthService adminAuthService;
    private final ActiveSessionStore activeSessionStore;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> signup(
        @Valid @RequestBody AdminSignupRequestDto requestDto
    ) {
        AdminResponseDto responseDto = adminAuthService.signup(requestDto);
        return ApiResponseDto.created("관리자 계정 등록 신청이 완료되었습니다.", responseDto);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AdminSessionUserDto>> login(
        @Valid @RequestBody AdminLoginRequestDto requestDto,
        HttpSession session
    ) {
        AdminSessionUserDto responseDto = adminAuthService.login(requestDto);

        SessionUtil.setLoginAdmin(session, responseDto);
        activeSessionStore.register(responseDto.adminId(), session);

        return ApiResponseDto.ok("로그인되었습니다.", responseDto);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>> logout(HttpSession session) {
        Long adminId = null;
        if (session != null) {
            try {
                Object attr = session.getAttribute(SessionUtil.LOGIN_ADMIN);
                if (attr instanceof AdminSessionUserDto loginAdmin) {
                    adminId = loginAdmin.adminId();
                }
            } catch (IllegalStateException ignored) {
            }            
        }

        SessionUtil.invalidate(session);
        if (adminId != null) {
            activeSessionStore.remove(adminId, session);
        }
        return ApiResponseDto.ok("로그아웃되었습니다.");
    }

    @PatchMapping("/{adminId}/approve")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> approveAdmin(
        @PathVariable Long adminId,
        HttpSession session
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminAuthService.approveAdmin(adminId);
        return ApiResponseDto.ok("관리자 가입이 승인되었습니다.", responseDto);
    }


    @PatchMapping("/{adminId}/reject")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> rejectAdmin(
        @PathVariable Long adminId,
        @Valid @RequestBody AdminRejectRequestDto requestDto,
        HttpSession session
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminAuthService.rejectAdmin(adminId, requestDto);
        return ApiResponseDto.ok("관리자 가입이 거절되었습니다.", responseDto);
    }
}
