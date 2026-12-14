package com.example.backoffice.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 주문 목록 및 페이징 정보를 반환하는 응답 DTO
 *
 * 조회된 주문 목록과 현재 페이지, 전체 주문 개수,
 * 전체 페이지 수 등의 정보를 함께 제공한다.
 */
@Getter
@AllArgsConstructor
public class OrderPageResponse {

    // 현재 페이지에 포함된 주문 목록
    private final List<OrderListResponse> content;

    // 현재 페이지 번호 (1부터 시작)
    private final Integer page;

    // 페이지당 조회 개수
    private final Integer size;

    // 검색 및 필터링 조건에 해당하는 전체 주문 개수
    private final Long totalElements;

    // 전체 페이지 수
    private final Integer totalPages;
}