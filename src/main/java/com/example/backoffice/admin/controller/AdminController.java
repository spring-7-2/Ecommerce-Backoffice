package com.example.backoffice.admin.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.admin.dto.AdminDetailResponseDto;
import com.example.backoffice.admin.dto.AdminInfoUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminListResponseDto;
import com.example.backoffice.admin.dto.AdminPasswordUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminResponseDto;
import com.example.backoffice.admin.dto.AdminRoleUpdateRequestDto;
import com.example.backoffice.admin.dto.AdminStatusUpdateRequestDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;
import com.example.backoffice.admin.service.AdminService;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.jwt.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admins")
public class AdminController {
    private final AdminService adminService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<AdminListResponseDto>>> getAdmins(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AdminRole role,
            @RequestParam(required = false) AdminStatus status,
            HttpServletRequest httpRequest
    ) {
        JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        Page<AdminListResponseDto> responseDto = adminService.getAdmins(keyword, role, status, pageable);
        return ApiResponseDto.ok("관리자 목록을 조회했습니다.", responseDto);
    }

    @GetMapping("/{adminId}")
    public ResponseEntity<ApiResponseDto<AdminDetailResponseDto>> getAdmin(
            @PathVariable Long adminId,
            HttpServletRequest httpRequest
    ) {
        JwtUtil.getLoginAdminId(httpRequest);
        AdminDetailResponseDto responseDto = adminService.getAdmin(adminId);
        return ApiResponseDto.ok("관리자 상세 정보를 조회했습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/role")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateRole(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminRoleUpdateRequestDto requestDto,
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateRole(loginAdminId, adminId, requestDto);
        return ApiResponseDto.ok("관리자 역할이 변경되었습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/status")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateStatus(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminStatusUpdateRequestDto requestDto,
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateStatus(loginAdminId, adminId, requestDto);
        return ApiResponseDto.ok("관리자 상태가 변경되었습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/info")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateInfo(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminInfoUpdateRequestDto requestDto,
            HttpServletRequest httpRequest
    ) {
        JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateInfo(adminId, requestDto);
        return ApiResponseDto.ok("관리자 정보가 변경되었습니다.", responseDto);
    }

    @DeleteMapping("/{adminId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteAdmin(
            @PathVariable Long adminId,
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.requireRoles(httpRequest, AdminRole.SUPER_ADMIN);
        adminService.deleteAdmin(loginAdminId, adminId);
        return ApiResponseDto.ok("관리자가 삭제되었습니다.");
    }    

    @GetMapping("/me")
    public ResponseEntity<ApiResponseDto<AdminDetailResponseDto>> getMyAdmin(
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.getLoginAdminId(httpRequest);
        AdminDetailResponseDto responseDto = adminService.getAdmin(loginAdminId);
        return ApiResponseDto.ok("내 상세 정보를 조회했습니다.", responseDto);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponseDto<Void>> updateMyPassword(
            @Valid @RequestBody AdminPasswordUpdateRequestDto requestDto,
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.getLoginAdminId(httpRequest);
        adminService.updatePassword(loginAdminId, requestDto);
        return ApiResponseDto.ok("비밀번호가 변경되었습니다.", null);
    }

    @PatchMapping("/me/info")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateMyInfo(
            @Valid @RequestBody AdminInfoUpdateRequestDto requestDto,
            HttpServletRequest httpRequest
    ) {
        Long loginAdminId = JwtUtil.getLoginAdminId(httpRequest);
        AdminResponseDto responseDto = adminService.updateInfo(loginAdminId, requestDto);

        return ApiResponseDto.ok("정보가 변경되었습니다.", responseDto);
    }
}
