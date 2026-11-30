package com.springProject.tarot.dto.tarot;

import com.springProject.tarot.entity.TarotReading;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TarotReadingResponse {
    private final Long id;
    private final String name;
    private final String fortuneType;
    private final String cardId;
    private final String aiReading;
    private final LocalDateTime createdAt;

    public TarotReadingResponse(TarotReading response) {
        this.id = response.getId();
        this.name = response.getUser().getName();
        this.fortuneType = response.getFortuneType().name();
        this.cardId = response.getCardId();
        this.aiReading = response.getAiReading();
        this.createdAt = response.getCreatedAt();
    }

}
