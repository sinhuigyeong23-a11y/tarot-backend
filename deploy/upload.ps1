# 사용법 (PowerShell, tarot 폴더에서):
#   .\deploy\upload.ps1 -ServerIp 123.45.67.89 -KeyPath C:\Users\me\Downloads\ssh-key.key
# 하는 일: jar 빌드 -> 서버로 업로드 -> 서버 설치/재시작. 코드 수정 후 다시 배포할 때도 똑같이 실행하면 됩니다.
param(
    [Parameter(Mandatory = $true)][string]$ServerIp,
    [Parameter(Mandatory = $true)][string]$KeyPath,
    [string]$User = "ubuntu"
)
$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

# Windows OpenSSH는 키 파일 권한이 넓으면 거부하므로 본인만 읽게 설정
icacls $KeyPath /inheritance:r /grant:r "$($env:USERNAME):R" | Out-Null

# 빌드 (Gradle 실행에 JDK 17+ 필요)
$jdk = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -match '(1[7-9]|[2-9]\d)\.' } | Select-Object -First 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
Write-Host "==> jar 빌드 중..."
& .\gradlew.bat bootJar --no-daemon -q
if ($LASTEXITCODE -ne 0) { throw "빌드 실패" }
$jar = Get-ChildItem build\libs\*-SNAPSHOT.jar | Where-Object { $_.Name -notmatch 'plain' } | Select-Object -First 1

# 로컬 secret.properties 에서 Gemini 키 읽기
$gemini = ""
if (Test-Path secret.properties) {
    $line = Select-String -Path secret.properties -Pattern '^GEMINI_API_KEY=(.*)$' | Select-Object -First 1
    if ($line) { $gemini = $line.Matches[0].Groups[1].Value.Trim() }
}

Write-Host "==> 서버로 업로드 중..."
scp -i $KeyPath -o StrictHostKeyChecking=accept-new $jar.FullName "${User}@${ServerIp}:/tmp/app.jar"
scp -i $KeyPath deploy\server-setup.sh "${User}@${ServerIp}:/tmp/server-setup.sh"
if ($LASTEXITCODE -ne 0) { throw "업로드 실패 (IP, 키 파일, Oracle 보안 목록 22번 포트 확인)" }

Write-Host "==> 서버 설치/재시작 중... (처음엔 몇 분 걸려요)"
ssh -i $KeyPath "${User}@${ServerIp}" "sed -i 's/\r$//' /tmp/server-setup.sh && sudo GEMINI_API_KEY='$gemini' bash /tmp/server-setup.sh"
if ($LASTEXITCODE -ne 0) { throw "서버 설치 실패" }

Write-Host ""
Write-Host "✅ 배포 완료! 앱에서 쓸 서버 주소:  http://${ServerIp}:8080"
