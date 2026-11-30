package com.springProject.tarot.service;

import com.springProject.tarot.common.CustomException;
import com.springProject.tarot.dto.review.ReviewRequest;
import com.springProject.tarot.dto.review.ReviewResponse;
import com.springProject.tarot.entity.Review;
import com.springProject.tarot.entity.ReviewLike;
import com.springProject.tarot.entity.User;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.repository.ReviewLikeRepository;
import com.springProject.tarot.repository.ReviewRepository;
import com.springProject.tarot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository reviewLikeRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(Long userId) {
        List<Review> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return reviews.stream()
                .map(r -> new ReviewResponse(r, true))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviews(Long userId) {
        List<Review> reviews = reviewRepository.findAllByOrderByCreatedAtDesc();
        Set<Long> likedIds = reviewLikeRepository.findLikedReviewIdsByUserId(userId);
        return reviews.stream()
                .map(r -> new ReviewResponse(r, likedIds.contains(r.getId())))
                .collect(Collectors.toList());
    }

    @Transactional
    public Long createReview(Long userId, ReviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));

        Review review = Review.builder()
                .user(user)
                .fortuneName(request.getFortuneName())
                .rating(request.getRating())
                .text(request.getText())
                .build();

        return reviewRepository.save(review).getId();
    }

    @Transactional
    public void toggleLike(Long userId, Long reviewId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));

        Review review = reviewRepository. findById(reviewId)
                .orElseThrow(() -> new CustomException(ResultCode.REVIEW_NOT_FOUND));

        Optional<ReviewLike> existingLike = reviewLikeRepository.findByReviewIdAndUserId(reviewId, userId);

        if (existingLike.isPresent()) {
            reviewLikeRepository.delete(existingLike.get());
            review.decreaseLikesCount();
        } else {
            ReviewLike newLike = ReviewLike.builder()
                    .review(review)
                    .user(user)
                    .build();
            reviewLikeRepository.save(newLike);
            review.increaseLikesCount();
        }
    }
}
