package com.springProject.tarot.service;

import com.springProject.tarot.common.CustomException;
import com.springProject.tarot.dto.tarot.TarotCardResponse;
import com.springProject.tarot.dto.tarot.TarotReadingRequest;
import com.springProject.tarot.dto.tarot.TarotReadingResponse;
import com.springProject.tarot.entity.CardRanking;
import com.springProject.tarot.entity.TarotCard;
import com.springProject.tarot.entity.TarotReading;
import com.springProject.tarot.entity.User;
import com.springProject.tarot.enums.FortuneType;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.repository.CardRankingRepository;
import com.springProject.tarot.repository.TarotCardRepository;
import com.springProject.tarot.repository.TarotReadingRepository;
import com.springProject.tarot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TarotService {

    private final TarotReadingRepository tarotReadingRepository;
    private final TarotCardRepository tarotCardRepository;
    private final CardRankingRepository cardRankingRepository;
    private final UserRepository userRepository;
    private final AiReadingService aiReadingService;

    public List<TarotCardResponse> getCardsByCategory(String fortuneCategory) {
        return tarotCardRepository.findByFortuneCategory(fortuneCategory)
                .stream()
                .map(TarotCardResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public TarotReadingResponse drawTarot(Long userId, TarotReadingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));

        TarotCard card = tarotCardRepository.findById(request.getCardId())
                .orElseThrow(() -> new CustomException(ResultCode.BAD_REQUEST));

        FortuneType fortuneType = toFortuneType(request.getFortuneCategory());

        String aiReadingText = aiReadingService.generateReading(
                fortuneType,
                card,
                request.getIsReversed(),
                request.getRelationshipStatus(),
                user
        );

        TarotReading reading = TarotReading.builder()
                .user(user)
                .fortuneType(fortuneType)
                .cardId(card.getId())
                .isReversed(request.getIsReversed())
                .aiReading(aiReadingText)
                .build();
        tarotReadingRepository.save(reading);

        CardRanking cardRanking = cardRankingRepository.findById(card.getId())
                .orElseGet(() -> CardRanking.builder()
                        .cardId(card.getId())
                        .cardName(card.getNameKr())
                        .drawCount(0)
                        .build());
        cardRanking.increaseDrawCount();
        cardRankingRepository.save(cardRanking);

        return new TarotReadingResponse(reading);
    }

    private FortuneType toFortuneType(String fortuneCategory) {
        if (fortuneCategory == null) return FortuneType.TODAY_FORTUNE;
        return switch (fortuneCategory) {
            case "love_will", "love_something", "love_today", "love_confession",
                 "affection_destiny", "affection_soulmate" -> FortuneType.LOVE_WILL;
            case "money_today", "money_monthly", "money_invest", "money_job" -> FortuneType.MONEY_NOW;
            case "health_weekly", "etc_weekly" -> FortuneType.NEXT_WEEK_FORTUNE;
            case "etc_newyear" -> FortuneType.NEW_YEAR_FORTUNE;
            case "affection_marriage" -> FortuneType.MARRIAGE_FORTUNE;
            default -> FortuneType.TODAY_FORTUNE;
        };
    }
}
