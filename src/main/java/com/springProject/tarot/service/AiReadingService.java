package com.springProject.tarot.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.springProject.tarot.common.CustomException;
import com.springProject.tarot.entity.TarotCard;
import com.springProject.tarot.entity.User;
import com.springProject.tarot.enums.FortuneType;
import com.springProject.tarot.enums.ResultCode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AiReadingService {

    @Value("${ai.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.gemini.model:gemini-2.5-flash}")
    private String model;

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    
    // AI 응답이 길어질 경우를 대비해 타임아웃을 넉넉히 설정 (기본 10초 -> 60초)
    private final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * Google Gemini API를 사용하여 타로 해석 생성
     */
    public String generateReading(FortuneType fortuneType, TarotCard card, Boolean isReversed, String relationshipStatus, User user) {
        if (apiKey == null || apiKey.isEmpty()) {
            return generateMockReading(fortuneType, card.getNameKr());
        }

        String prompt = createPrompt(fortuneType, card, isReversed, relationshipStatus, user);
        try {
            return callGeminiApi(prompt, model);
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("503")) {
                log.warn("모델 과부하 — 2초 후 재시도");
                try {
                    Thread.sleep(2000);
                    return callGeminiApi(prompt, model);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                } catch (IOException retryEx) {
                    log.error("재시도 실패: {}", retryEx.getMessage());
                    throw new CustomException(ResultCode.AI_SERVICE_ERROR, retryEx.getMessage());
                }
            }
            log.error("Gemini API 호출 실패: {}", e.getMessage());
            throw new CustomException(ResultCode.AI_SERVICE_ERROR, e.getMessage());
        }
    }

    
    private String callGeminiApi(String prompt, String modelName) throws IOException {
        // Request JSON 생성
        JsonObject requestBody = new JsonObject();

        JsonArray contents = new JsonArray();
        JsonObject contentObj = new JsonObject();
        contentObj.addProperty("role", "user");

        JsonArray parts = new JsonArray();
        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", prompt);
        parts.add(textPart);

        contentObj.add("parts", parts);
        contents.add(contentObj);
        requestBody.add("contents", contents);
        
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", 0.7);
        generationConfig.addProperty("maxOutputTokens", 4096);
        requestBody.add("generationConfig", generationConfig);

        // 타로 해석 특성상 필터링에 걸려 응답이 잘리는 것을 방지하기 위해 안전 설정(Safety Settings) 완화
        JsonArray safetySettings = new JsonArray();
        String[] categories = {
            "HARM_CATEGORY_HARASSMENT",
            "HARM_CATEGORY_HATE_SPEECH",
            "HARM_CATEGORY_SEXUALLY_EXPLICIT",
            "HARM_CATEGORY_DANGEROUS_CONTENT"
        };
        for (String category : categories) {
            JsonObject safetySetting = new JsonObject();
            safetySetting.addProperty("category", category);
            safetySetting.addProperty("threshold", "BLOCK_NONE");
            safetySettings.add(safetySetting);
        }
        requestBody.add("safetySettings", safetySettings);

        String url = String.format(GEMINI_API_URL, modelName) + "?key=" + apiKey;
        RequestBody body = RequestBody.create(requestBody.toString(), MediaType.parse("application/json"));
        
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("User-Agent", "tarot-app/1.0")
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "";
                log.error("Gemini API 에러 ({}) - {}", response.code(), errorBody);
                throw new IOException("API 호출 실패: " + response.code() + " - " + errorBody);
            }

            assert response.body() != null;
            String responseBody = response.body().string();
            
            log.info("Gemini Raw Response: {}", responseBody); // 디버깅용: AI가 보낸 원본 응답 확인
            return extractMessageFromResponse(responseBody);
        }
    }

    /**
     * API 응답에서 메시지 추출
     */
    private String extractMessageFromResponse(String responseBody) {
        try {
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            
            if (!json.has("candidates") || json.getAsJsonArray("candidates").size() == 0) {
                log.warn("Gemini API 응답에 candidates가 없습니다");
                return "타로 해석을 생성할 수 없습니다.";
            }
            
            JsonObject candidate = json.getAsJsonArray("candidates")
                    .get(0)
                    .getAsJsonObject();
            
            if (!candidate.has("content")) {
                log.warn("Gemini API 응답에 content가 없습니다");
                return "타로 해석을 생성할 수 없습니다.";
            }
            
            JsonArray parts = candidate.getAsJsonObject("content")
                    .getAsJsonArray("parts");
            
            if (parts.size() == 0) {
                log.warn("Gemini API 응답에 parts가 없습니다");
                return "타로 해석을 생성할 수 없습니다.";
            }
            
            // 응답이 여러 part로 나뉘어 올 수 있으므로 모두 합쳐줍니다.
            StringBuilder fullText = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                fullText.append(parts.get(i).getAsJsonObject().get("text").getAsString());
            }
            
            return fullText.toString();
        } catch (Exception e) {
            log.error("응답 파싱 실패: {}", e.getMessage());
            return "타로 해석을 생성할 수 없습니다.";
        }
    }

    /**
     * 타로 해석 프롬프트 생성
     */
    private String createPrompt(FortuneType fortuneType, TarotCard card, Boolean isReversed, String relationshipStatus, User user) {
        String direction = Boolean.TRUE.equals(isReversed) ? "역방향(Reversed)" : "정방향(Upright)";
        String relationContext = ((fortuneType == FortuneType.LOVE_WILL || fortuneType == FortuneType.MARRIAGE_FORTUNE) && relationshipStatus != null && !relationshipStatus.isEmpty()) ?
                "- 연애 상태: " + relationshipStatus + "\n" : "";

        String name = (user.getName() != null) ? user.getName() : "내담자";
        String birthDay = (user.getBirthDay() != null) ? user.getBirthDay() : "알 수 없음";
        String birthTime = (user.getBirthTime() != null) ? user.getBirthTime() : "알 수 없음";
        String gender = (user.getGender() != null) ? user.getGender() : "알 수 없음";

        String prompt = String.format(
                "당신은 트렌디하고 직설적이며 '도파민이 터지는' 타로 리더입니다. " +
                "추상적이고 영적인 뜬구름 잡는 이야기(예: 아름다운 영혼이시여, 우주의 기운 등)는 피하고, " +
                "대신, 당장 내일 일어날 일처럼 아주 현실적이고 구체적인 예측과 행동 지침을 중심으로 답변해주세요.\n\n" +
                "[내담자 정보]\n" +
                "- 이름: %s\n" +
                "- 생년월일: %s\n" +
                "- 태어난 시간: %s\n" +
                "- 성별: %s\n" +
                "%s\n" +
                "[타로 카드 정보]\n" +
                "- 카드 이름: %s(%s) / %s\n" +
                "- 카드 방향: %s\n" +
                "- 카드 키워드: %s\n" +
                "- 카드 의미: %s\n" +
                "- 운세 유형: %s\n\n" +
                "다음 요소들을 자연스럽게 녹여내어 3-4문단으로 작성해주세요 (1, 2, 3 같은 번호는 달지 마세요):\n" +
                "1. [임박한 미래]: 운세 유형에 맞춰 조만간 일어날 구체적인 사건.\n" +
                "2. [구체적인 행동 지침]: 내담자가 당장 해야 할 현실적인 행동.\n" +
                "   (%s)\n" +
                "3. [행운의 팁]: 행운을 끌어당길 구체적인 장소, 아이템, 또는 컬러.\n" +
                "이모지는 너무 남발하지 말고, 글의 분위기를 살려줄 정도로만(문단당 1~2개) 적절히 사용해 주세요.",
                name, birthDay, birthTime, gender, relationContext,
                card.getNameKr(), card.getNameEn(), card.getSubcategory(),
                direction, card.getKeywords(), card.getDescription(),
                getFortuneTypeKorean(fortuneType), getFortuneSpecificGuide(fortuneType)
        );

        System.out.println("\n============== Gemini API 요청 프롬프트 ==============");
        System.out.println(prompt);
        System.out.println("====================================================\n");

        return prompt;
    }

    /**
     * 운세 유형을 한국어로 변환
     */
    private String getFortuneTypeKorean(FortuneType fortuneType) {
        return switch (fortuneType) {
            case LOVE_WILL -> "연애/결혼 운세";
            case MONEY_NOW -> "재정/금전 운세";
            case TODAY_FORTUNE -> "오늘의 운세";
            case NEW_YEAR_FORTUNE -> "신년 운세";
            case NEXT_WEEK_FORTUNE -> "다음주 운세";
            case MARRIAGE_FORTUNE -> "결혼 운세";
        };
    }

    /**
     * 운세 유형별 구체적인 예시 가이드 제공 (AI에게 상황에 맞는 도파민 팁 주입)
     */
    private String getFortuneSpecificGuide(FortuneType fortuneType) {
        return switch (fortuneType) {
            case LOVE_WILL -> "예: [미래] '이번 주말에 뜻밖의 연락이 옵니다', [행동] '프사를 밝은 걸로 바꾸세요'";
            case MONEY_NOW -> "예: [미래] '생각지도 못한 꽁돈이나 보너스가 들어옵니다', [행동] '오늘은 충동구매를 참고 적금을 드세요'";
            case TODAY_FORTUNE -> "예: [미래] '오늘 오후 3시쯤 기분 좋은 소식을 듣게 됩니다', [행동] '오늘 점심은 평소 안 먹던 메뉴를 시도해보세요'";
            case NEW_YEAR_FORTUNE -> "예: [미래] '올해 상반기 안에 오랫동안 준비한 일이 크게 터집니다', [행동] '다이어리에 올해 가장 이루고 싶은 목표 3가지를 당장 적으세요'";
            case NEXT_WEEK_FORTUNE -> "예: [미래] '다음 주 수요일쯤 예상치 못한 귀인의 도움을 받습니다', [행동] '이번 주말에는 약속을 잡지 말고 푹 쉬면서 체력을 비축하세요'";
            case MARRIAGE_FORTUNE -> "예: [미래] '머지않아 결혼을 전제로 만날 진지한 인연이 나타납니다', [행동] '주변에서 들어오는 소개팅이나 모임 자리는 절대 거절하지 마세요'";
        };
    }

    /**
     * API 키가 없을 때 기본 응답 생성
     */
    private String generateMockReading(FortuneType fortuneType, String cardId) {
        return String.format(
                "🔮 타로 카드 해석 [%s]\n\n" +
                "선택하신 카드: %s\n" +
                "운세 유형: %s\n\n" +
                "이것은 시뮬레이션 응답입니다.\n" +
                "Google Gemini API 키를 설정하면 AI 기반의 깊이 있는 타로 해석을 받을 수 있습니다.\n" +
                "application.properties 파일에서 ai.gemini.api-key를 설정해주세요.",
                cardId, cardId, getFortuneTypeKorean(fortuneType)
        );
    }
}
