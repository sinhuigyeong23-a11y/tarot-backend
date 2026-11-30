package com.springProject.tarot.entity;

import com.springProject.tarot.enums.FortuneType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TarotReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="User_id", nullable=false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "fortune_type", nullable = false, length = 50)
    private FortuneType fortuneType;

    @Column(name = "card_id", nullable = false, length = 50)
    private String cardId;

    @Column(name = "is_reversed")
    private Boolean isReversed;

    @Column(name = "ai_reading", nullable = false, columnDefinition = "TEXT")
    private String aiReading;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Builder
    public TarotReading(User user, FortuneType fortuneType, String cardId, Boolean isReversed, String aiReading) {
        this.user = user;
        this.fortuneType = fortuneType;
        this.cardId = cardId;
        this.isReversed = isReversed;
        this.aiReading = aiReading;
    }



}
