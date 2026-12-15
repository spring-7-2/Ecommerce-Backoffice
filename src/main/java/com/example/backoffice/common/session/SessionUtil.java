package com.example.backoffice.common.session;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.entity.AdminRole;
import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;

import jakarta.servlet.http.HttpSession;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SessionUtil {
    public static final String LOGIN_ADMIN = "LOGIN_ADMIN";
    public static final int SESSION_TIMEOUT_SECOND = 86400;    // 24시간

    public static void setLoginAdmin(HttpSession session, AdminSessionUserDto sessionUser) {
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECOND);
        session.setAttribute(LOGIN_ADMIN, sessionUser);
    }

    public static AdminSessionUserDto getLoginAdmin(HttpSession session) {
        if (session == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        AdminSessionUserDto admin = (AdminSessionUserDto) session.getAttribute(LOGIN_ADMIN);
        if (admin == null) {
            throw new BusinessException(ErrorCode.ADMIN_UNAUTHORIZED);
        }
        return admin;
    }

    public static void invalidate(HttpSession session) {
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignored) {                
            }
        }
    }

    public static AdminSessionUserDto requireRoles(HttpSession session, AdminRole... allowedRoles) {
        AdminSessionUserDto loginAdmin = getLoginAdmin(session);
        boolean permission = false;

        // SUPER_ADMIN 바이패스
        if (loginAdmin.role() == AdminRole.SUPER_ADMIN) {
            return loginAdmin;
        }

        for (AdminRole role : allowedRoles) {
            if (role == loginAdmin.role()) {
                permission = true;
                break;
            }
        }
        if(!permission) {
            throw new BusinessException(ErrorCode.ADMIN_FORBIDDEN);
        }
        return loginAdmin;
    }
}
