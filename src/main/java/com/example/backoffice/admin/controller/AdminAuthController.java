package com.example.backoffice.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminSignupRequestDto;
import com.example.backoffice.admin.service.AdminAuthService;
import com.example.backoffice.common.dto.ApiResponseDto;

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
}
