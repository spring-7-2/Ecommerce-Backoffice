package com.example.backoffice.common.exception;

import com.example.backoffice.common.dto.ApiResponseDto;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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
}