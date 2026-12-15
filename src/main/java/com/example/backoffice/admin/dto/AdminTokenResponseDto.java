package com.example.backoffice.admin.dto;

public record AdminTokenResponseDto(
    String grantType,
    String accessToken
    //String refreshToken
) {
    public static AdminTokenResponseDto of(String accessToken/*, String refreshToken*/){
        return new AdminTokenResponseDto("Bearer", accessToken/*, refreshToken*/);
    }
}
