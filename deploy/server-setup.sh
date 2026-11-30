#!/bin/bash
# Oracle Cloud Ubuntu 서버용 설치/업데이트 스크립트 (여러 번 실행해도 안전)
# upload.ps1 이 자동으로 실행합니다. 직접 실행 시: sudo GEMINI_API_KEY=xxx bash server-setup.sh
set -euo pipefail

APP_DIR=/opt/tarot
ENV_FILE=/etc/tarot.env

echo "==> [1/6] 패키지 설치 (Java 17, MySQL)"
if ! command -v java >/dev/null || ! command -v mysqld >/dev/null; then
  apt-get update -y
  DEBIAN_FRONTEND=noninteractive apt-get install -y openjdk-17-jre-headless mysql-server iptables-persistent
fi
systemctl enable --now mysql

echo "==> [2/6] 메모리가 작으면 스왑 추가"
if [ "$(free -m | awk '/Mem:/{print $2}')" -lt 3000 ] && [ ! -f /swapfile ]; then
  fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile && swapon /swapfile
  echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

echo "==> [3/6] DB 및 비밀값 설정"
if [ ! -f "$ENV_FILE" ]; then
  DB_PASS=$(openssl rand -hex 16)
  JWT=$(openssl rand -base64 48 | tr -d '\n')
  mysql -u root <<SQL
CREATE DATABASE IF NOT EXISTS tarot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'tarot'@'localhost' IDENTIFIED BY '${DB_PASS}';
ALTER USER 'tarot'@'localhost' IDENTIFIED BY '${DB_PASS}';
GRANT ALL PRIVILEGES ON tarot.* TO 'tarot'@'localhost';
FLUSH PRIVILEGES;
SQL
  cat > "$ENV_FILE" <<ENV
DB_URL=jdbc:mysql://localhost:3306/tarot?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
DB_USERNAME=tarot
DB_PASSWORD=${DB_PASS}
JWT_SECRET_KEY=${JWT}
GEMINI_API_KEY=${GEMINI_API_KEY:-}
PORT=8080
ENV
  chmod 600 "$ENV_FILE"
elif [ -n "${GEMINI_API_KEY:-}" ]; then
  sed -i "s|^GEMINI_API_KEY=.*|GEMINI_API_KEY=${GEMINI_API_KEY}|" "$ENV_FILE"
fi

echo "==> [4/6] 앱 파일 배치"
id tarot >/dev/null 2>&1 || useradd --system --no-create-home --shell /usr/sbin/nologin tarot
mkdir -p "$APP_DIR"
if [ -f /tmp/app.jar ]; then mv /tmp/app.jar "$APP_DIR/app.jar"; fi
chown -R tarot:tarot "$APP_DIR"

echo "==> [5/6] 서비스 등록 (재부팅 시 자동 시작)"
cat > /etc/systemd/system/tarot.service <<UNIT
[Unit]
Description=Tarot Spring Boot API
After=network.target mysql.service
Requires=mysql.service

[Service]
User=tarot
WorkingDirectory=${APP_DIR}
EnvironmentFile=${ENV_FILE}
ExecStart=/usr/bin/java -XX:MaxRAMPercentage=60 -jar ${APP_DIR}/app.jar
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload
systemctl enable tarot
systemctl restart tarot

echo "==> [6/6] 서버 방화벽 8080 포트 열기"
if ! iptables -C INPUT -p tcp --dport 8080 -j ACCEPT 2>/dev/null; then
  iptables -I INPUT -p tcp --dport 8080 -j ACCEPT
  netfilter-persistent save
fi

echo ""
echo "✅ 완료! 앱 시작까지 30초 정도 걸려요."
echo "   로그 보기:  sudo journalctl -u tarot -f"
