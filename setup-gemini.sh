#!/bin/bash
# API 키 등 비밀값은 프로젝트 루트의 secret.properties 에 넣으세요 (git에 올라가지 않음).
# 서버에서는 환경변수(DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET_KEY, GEMINI_API_KEY)로 설정합니다.
./gradlew bootRun
