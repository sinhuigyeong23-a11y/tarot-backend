package com.springProject.tarot.repository;

import com.springProject.tarot.entity.ReviewLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.Set;

public interface ReviewLikeRepository extends JpaRepository<ReviewLike, Long> {
    Optional<ReviewLike> findByReviewIdAndUserId(Long reviewId, Long userId);

    @Query("SELECT rl.review.id FROM ReviewLike rl WHERE rl.user.id = :userId")
    Set<Long> findLikedReviewIdsByUserId(@Param("userId") Long userId);
}
