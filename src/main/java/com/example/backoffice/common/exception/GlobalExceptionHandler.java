package com.example.backoffice.common.exception;

import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.example.backoffice.common.dto.ApiResponseDto;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleBusinessException(BusinessException e) {
        return ApiResponseDto.error(e.getErrorCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleValidation(MethodArgumentNotValidException e) {
        String errors = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("\n"));

        if (errors.isEmpty()) {
            return ApiResponseDto.error(ErrorCode.INVALID_INPUT, "잘못된 요청입니다.");
        }

        return ApiResponseDto.error(ErrorCode.INVALID_INPUT, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleReadable(HttpMessageNotReadableException e) {
        return ApiResponseDto.error(ErrorCode.INVALID_INPUT, "요청 본문(JSON) 형식이 올바르지 않거나 타입이 맞지 않습니다.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ApiResponseDto.error(ErrorCode.INVALID_INPUT);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleConstraintViolation(ConstraintViolationException e) {
        return ApiResponseDto.error(ErrorCode.CONSTRAINT_VIOLATION);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<Void>> handleException(Exception e) {
        return ApiResponseDto.error(ErrorCode.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleNoResourceFound(NoResourceFoundException e) {
        return ApiResponseDto.error(HttpStatus.NOT_FOUND, "존재하지 않는 API 경로입니다.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return ApiResponseDto.error(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 HTTP Method입니다.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleAccessDenied(
            AccessDeniedException e,
            HttpServletRequest request
    ) {
        // 1. 이미 인증(로그인)이 된 상태인데 막혔다면 -> 권한 부족 (403)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return ApiResponseDto.error(ErrorCode.ADMIN_FORBIDDEN);
        }

        // 2. 인증(로그인)이 안 된 상태라면 -> 토큰 검증 예외 종류에 따라 401 응답 분기
        Exception jwtException = (Exception) request.getAttribute("exception");

        if (jwtException instanceof ExpiredJwtException) {
            return ApiResponseDto.error(ErrorCode.EXPIRED_TOKEN);
        } else if (jwtException instanceof SignatureException) {
            return ApiResponseDto.error(ErrorCode.INVALID_SIGNATURE_TOKEN);
        } else if (jwtException instanceof MalformedJwtException) {
            return ApiResponseDto.error(ErrorCode.MALFORMED_TOKEN);
        } else if (jwtException != null) {
            return ApiResponseDto.error(ErrorCode.INVALID_TOKEN);
        }

        // 3. 토큰을 아예 안 보낸 경우
        return ApiResponseDto.error(ErrorCode.ADMIN_UNAUTHORIZED);
    }
}