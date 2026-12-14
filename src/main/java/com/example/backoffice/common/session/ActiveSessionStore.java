package com.example.backoffice.common.session;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.example.backoffice.admin.dto.AdminSessionUserDto;
import com.example.backoffice.admin.entity.Admin;

import jakarta.servlet.http.HttpSession;

@Component
public class ActiveSessionStore {

    private final Map<Long, HttpSession> sessionsStorage = new ConcurrentHashMap<>();

    public void register(Long adminId, HttpSession session) {
        if (adminId == null || session == null) {
            return;
        }
        HttpSession oldSession = sessionsStorage.put(adminId, session);

        if (oldSession != null && oldSession != session) {
            try {
                if (!oldSession.getId().equals(session.getId())) {
                    oldSession.invalidate();
                }
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public void remove(Long adminId, HttpSession session) {
        if (session == null || adminId == null) {
            return;
        }
        sessionsStorage.remove(adminId, session);
    }

    public void updateAdmin(Long adminId, Admin updatedAdmin) {
        HttpSession session = sessionsStorage.get(adminId);
        if (session == null) {
            return;
        }

        AdminSessionUserDto updatedDto = new AdminSessionUserDto(updatedAdmin);
        try {
            session.setAttribute(SessionUtil.LOGIN_ADMIN, updatedDto);
        } catch (IllegalStateException e) {
            sessionsStorage.remove(adminId, session);
        }
    }

    public void invalidateAdmin(Long adminId) {
        HttpSession session = sessionsStorage.remove(adminId);
        if (session == null) {
            return;
        }

        try {
            session.invalidate();
        } catch (IllegalStateException ignored) {
        }
    }
}