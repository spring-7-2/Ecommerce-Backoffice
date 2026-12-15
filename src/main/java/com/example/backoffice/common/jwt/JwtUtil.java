package com.example.backoffice.common.jwt;

import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JwtUtil {
    public static Long getLoginAdminId(HttpServletRequest request) {
        Exception exception = (Exception) request.getAttribute("exception");
        if (exception != null) {
            if (exception instanceof ExpiredJwtException) {
                throw new BusinessException(ErrorCode.EXPIRED_TOKEN);
            } else if (exception instanceof SignatureException) {
                throw new BusinessException(ErrorCode.INVALID_SIGNATURE_TOKEN);
            } else if (exception instanceof MalformedJwtException) {
                throw new BusinessException(ErrorCode.MALFORMED_TOKEN);
            } else {
                throw new BusinessException(ErrorCode.INVALID_TOKEN);
            }
        }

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

    public static void setAuth(HttpServletRequest request, Long adminId, AdminRole role) {
        request.setAttribute("adminId", adminId);
        request.setAttribute("role", role);
    }

    public static void setException(HttpServletRequest request, Exception e) {
        request.setAttribute("exception", e);
    }
}
