package com.example.backoffice.review.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backoffice.common.dto.ApiResponseDto;
import com.example.backoffice.common.security.AdminPrincipal;
import com.example.backoffice.review.dto.ReviewDetailResponseDto;
import com.example.backoffice.review.dto.ReviewListResponseDto;
import com.example.backoffice.review.service.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<ReviewListResponseDto>>> getReviews(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer rating,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
        @AuthenticationPrincipal AdminPrincipal principal
    ) {
        Page<ReviewListResponseDto> response = reviewService.getReviews(keyword, rating, pageable);
        return ApiResponseDto.ok("리뷰 목록을 조회했습니다.", response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{reviewId}")
    public ResponseEntity<ApiResponseDto<ReviewDetailResponseDto>> getReview(
            @PathVariable Long reviewId,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        ReviewDetailResponseDto responseDto = reviewService.getReview(reviewId);
        return ApiResponseDto.ok("리뷰 상세 정보를 조회했습니다.", responseDto);
    }

    @PreAuthorize("hasRole('OPERATION_ADMIN')")
    @PostMapping
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteReview(
            @PathVariable Long reviewId,
            @AuthenticationPrincipal AdminPrincipal principal
    ) {
        Long loginAdminId = principal.adminId();
        reviewService.deleteReview(loginAdminId, reviewId);
        return ApiResponseDto.ok("리뷰가 삭제되었습니다.", null);
    }
}
