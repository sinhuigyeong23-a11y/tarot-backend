package com.springProject.tarot.dto.review;

import com.springProject.tarot.entity.Review;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewResponse {
    private final Long id;
    private final String userName;
    private final String fortuneName;
    private final int rating;
    private final String text;
    private final int likesCount;
    private final boolean liked;
    private final LocalDateTime createdAt;

    public ReviewResponse(Review review, boolean liked) {
        this.id = review.getId();
        this.userName = review.getUser().getUserName();
        this.fortuneName = review.getFortuneName();
        this.rating = review.getRating();
        this.text = review.getText();
        this.likesCount = review.getLikesCount();
        this.liked = liked;
        this.createdAt = review.getCreatedAt();
    }
}
