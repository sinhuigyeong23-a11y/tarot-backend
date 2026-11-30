package com.springProject.tarot.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResultCode {

    SUCCESS("S01", "요청이 성공적으로 처리되었습니다."),
    CREATED("S02", "성공적으로 생성되었습니다."),

    BAD_REQUEST("C01", "잘못된 요청입니다."),
    UNAUTHORIZED("C02", "인증에 실패했습니다. 아이디나 비밀번호를 확인해주세요."),
    USER_NOT_FOUND("C03", "존재하지 않는 사용자입니다."),
    REVIEW_NOT_FOUND("C13", "존재하지 않는 리뷰입니다."),
    DUPLICATE_USERNAME("C04", "이미 사용 중인 아이디입니다."),
    AI_SERVICE_ERROR("E02", "AI 서비스 호출에 실패했습니다."),

    INTERNAL_SERVER_ERROR("E01", "서버 내부 오류가 발생했습니다.");

    private final String code;
    private final String message;
}
