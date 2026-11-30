package com.springProject.tarot.dto.tarot;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TarotReadingRequest {
    private String fortuneCategory;
    private String cardId;
    private Boolean isReversed;
    private String relationshipStatus;
}
