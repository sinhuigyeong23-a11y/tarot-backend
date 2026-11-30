# 달빛들의 예언 — Backend API 명세서

## 📌 개요

| 항목 | 내용 |
|------|------|
| Base URL | `http://{서버IP}:8080/api` (개발 중: `172.20.10.9:8080`) |
| 인증 방식 | JWT Bearer Token |
| 응답 형식 | JSON |
| AI 엔진 | Google Gemini API (`gemini-2.5-flash`) |
| 공개 엔드포인트 | `POST /users/auth/signup`, `POST /users/auth/signin` |
| 보호 엔드포인트 | 그 외 모든 엔드포인트 — JWT 필수 |

---

## 🏗 시스템 아키텍처

```
[React Native App]
        │  HTTP + JWT
        ▼
[Spring Boot Server :8080]
  ├─ SecurityConfig (JWT 필터)
  ├─ Controller Layer
  │    ├─ UserController    /api/users/**
  │    ├─ TarotController   /api/tarot/**
  │    ├─ ReviewController  /api/reviews/**
  │    └─ RankingController /api/rankings/**
  ├─ Service Layer
  │    ├─ UserService       (회원 CRUD, BCrypt 암호화)
  │    ├─ TarotService      (카드 조회, 뽑기, 랭킹 업데이트)
  │    ├─ AiReadingService  (Gemini API 호출)
  │    ├─ ReviewService     (리뷰 CRUD, 좋아요 토글)
  │    └─ RankingService    (카드/운세 랭킹 집계)
  └─ Repository Layer (JPA)
        └─ MySQL DB
              ├─ users
              ├─ tarot_cards
              ├─ tarot_readings
              ├─ reviews
              ├─ review_likes
              └─ card_rankings
```

---

## 🔐 공통 응답 형식

```json
{
  "code": "S01",
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": { ... }
}
```

### 응답 코드표

| 코드 | HTTP | 의미 |
|------|------|------|
| S01 | 200 | 요청 성공 |
| S02 | 201 | 생성 성공 |
| C01 | 400 | 잘못된 요청 (존재하지 않는 cardId 등) |
| C02 | 400 | 인증 실패 (비밀번호 불일치) |
| C03 | 400 | 사용자 없음 |
| C04 | 400 | 아이디 중복 |
| C13 | 400 | 리뷰 없음 |
| E01 | 500 | 서버 내부 오류 |
| E02 | 500 | AI 서비스 오류 (Gemini API 실패) |

---

## 🔑 JWT 인증 흐름

```
1. 로그인 → 서버가 JWT 발급 (만료: 1시간)
2. 이후 요청마다 헤더에 포함
   Authorization: Bearer {token}
3. JwtAuthenticationFilter가 토큰 검증
   → 성공: SecurityContext에 UserPrincipal 저장
   → 실패: 401 응답
4. 컨트롤러에서 @AuthenticationPrincipal 또는
   Authentication으로 userId 추출
```

---

## 👤 사용자 API

### 1. 회원가입 `POST /users/auth/signup`

**인증 불필요**

**처리 흐름:** userName 중복 확인 → BCrypt로 비밀번호 암호화 → DB 저장 → userId 반환

#### Request Body

