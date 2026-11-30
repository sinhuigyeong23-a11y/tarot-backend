package com.springProject.tarot.service;

import com.springProject.tarot.dto.ranking.CardRankingResponse;
import com.springProject.tarot.dto.ranking.FortuneRankingResponse;
import com.springProject.tarot.entity.CardRanking;
import com.springProject.tarot.enums.FortuneType;
import com.springProject.tarot.repository.CardRankingRepository;
import com.springProject.tarot.repository.TarotReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final CardRankingRepository cardRankingRepository;
    private final TarotReadingRepository tarotReadingRepository;

    @Transactional(readOnly = true)
    public List<CardRankingResponse> getCardRankings() {
        List<CardRanking> rankings = cardRankingRepository.findTop10ByOrderByDrawCountDesc();
        List<CardRankingResponse> result = new ArrayList<>();
        for (int i = 0; i < rankings.size(); i++) {
            result.add(new CardRankingResponse(i + 1, rankings.get(i)));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<FortuneRankingResponse> getFortuneRankings() {
        List<Object[]> rows = tarotReadingRepository.findFortuneTypeRankings();
        List<FortuneRankingResponse> result = new ArrayList<>();
        int limit = Math.min(rows.size(), 3);
        for (int i = 0; i < limit; i++) {
            String typeName = ((FortuneType) rows.get(i)[0]).name();
            long count = (Long) rows.get(i)[1];
            result.add(new FortuneRankingResponse(i + 1, typeName, count));
        }
        return result;
    }
}
