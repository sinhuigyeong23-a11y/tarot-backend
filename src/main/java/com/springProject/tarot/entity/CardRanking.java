package com.springProject.tarot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "card_rankings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardRanking {

    @Id
    @Column(name = "card_id", length = 50)
    private String cardId;

    @Column(name = "card_name", nullable = false, length = 100)
    private String cardName;

    @Column(name = "draw_count", nullable = false)
    private Integer drawCount = 0;

    @Builder
    public CardRanking(String cardId, String cardName, Integer drawCount) {
        this.cardId = cardId;
        this.cardName = cardName;
        this.drawCount = drawCount != null ? drawCount : 0;
    }

    public void increaseDrawCount() {
        this.drawCount++;
    }

    public void updateCardName(String name) {
        this.cardName = name;
    }
}
