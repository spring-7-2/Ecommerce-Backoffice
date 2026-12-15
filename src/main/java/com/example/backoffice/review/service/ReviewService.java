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
        Map<Integer, Long> ratingCounts = new LinkedHashMap<>();
        for (int score = 1; score <= 5; score++) {
            ratingCounts.put(score, 0L);
        }

        List<Object[]> results = reviewRepository.countGroupByRatingByProductId(productId);

        long totalCount = 0;
        long totalScore = 0;

        for (Object[] row : results) {
            int rating = ((Number) row[0]).intValue(); // 별점 (1~5)
            long count = ((Number) row[1]).longValue(); // 해당 별점 개수

            ratingCounts.put(rating, count); // 전체 별점별 개수 반영
            totalCount += count;
            totalScore += (rating * count);
        }

        double averageRating = (totalCount == 0) ? 0.0 : (double) totalScore / totalCount;

        List<RecentReviewDto> recentReviews = reviewRepository
                .findTop3ByOrderProductIdAndIsDeletedFalseOrderByCreatedAtDescIdDesc(productId)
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
