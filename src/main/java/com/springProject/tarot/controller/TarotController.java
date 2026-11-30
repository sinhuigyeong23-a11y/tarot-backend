package com.springProject.tarot.controller;

import com.springProject.tarot.common.ApiResponse;
import com.springProject.tarot.config.UserPrincipal;
import com.springProject.tarot.dto.tarot.TarotCardResponse;
import com.springProject.tarot.dto.tarot.TarotReadingRequest;
import com.springProject.tarot.dto.tarot.TarotReadingResponse;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.service.TarotService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tarot")
@RequiredArgsConstructor
public class TarotController {

    private final TarotService tarotService;

    @GetMapping("/cards/{fortuneCategory}")
    public ApiResponse<List<TarotCardResponse>> getCards(@PathVariable String fortuneCategory) {
        List<TarotCardResponse> cards = tarotService.getCardsByCategory(fortuneCategory);
        return ApiResponse.success(ResultCode.SUCCESS, cards);
    }

    @PostMapping("/draw")
    public ApiResponse<TarotReadingResponse> drawTarot(
            Authentication authentication,
            @RequestBody TarotReadingRequest request) {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        TarotReadingResponse response = tarotService.drawTarot(userPrincipal.getId(), request);
        return ApiResponse.success(ResultCode.CREATED, response);
    }
}
