package com.example.backoffice.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.dto.AdminLoginRequestDto;
import com.example.backoffice.admin.dto.AdminRejectRequestDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminSignupRequestDto;
import com.example.backoffice.admin.dto.AdminTokenResponseDto;
import com.example.backoffice.admin.service.AdminAuthService;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.security.AdminPrincipal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admins")
public class AdminAuthController {
    private final AdminAuthService adminAuthService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> signup(
        @Valid @RequestBody AdminSignupRequestDto requestDto
    ) {
        AdminResponseDto responseDto = adminAuthService.signup(requestDto);
        return ApiResponseDto.created("관리자 계정 등록 신청이 완료되었습니다.", responseDto);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AdminTokenResponseDto>> login(
        @Valid @RequestBody AdminLoginRequestDto requestDto
    ) {
        AdminTokenResponseDto responseDto = adminAuthService.login(requestDto);

        return ApiResponseDto.ok("로그인되었습니다.", responseDto);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>> logout(HttpServletRequest httpRequest) {
        return ApiResponseDto.ok("로그아웃되었습니다.");
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{adminId}/approve")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> approveAdmin(
        @PathVariable Long adminId,
        HttpServletRequest httpRequest
    ) {
        AdminResponseDto responseDto = adminAuthService.approveAdmin(adminId);
        return ApiResponseDto.ok("관리자 가입이 승인되었습니다.", responseDto);
    }


    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{adminId}/reject")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> rejectAdmin(
        @PathVariable Long adminId,
        @Valid @RequestBody AdminRejectRequestDto requestDto,
        @AuthenticationPrincipal AdminPrincipal principal
    ) {
        AdminResponseDto responseDto = adminAuthService.rejectAdmin(adminId, requestDto);
        return ApiResponseDto.ok("관리자 가입이 거절되었습니다.", responseDto);
    }
}
