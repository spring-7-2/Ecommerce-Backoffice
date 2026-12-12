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
import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.dto.AdminStatusUpdateRequestDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.admin.entity.AdminStatus;
import com.example.backoffice.admin.service.AdminService;
import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.session.SessionUtil;

import jakarta.servlet.http.HttpSession;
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
            HttpSession session
    ) {
        SessionUtil.getLoginAdmin(session);
        Page<AdminListResponseDto> responseDto = adminService.getAdmins(keyword, role, status, pageable);
        return ApiResponseDto.ok("관리자 목록을 조회했습니다.", responseDto);
    }

    @GetMapping("/{adminId}")
    public ResponseEntity<ApiResponseDto<AdminDetailResponseDto>> getAdmin(
            @PathVariable Long adminId,
            HttpSession session
    ) {
        SessionUtil.getLoginAdmin(session);
        AdminDetailResponseDto responseDto = adminService.getAdmin(adminId);
        return ApiResponseDto.ok("관리자 상세 정보를 조회했습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/role")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateRole(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminRoleUpdateRequestDto requestDto,
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateRole(loginAdmin.adminId(), adminId, requestDto);
        return ApiResponseDto.ok("관리자 역할이 변경되었습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/status")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateStatus(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminStatusUpdateRequestDto requestDto,
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateStatus(loginAdmin.adminId(), adminId, requestDto);
        return ApiResponseDto.ok("관리자 상태가 변경되었습니다.", responseDto);
    }

    @PatchMapping("/{adminId}/info")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateInfo(
            @PathVariable Long adminId,
            @Valid @RequestBody AdminInfoUpdateRequestDto requestDto,
            HttpSession session
    ) {
        SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        AdminResponseDto responseDto = adminService.updateInfo(adminId, requestDto);
        return ApiResponseDto.ok("관리자 정보가 변경되었습니다.", responseDto);
    }

    @DeleteMapping("/{adminId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteAdmin(
            @PathVariable Long adminId,
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.requireRoles(session, AdminRole.SUPER_ADMIN);
        adminService.deleteAdmin(loginAdmin.adminId(), adminId);
        return ApiResponseDto.ok("관리자가 삭제되었습니다.");
    }    

    @GetMapping("/me")
    public ResponseEntity<ApiResponseDto<AdminDetailResponseDto>> getMyAdmin(
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.getLoginAdmin(session);
        AdminDetailResponseDto responseDto = adminService.getAdmin(loginAdmin.adminId());
        return ApiResponseDto.ok("내 상세 정보를 조회했습니다.", responseDto);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponseDto<Void>> updateMyPassword(
            @Valid @RequestBody AdminPasswordUpdateRequestDto requestDto,
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.getLoginAdmin(session);
        adminService.updatePassword(loginAdmin.adminId(), requestDto);
        return ApiResponseDto.ok("비밀번호가 변경되었습니다.", null);
    }

    @PatchMapping("/me/info")
    public ResponseEntity<ApiResponseDto<AdminResponseDto>> updateMyInfo(
            @Valid @RequestBody AdminInfoUpdateRequestDto requestDto,
            HttpSession session
    ) {
        AdminSessionUserDto loginAdmin = SessionUtil.getLoginAdmin(session);
        AdminResponseDto responseDto = adminService.updateInfo(loginAdmin.adminId(), requestDto);

        AdminSessionUserDto updatedSessionAdmin = new AdminSessionUserDto(loginAdmin.adminId(), responseDto.email(), loginAdmin.role());
        SessionUtil.setLoginAdmin(session, updatedSessionAdmin);

        return ApiResponseDto.ok("정보가 변경되었습니다.", responseDto);
    }
}
