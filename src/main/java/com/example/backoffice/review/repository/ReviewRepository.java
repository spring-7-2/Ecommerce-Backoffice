package com.example.backoffice.review.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backoffice.review.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByIdAndIsDeletedFalse(Long id);

    @Query(
        value = """
            SELECT r
            FROM Review r
            JOIN FETCH r.order o
            JOIN FETCH o.customer c
            JOIN FETCH r.product p
            WHERE r.isDeleted = false
              AND (:rating IS NULL OR r.rating = :rating)
              AND (
                    :keyword IS NULL OR :keyword = ''
                    OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """,
        countQuery = """
            SELECT COUNT(r)
            FROM Review r
            JOIN r.order o
            JOIN o.customer c
            JOIN r.product p
            WHERE r.isDeleted = false
              AND (:rating IS NULL OR r.rating = :rating)
              AND (
                    :keyword IS NULL OR :keyword = ''
                    OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """
    )
    Page<Review> searchReviews(
            @Param("keyword") String keyword,
            @Param("rating") Integer rating,
            Pageable pageable
    );
}
