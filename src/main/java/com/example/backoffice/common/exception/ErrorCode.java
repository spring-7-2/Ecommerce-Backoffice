package com.example.backoffice.common.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 공통 및 도메인별 예외 응답을 정의하는 에러코드 enum
 * 도메인 개발 시 필요한 에러 상수를 추가해 사용함
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // 공통
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "E001", "입력값이 올바르지 않습니다."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "E002", "대상을 찾을 수 없습니다."),
    CONFLICT(HttpStatus.CONFLICT, "E003", "요청이 현재 상태와 충돌합니다."),
    CONSTRAINT_VIOLATION(HttpStatus.BAD_REQUEST, "E004", "입력값 검증 조건을 만족하지 않습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "E999", "서버 내부 오류가 발생했습니다."),
    
    // 관리자 / 인증
    DUPLICATE_ADMIN_EMAIL(HttpStatus.CONFLICT, "A001", "이미 등록된 이메일입니다."),
    INVALID_LOGIN_INFO(HttpStatus.UNAUTHORIZED, "A002", "이메일 또는 비밀번호가 일치하지 않습니다."),
    ADMIN_PENDING_APPROVAL(HttpStatus.FORBIDDEN, "A003", "계정 승인대기 중입니다."),
    ADMIN_REJECTED(HttpStatus.FORBIDDEN, "A004", "계정 신청이 거부되었습니다."),
    ADMIN_SUSPENDED(HttpStatus.FORBIDDEN, "A005", "계정이 정지되었습니다."),
    ADMIN_INACTIVE(HttpStatus.FORBIDDEN, "A006", "계정이 비활성화되었습니다."),
    ADMIN_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "A007", "로그인이 필요합니다."),
    ADMIN_FORBIDDEN(HttpStatus.FORBIDDEN, "A008", "해당 작업에 대한 권한이 없습니다."),    
    INVALID_ADMIN_STATUS_TRANSITION(HttpStatus.CONFLICT, "A009", "현재 상태에서는 해당 상태로 변경할 수 없습니다."),
    ADMIN_NOT_FOUND(HttpStatus.NOT_FOUND, "A010", "해당 관리자 계정이 존재하지 않습니다."),
    INVALID_ADMIN_ROLE_CHANGE(HttpStatus.CONFLICT, "A011", "이미 해당 역할입니다."),
    SELF_ADMIN_MODIFICATION_NOT_ALLOWED(HttpStatus.FORBIDDEN, "A012", "자기 자신의 역할, 상태 변경이나 삭제는 할 수 없습니다."),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "A013", "비밀번호가 일치하지 않습니다."),
    SAME_PASSWORD_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "A014", "현재 비밀번호와 동일한 비밀번호로 변경할 수 없습니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "A015", "만료된 토큰입니다."),
    INVALID_SIGNATURE_TOKEN(HttpStatus.UNAUTHORIZED, "A016", "유효하지 않은 토큰 서명입니다."),
    MALFORMED_TOKEN(HttpStatus.UNAUTHORIZED, "A017", "올바르지 않은 토큰 형식입니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "A018", "유효하지 않은 토큰입니다."),
    
    // 고객
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "C001", "존재하지 않는 고객입니다."),
    DUPLICATE_CUSTOMER_EMAIL(HttpStatus.CONFLICT, "C002", "이미 등록된 고객 이메일입니다."),

    // 주문
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "O001", "존재하지 않는 주문입니다."),
    INVALID_ORDER_STATUS_TRANSITION(HttpStatus.CONFLICT, "O002", "변경할 수 없는 주문 상태입니다."),
    ORDER_CANCEL_NOT_ALLOWED(HttpStatus.CONFLICT, "O003", "준비중인 주문만 취소할 수 있습니다."),

    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "R001", "해당 리뷰가 존재하지 않습니다.");
    
    private final HttpStatus httpStatus;    // HTTP 응답 상태 코드
    private final String code;              // 식별용 에러 코드
    private final String message;           // 기본 클라이언트 안내 메시지
}