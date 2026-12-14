package com.example.backoffice.order.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.Locale;

/**
 * 주문번호 자동 생성을 담당하는 유틸리티 클래스
 *
 * 주문 생성 날짜와 UUID를 조합하여
 * 주문번호의 중복 가능성을 최소화한다.
 */
public final class OrderNumberGenerator {

    // 주문번호에 사용할 날짜 형식
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    // 유틸리티 클래스의 외부 객체 생성 방지
    private OrderNumberGenerator() {
    }

    /**
     * 새로운 주문번호를 생성한다.
     */
    public static String generate() {

        // 현재 날짜를 yyyyMMdd 형식으로 변환
        String date = LocalDate.now().format(DATE_FORMATTER);

        // UUID 생성 후 하이픈 제거 및 대문자 변환
        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        // 주문번호 반환
        return "ORD-" + date + "-" + uuid;
    }
}