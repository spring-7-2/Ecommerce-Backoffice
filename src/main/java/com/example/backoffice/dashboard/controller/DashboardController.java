package com.example.backoffice.dashboard.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.jwt.JwtUtil;
import com.example.backoffice.dashboard.dto.DashboardResponseDto;
import com.example.backoffice.dashboard.service.DashboardService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<DashboardResponseDto>> getDashboard(
        HttpServletRequest httpRequest
    ) {
        JwtUtil.getLoginAdminId(httpRequest);
        DashboardResponseDto responseDto = dashboardService.getDashboard();
        return ApiResponseDto.ok("대시보드 데이터를 조회했습니다.", responseDto);
    }
}
