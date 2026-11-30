package com.springProject.tarot.controller;

import com.springProject.tarot.common.ApiResponse;
import com.springProject.tarot.dto.ranking.CardRankingResponse;
import com.springProject.tarot.dto.ranking.FortuneRankingResponse;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @GetMapping("/cards")
    public ApiResponse<List<CardRankingResponse>> getCardRankings() {
        return ApiResponse.success(ResultCode.SUCCESS, rankingService.getCardRankings());
    }

    @GetMapping("/fortunes")
    public ApiResponse<List<FortuneRankingResponse>> getFortuneRankings() {
        return ApiResponse.success(ResultCode.SUCCESS, rankingService.getFortuneRankings());
    }
}
