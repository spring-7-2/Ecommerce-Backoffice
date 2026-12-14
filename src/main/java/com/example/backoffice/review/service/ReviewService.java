package com.example.backoffice.review.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.review.dto.ReviewDetailResponseDto;
import com.example.backoffice.review.dto.ReviewListResponseDto;
import com.example.backoffice.review.entity.Review;
import com.example.backoffice.review.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;

    @Transactional(readOnly = true)
    public Page<ReviewListResponseDto> getReviews(String keyword, Integer rating, Pageable pageable) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        String normalizedKeyword = (keyword != null) ? keyword.trim() : null;

        return reviewRepository.searchReviews(normalizedKeyword, rating, pageable)
                .map(ReviewListResponseDto::from);
    }

    @Transactional(readOnly = true)
    public ReviewDetailResponseDto getReview(Long reviewId) {
        Review review = getValidReviewById(reviewId);
        return ReviewDetailResponseDto.from(review);
    }

    @Transactional
    public void deleteReview(Long loginAdminId, Long reviewId) {
        Review review = getValidReviewById(reviewId);
        review.delete();
        review.markDeletedBy(loginAdminId);
    }

    private Review getValidReviewById(Long reviewId) {
        return reviewRepository.findByIdAndIsDeletedFalse(reviewId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
    }
}
