package com.synkup.campus.service;

import com.synkup.campus.model.Review;
import com.synkup.campus.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Transactional
    public Review createReview(String campusId, String userId, String title, String content, Integer rating) {
        Review review = Review.builder()
                .campusId(campusId)
                .userId(userId)
                .userName(userId) // User name will be fetched from auth service if needed
                .title(title)
                .content(content)
                .rating(rating)
                .isApproved(false)
                .build();

        return reviewRepository.save(review);
    }

    public Page<Review> getApprovedReviewsByCampus(String campusId, Pageable pageable) {
        return reviewRepository.findByCampusIdAndIsApprovedTrueOrderByCreatedAtDesc(campusId, pageable);
    }

    public List<Review> getLatestReviews(int limit) {
        return reviewRepository.findAll().stream()
                .filter(Review::isApproved)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(limit)
                .toList();
    }

    @Transactional
    public Review approveReview(String reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));
        review.setApproved(true);
        return reviewRepository.save(review);
    }
}

