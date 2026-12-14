package com.example.backoffice.review.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backoffice.common.exception.BusinessException;
import com.example.backoffice.common.exception.ErrorCode;
import com.example.backoffice.review.dto.ProductReviewSummaryDto;
import com.example.backoffice.review.dto.RecentReviewDto;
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

    @Transactional(readOnly = true)
    public ProductReviewSummaryDto getProductReviewSummary(Long productId) {
        List<Review> allReviews = reviewRepository.findAllByProductIdAndIsDeletedFalseOrderByCreatedAtDescIdDesc(productId);

        long totalCount = allReviews.size();

        double averageRating = totalCount == 0
                ? 0.0
                : allReviews.stream()
                        .mapToInt(Review::getRating)
                        .average()
                        .orElse(0.0) * 10.0;
        averageRating /= 10;

        Map<Integer, Long> ratingCounts = new LinkedHashMap<>();
        for (int score = 1; score <= 5; score++) {
            ratingCounts.put(score, 0L);
        }
        for (Review review : allReviews) {
            ratingCounts.computeIfPresent(review.getRating(), (k, v) -> v + 1L);
        }

        List<RecentReviewDto> recentReviews = reviewRepository
                .findTop3ByProductIdAndIsDeletedFalseOrderByCreatedAtDescIdDesc(productId)
                .stream()
                .map(RecentReviewDto::from)
                .toList();

        return new ProductReviewSummaryDto(averageRating, totalCount, ratingCounts, recentReviews);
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
