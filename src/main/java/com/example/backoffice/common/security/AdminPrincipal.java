package com.example.backoffice.common.security;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.backoffice.admin.entity.AdminRole;

public record AdminPrincipal(
    Long adminId,
    String email,
    AdminRole role
) implements UserDetails {
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role == AdminRole.SUPER_ADMIN) {
            return Arrays.stream(AdminRole.values())
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                    .toList();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
