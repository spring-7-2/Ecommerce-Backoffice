package com.example.backoffice.dashboard.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.security.AdminPrincipal;
import com.example.backoffice.dashboard.dto.DashboardResponseDto;
import com.example.backoffice.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponseDto<DashboardResponseDto>> getDashboard(
        @AuthenticationPrincipal AdminPrincipal principal
    ) {
        DashboardResponseDto responseDto = dashboardService.getDashboard();
        return ApiResponseDto.ok("대시보드 데이터를 조회했습니다.", responseDto);
    }
}
