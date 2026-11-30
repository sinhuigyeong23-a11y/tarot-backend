package com.springProject.tarot.dto.ranking;

import lombok.Getter;

@Getter
public class FortuneRankingResponse {
    private final int rank;
    private final String fortuneType;
    private final String fortuneName;
    private final long count;

    private static final java.util.Map<String, String> LABELS = java.util.Map.of(
            "LOVE_WILL", "연애/애정운",
            "MONEY_NOW", "재물운",
            "TODAY_FORTUNE", "오늘의 운세",
            "NEXT_WEEK_FORTUNE", "다음주 운세",
            "NEW_YEAR_FORTUNE", "신년 운세",
            "MARRIAGE_FORTUNE", "결혼운"
    );

    public FortuneRankingResponse(int rank, String fortuneType, long count) {
        this.rank = rank;
        this.fortuneType = fortuneType;
        this.fortuneName = LABELS.getOrDefault(fortuneType, fortuneType);
        this.count = count;
    }
}
