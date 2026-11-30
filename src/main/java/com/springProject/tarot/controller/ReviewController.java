package com.springProject.tarot.controller;


import com.springProject.tarot.common.ApiResponse;
import com.springProject.tarot.config.UserPrincipal;
import com.springProject.tarot.dto.review.ReviewRequest;
import com.springProject.tarot.dto.review.ReviewResponse;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class

ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ApiResponse<List<ReviewResponse>> getReviews(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return ApiResponse.success(ResultCode.SUCCESS, reviewService.getReviews(userPrincipal.getId()));
    }

    @GetMapping("/my")
    public ApiResponse<List<ReviewResponse>> getMyReviews(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return ApiResponse.success(ResultCode.SUCCESS, reviewService.getMyReviews(userPrincipal.getId()));
    }

    @PostMapping
    public ApiResponse<Long> createReview(
            Authentication authentication,
            @RequestBody ReviewRequest request) {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long reviewId = reviewService.createReview(userPrincipal.getId(), request);
        return ApiResponse.success(ResultCode.CREATED, reviewId);
    }

    @PostMapping("/{reviewId}/likes")
    public ApiResponse<Void> toggleLike(
            Authentication authentication,
            @PathVariable Long reviewId) {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        reviewService.toggleLike(userPrincipal.getId(), reviewId);
        return ApiResponse.success(null);
    }


}
