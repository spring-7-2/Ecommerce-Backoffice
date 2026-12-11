package com.example.backoffice.order.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 주문번호 생성 기능을 검증하는 테스트 클래스
 */
class OrderNumberGeneratorTest {

    // 주문번호가 올바른 형식으로 생성되는지 검증
    @Test
    void generateOrderNumber() {

        String orderNumber = OrderNumberGenerator.generate();

        System.out.println(orderNumber);

        assertNotNull(orderNumber);
        assertEquals(45, orderNumber.length());
        assertTrue(orderNumber.startsWith("ORD-"));
        assertTrue(orderNumber.matches(
                "ORD-[0-9]{8}-[0-9A-F]{32}"
        ));
    }

    // 각각 생성한 주문번호가 서로 다른지 검증
    @Test
    void generateDifferentOrderNumbers() {

        String first = OrderNumberGenerator.generate();
        String second = OrderNumberGenerator.generate();

        assertNotEquals(first, second);
    }
}