```json
{
  "userName": "user123",
  "userPw": "password123",
  "name": "홍길동",
  "birthDay": "20000101",
  "birthTime": "1430",
  "gender": "male"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| userName | String | O | 로그인 아이디 (DB unique 제약) |
| userPw | String | O | 비밀번호 → BCryptPasswordEncoder로 저장 |
| name | String | O | 실명 — AI 프롬프트에 사용됨 |
| birthDay | String | O | 생년월일 YYYYMMDD — AI 프롬프트에 사용됨 |
| birthTime | String | △ | 출생시각 HHMM — AI 프롬프트에 사용됨 (모를 경우 null 가능) |
| gender | String | △ | 성별 — AI 프롬프트에 사용됨 (**현재 프론트에서 미전송**, AI에 "알 수 없음"으로 전달됨) |

> **왜 name/birthDay/birthTime/gender를 저장하나?**  
> 타로 뽑기 시 Gemini AI에게 "내담자 정보"로 전달하여 개인화된 해석을 생성하기 위함  
> gender는 백엔드 DB에 컬럼이 있지만 **현재 회원가입 폼에 입력란이 없어** null로 저장됨

#### Response

```json
{ "code": "S02", "message": "성공적으로 생성되었습니다.", "data": 1 }
```
`data`: 생성된 userId (Long)

#### 실패 케이스

```json
{ "code": "C04", "message": "이미 사용 중인 아이디입니다.", "data": null }
```

---

### 2. 로그인 `POST /users/auth/signin`

**인증 불필요**

**처리 흐름:** userName으로 사용자 조회 → BCrypt 비밀번호 검증 → JWT 생성(userId + userName 포함) → 응답

#### Request Body

```json
{
  "userName": "user123",
  "userPw": "password123"
}
```

#### Response (성공)

```json
{
  "code": "S01",
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": {
    "userId": 1,
    "userName": "user123",
    "name": "홍길동",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| userId | Long | 사용자 PK — AuthContext의 userId로 저장 |
| userName | String | 로그인 아이디 |
| name | String | 실명 — AuthContext의 userName(화면 표시)으로 저장 |
| token | String | JWT — 이후 모든 요청에 필수 |

#### 실패 케이스

| 상황 | code | message |
|------|------|---------|
| 존재하지 않는 아이디 | C03 | 존재하지 않는 사용자입니다. |
| 비밀번호 불일치 | C02 | 인증에 실패했습니다. 아이디나 비밀번호를 확인해주세요. |

---

### 3. 회원정보 수정 `PUT /users/me`

**JWT 필수**

**처리 흐름:** JWT에서 userId 추출 → 사용자 조회 → null/blank가 아닌 필드만 선택적 업데이트

#### Request Body

```json
{
  "name": "홍길순",
  "birthDay": "19990515",
  "birthTime": "0900"
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| name | String | 변경할 이름 (null이면 기존 값 유지) |
| birthDay | String | 변경할 생년월일 YYYYMMDD |
| birthTime | String | 변경할 출생시각 HHMM |

#### Response

```json
{ "code": "S01", "message": "요청이 성공적으로 처리되었습니다.", "data": null }
```

---

## 🔮 타로 API

### 4. 카드 목록 조회 `GET /tarot/cards/{fortuneCategory}`

**JWT 필수**

**처리 흐름:** fortuneCategory 문자열로 DB에서 TarotCard 조회 → 목록 반환

#### URL Parameter

`fortuneCategory` — 운세 카테고리 문자열 (아래 매핑표 참고)

#### fortuneCategory 값 목록

앱의 운세 목록 화면에서 각 운세 항목이 API를 호출할 때 사용하는 값입니다.

| fortuneCategory 값 | 화면 표시 이름 | 내부 FortuneType |
|-------------------|--------------|----------------|
| `love_will` | 그 사람과 잘될까? | LOVE_WILL |
| `love_something` | 두근두근 썸씽 | LOVE_WILL |
| `love_today` | 오늘의 연애운 | LOVE_WILL |
| `love_confession` | 짝사랑 고백해도 될까? | LOVE_WILL |
| `affection_destiny` | 지금 내 인연은? | LOVE_WILL |
| `affection_soulmate` | 소울메이트 찾기 | LOVE_WILL |
| `affection_marriage` | 올해 결혼운 | MARRIAGE_FORTUNE |
| `money_today` | 오늘의 재물운 | MONEY_NOW |
| `money_monthly` | 이번 달 금전운 | MONEY_NOW |
| `money_invest` | 투자해도 될까? | MONEY_NOW |
| `money_job` | 취업/승진운 | MONEY_NOW |
| `health_weekly` | 이번 주 컨디션 | NEXT_WEEK_FORTUNE |
| `etc_weekly` | 이번 주 운세 | NEXT_WEEK_FORTUNE |
| `etc_newyear` | 신년운 | NEW_YEAR_FORTUNE |
| `health_today` | 오늘의 건강운 | TODAY_FORTUNE (기본) |
| `health_diet` | 다이어트 성공할까? | TODAY_FORTUNE (기본) |
| `etc_daily` | 오늘의 종합운 | TODAY_FORTUNE (기본) |
| `etc_study` | 학업/시험운 | TODAY_FORTUNE (기본) |
| `etc_travel` | 여행운 | TODAY_FORTUNE (기본) |
| `etc_relationship` | 대인관계운 | TODAY_FORTUNE (기본) |

> **왜 fortuneCategory와 FortuneType이 분리되어 있나?**  
> 화면의 운세 항목은 20가지로 세분화되어 있지만, AI 프롬프트는 6가지 큰 카테고리로 묶어 운세 맥락에 맞는 해석 가이드를 제공함.  
> switch 문에 없는 fortuneCategory는 모두 `TODAY_FORTUNE`으로 처리됨 (`TarotService.toFortuneType` 기본값)

#### Response

```json
{
  "code": "S01",
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": [
    {
      "id": "lw_001",
      "name": "Moonlit Bond",
      "name_kr": "달빛의 인연",
      "category": "연애운",
      "subcategory": "그사람과 잘될까?",
      "keywords": ["운명", "연결", "인연"],
      "description": "달빛 아래 맺어진 인연, 이어질 운명이 보여요",
      "colorTheme": "love"
    }
  ]
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| id | String | 카드 고유 ID (뽑기 요청 시 사용) |
| name | String | 카드 영문명 |
| name_kr | String | 카드 한국어명 |
| category | String | 운세 카테고리 |
| subcategory | String | 세부 분류 (major/minor 등) |
| keywords | List\<String\> | 카드 키워드 — AI 프롬프트에 사용됨 |
| description | String | 카드 의미 — AI 프롬프트에 사용됨 |
| colorTheme | String | 앱 UI 색상 테마 HEX |

---

### 5. 타로 카드 뽑기 `POST /tarot/draw`

**JWT 필수**

**처리 흐름:**
```
1. JWT에서 userId 추출 → 사용자 조회 (이름, 생년월일, 성별 등 AI용 정보)
2. cardId로 TarotCard 조회 (키워드, 설명 등)
3. fortuneCategory → FortuneType enum 변환
4. Gemini AI에 프롬프트 전송 (사용자 정보 + 카드 정보 + 운세 가이드)
5. AI 응답 수신 (3~4문단 한국어 해석)
6. TarotReading 엔티티로 DB 저장
7. CardRanking upsert (해당 카드 drawCount +1)
8. 결과 반환
```

#### Request Body

```json
{
  "fortuneCategory": "love_will",
  "cardId": "lw_001",
  "isReversed": false,
  "relationshipStatus": "솔로"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| fortuneCategory | String | O | 운세 카테고리 (위 매핑표 참고) |
| cardId | String | O | 카드 ID (카드 목록 조회 결과의 `id`) |
| isReversed | Boolean | △ | 역방향 여부 — AI 프롬프트에 반영 |
| relationshipStatus | String | △ | 연애 상태 ("솔로", "연애중" 등) — LOVE_WILL / MARRIAGE_FORTUNE일 때만 AI에 전달 |

#### AI 프롬프트 구성

```
[내담자 정보]
- 이름: {user.name}
- 생년월일: {user.birthDay}
- 태어난 시간: {user.birthTime}
- 성별: {user.gender}
- 연애 상태: {relationshipStatus}  ← 연애/결혼운일 때만

[타로 카드 정보]
- 카드 이름: {card.nameKr}({card.nameEn}) / {card.subcategory}
- 카드 방향: 정방향(Upright) 또는 역방향(Reversed)
- 카드 키워드: {card.keywords}
- 카드 의미: {card.description}
- 운세 유형: {FortuneType 한국어}

→ AI는 [임박한 미래], [행동 지침], [행운의 팁] 3~4문단으로 응답
```

- 모델: `gemini-2.5-flash`
- 온도(temperature): 0.7
- 최대 토큰: 4096
- API 키 미설정 시: 시뮬레이션 응답 반환

#### Response (성공)

```json
{
  "code": "S02",
  "message": "성공적으로 생성되었습니다.",
  "data": {
    "id": 1,
    "name": "홍길동",
    "fortuneType": "LOVE_WILL",
    "cardId": "lw_001",
    "aiReading": "달빛의 인연 카드가 나왔네요 🔮 이번 주말, 뜻밖의 연락이 옵니다...",
    "createdAt": "2026-06-09T14:30:00"
  }
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| id | Long | TarotReading PK |
| name | String | 사용자 실명 |
| fortuneType | String | 내부 FortuneType enum 이름 |
| cardId | String | 뽑힌 카드 ID |
| aiReading | String | Gemini AI가 생성한 타로 해석 텍스트 |
| createdAt | LocalDateTime | 생성 시각 |

#### 실패 케이스

| 상황 | code |
|------|------|
| 존재하지 않는 cardId | C01 |
| Gemini API 호출 실패 | E02 |

---

## 💬 리뷰 API

### 6. 전체 리뷰 조회 `GET /reviews`

**JWT 필수**

**처리 흐름:**
```
1. 모든 리뷰를 createdAt 내림차순 조회
2. 현재 사용자가 좋아요한 reviewId 목록 조회 (review_likes 테이블)
3. 각 리뷰의 liked 여부 = likedIds.contains(review.id)
```

#### Response

```json
{
  "code": "S01",
  "data": [
    {
      "id": 1,
      "userName": "user123",
      "fortuneName": "연애운",
      "rating": 5,
      "text": "정말 정확했어요!",
      "likesCount": 3,
      "liked": false,
      "createdAt": "2026-06-09T18:00:00"
    }
  ]
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| id | Long | 리뷰 PK |
| userName | String | 작성자 로그인 아이디 |
| fortuneName | String | 운세 이름 (작성자가 입력한 문자열) |
| rating | int | 별점 1~5 |
| text | String | 리뷰 본문 |
| likesCount | int | 총 좋아요 수 |
| liked | boolean | **현재 요청 사용자의** 좋아요 여부 |
| createdAt | LocalDateTime | 작성일시 |

---

### 7. 내 리뷰 조회 `GET /reviews/my`

**JWT 필수**

전체 리뷰 조회와 응답 형식 동일. 차이점:
- 현재 사용자가 작성한 리뷰만 반환
- `liked` 값은 항상 `true`

---

### 8. 리뷰 작성 `POST /reviews`

**JWT 필수**

**처리 흐름:** JWT에서 userId 추출 → Review 엔티티 생성(초기 likesCount = 0) → DB 저장

#### Request Body

```json
{
  "fortuneName": "연애 운세",
  "rating": 5,
  "text": "정말 정확한 해석이었어요!"
}
```

| 필드 | 타입 | 필수 | 제약 |
|------|------|------|------|
| fortuneName | String | O | — |
| rating | Byte | O | 1~5 |
| text | String | O | — |

#### Response

```json
{ "code": "S02", "data": 1 }
```
`data`: 생성된 reviewId (Long)

---

### 9. 좋아요 토글 `POST /reviews/{reviewId}/likes`

**JWT 필수**

**처리 흐름:**
```
review_likes 테이블에서 (reviewId, userId) 조회
  ├─ 있으면 → 삭제 + reviews.likesCount - 1
  └─ 없으면 → 삽입 + reviews.likesCount + 1
```

#### Response

```json
{ "code": "S01", "data": null }
```

#### 실패 케이스

```json
{ "code": "C13", "message": "존재하지 않는 리뷰입니다.", "data": null }
```

---

## 🏆 랭킹 API

### 10. 카드 랭킹 `GET /rankings/cards`

**JWT 필수**

**처리 흐름:** card_rankings 테이블에서 drawCount 내림차순 Top 10 조회

> 카드가 뽑힐 때마다 TarotService에서 card_rankings를 upsert하여 실시간 반영

#### Response

```json
{
  "code": "S01",
  "data": [
    { "rank": 1, "cardId": "THE_SUN", "cardName": "태양", "drawCount": 42 },
    { "rank": 2, "cardId": "THE_FOOL", "cardName": "바보", "drawCount": 35 }
  ]
}
```

---

### 11. 운세 랭킹 `GET /rankings/fortunes`

**JWT 필수**

**처리 흐름:** tarot_readings 테이블에서 fortuneType별 GROUP BY COUNT → 내림차순 Top 3

#### Response

```json
{
  "code": "S01",
  "data": [
    { "rank": 1, "fortuneType": "LOVE_WILL",     "fortuneName": "연애/애정운", "count": 120 },
    { "rank": 2, "fortuneType": "MONEY_NOW",      "fortuneName": "재물운",     "count": 87 },
    { "rank": 3, "fortuneType": "TODAY_FORTUNE",  "fortuneName": "오늘의 운세","count": 63 }
  ]
}
```

---

## 📋 전체 엔드포인트 요약

| # | 메서드 | 경로 | 인증 | 설명 |
|---|--------|------|------|------|
| 1 | POST | `/users/auth/signup` | ❌ | 회원가입 |
| 2 | POST | `/users/auth/signin` | ❌ | 로그인 → JWT 발급 |
| 3 | PUT | `/users/me` | ✅ | 회원정보 수정 |
| 4 | GET | `/tarot/cards/{fortuneCategory}` | ✅ | 운세별 카드 목록 |
| 5 | POST | `/tarot/draw` | ✅ | 카드 뽑기 + AI 해석 |
| 6 | GET | `/reviews` | ✅ | 전체 리뷰 조회 |
| 7 | GET | `/reviews/my` | ✅ | 내 리뷰 조회 |
| 8 | POST | `/reviews` | ✅ | 리뷰 작성 |
| 9 | POST | `/reviews/{reviewId}/likes` | ✅ | 좋아요 토글 |
| 10 | GET | `/rankings/cards` | ✅ | 카드 랭킹 Top 10 |
| 11 | GET | `/rankings/fortunes` | ✅ | 운세 랭킹 Top 3 |

---

## 📋 curl 테스트 예시

```bash
# 1. 회원가입
curl -X POST http://{서버IP}:8080/api/users/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"userName":"testuser","userPw":"password123","name":"홍길동","birthDay":"20000101","birthTime":"1430"}'

# 2. 로그인 (응답의 token 복사)
curl -X POST http://{서버IP}:8080/api/users/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"userName":"testuser","userPw":"password123"}'

# 3. 카드 목록 조회
curl http://{서버IP}:8080/api/tarot/cards/love_will \
  -H "Authorization: Bearer {TOKEN}"

# 4. 타로 카드 뽑기
curl -X POST http://{서버IP}:8080/api/tarot/draw \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {TOKEN}" \
  -d '{"fortuneCategory":"love_will","cardId":"lw_001","isReversed":false,"relationshipStatus":"솔로"}'

# 5. 리뷰 작성
curl -X POST http://{서버IP}:8080/api/reviews \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {TOKEN}" \
  -d '{"fortuneName":"연애운","rating":5,"text":"정말 정확했어요!"}'

# 6. 좋아요 토글
curl -X POST http://{서버IP}:8080/api/reviews/1/likes \
  -H "Authorization: Bearer {TOKEN}"

# 7. 운세 랭킹
curl http://{서버IP}:8080/api/rankings/fortunes \
  -H "Authorization: Bearer {TOKEN}"
```

---

## ⚠️ 주의사항

| 항목 | 내용 |
|------|------|
| JWT 만료 | 1시간 (`expirationTime: 3600000`) — 만료 후 재로그인 필요 |
| 토큰 전송 | `Authorization: Bearer {token}` 헤더 |
| 토큰 저장 (프론트) | `AsyncStorage` 사용 (`auth_token`, `token_expiry`, `user_name`, `user_id`) |
| fortuneCategory | 요청 시 소문자 + 언더스코어 형식 (예: `love_will`) |
| fortuneType | 응답에서는 대문자 enum 이름 (예: `LOVE_WILL`) |
| cardId | 카드 목록 조회 결과의 `id` 값 그대로 사용 (예: `lw_001`) |
| AI 응답 시간 | Gemini API 호출로 인해 타로 뽑기는 수~십 초 소요될 수 있음 |
| API 키 미설정 | `ai.gemini.api-key` 없으면 시뮬레이션 텍스트 반환 |
| gender 미전송 | 현재 회원가입 폼에 성별 입력란 없음 → DB에 null 저장 → AI에 "알 수 없음" 전달 |
| Base URL | 개발 환경 WiFi IP 사용 (`src/config/index.js`에서 관리) |
