package com.example.backoffice.common.dto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.backoffice.common.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 공통 API 응답 래퍼 DTO
 * HTTP 상태 코드와 응답 본문 status를 함께 생성하여 일관성을 유지함
 * 성공시 code는 null이며, null필드는 json 직렬화 시 제외됨
 */


@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponseDto<T>(
        boolean success,
        int status,
        String code,
        String message,
        T data) {
    // 200 OK 응답 생성
    public static <T> ResponseEntity<ApiResponseDto<T>> ok(T data) {
        return of(HttpStatus.OK, true, null, "요청이 성공했습니다.", data);
    }
    
    public static <T> ResponseEntity<ApiResponseDto<T>> ok(String message, T data) {
        return of(HttpStatus.OK, true, null, message, data);
    }

    public static ResponseEntity<ApiResponseDto<Void>> ok(String message) {
        return of(HttpStatus.OK, true, null, message, null);
    }

    // 201 Created 응답 생성
    public static <T> ResponseEntity<ApiResponseDto<T>> created(String message, T data) {
        return of(HttpStatus.CREATED, true, null, message, data);
    }

    public static ResponseEntity<ApiResponseDto<Void>> created(String message) {
        return of(HttpStatus.CREATED, true, null, message, null);
    }

    // 지정한 HttpStatus로 성공 응답 생성(200,201 외 상태 코드용)
    public static <T> ResponseEntity<ApiResponseDto<T>> status(HttpStatus httpStatus, String message, T data) {
        return of(httpStatus, true, null, message, data);
    }

    public static ResponseEntity<ApiResponseDto<Void>> status(HttpStatus httpStatus, String message) {
        return of(httpStatus, true, null, message, null);
    }

    // ErrorCode 기반 실패 응답 생성
    public static <T> ResponseEntity<ApiResponseDto<T>> error(ErrorCode errorCode) {
        return of(
                errorCode.getHttpStatus(),
                false,
                errorCode.getCode(),
                errorCode.getMessage(),
                null);
    }

    public static <T> ResponseEntity<ApiResponseDto<T>> error(ErrorCode errorCode, String message) {
        return of(
                errorCode.getHttpStatus(),
                false,
                errorCode.getCode(),
                message,
                null);
    }

    public static <T> ResponseEntity<ApiResponseDto<T>> error(HttpStatus status, String message) {
        return of(
                status,
                false,
                String.valueOf(status.value()),
                message,
                null);
    }

    private static <T> ResponseEntity<ApiResponseDto<T>> of(HttpStatus httpStatus, boolean success, String code, String message, T data) {
        ApiResponseDto<T> body = new ApiResponseDto<T>(success, httpStatus.value(), code, message, data);
        return ResponseEntity.status(httpStatus).body(body);
    }
}