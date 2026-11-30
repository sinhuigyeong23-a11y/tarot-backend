package com.springProject.tarot.dto.ranking;

import com.springProject.tarot.entity.CardRanking;
import lombok.Getter;

@Getter
public class CardRankingResponse {
    private final int rank;
    private final String cardId;
    private final String cardName;
    private final int drawCount;

    public CardRankingResponse(int rank, CardRanking cardRanking) {
        this.rank = rank;
        this.cardId = cardRanking.getCardId();
        this.cardName = cardRanking.getCardName();
        this.drawCount = cardRanking.getDrawCount();
    }
}
