package com.example.backoffice.common.jwt;

import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JwtUtil {
    public static Long getLoginAdminId(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("adminId");
        if (adminId == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        return adminId;
    }

    public static Long requireRoles(HttpServletRequest request, AdminRole... allowedRoles) {
        Long adminId = getLoginAdminId(request);
        AdminRole role = (AdminRole) request.getAttribute("role");

        if (role == AdminRole.SUPER_ADMIN) {
            return adminId;
        }

        boolean permission = false;
        for (AdminRole r : allowedRoles) {
            if (r == role) {
                permission = true;
                break;
            }
        }
        if (!permission) {
            throw new BusinessException(ErrorCode.ADMIN_FORBIDDEN);
        }
        return adminId;
    }
}
