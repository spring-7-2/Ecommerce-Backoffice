package com.example.backoffice.review.dto;

import java.util.List;
import java.util.Map;

public record ProductReviewSummaryDto(
        double averageRating,
        long totalCount,
        Map<Integer, Long> ratingCounts,
        List<RecentReviewDto> recentReviews
) {}