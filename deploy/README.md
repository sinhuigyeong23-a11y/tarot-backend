# Oracle Cloud 무료 배포 가이드

## 1. 가입 (직접)
1. https://www.oracle.com/cloud/free/ → **Start for free**
2. Home Region: **South Korea North (Chuncheon)** 추천 (서울은 무료 서버 자리가 자주 없음)
   - ⚠️ 리전은 나중에 못 바꿔요. 무료 서버는 이 리전에서만 만들 수 있어요.
3. 카드 인증 (소액 승인 후 취소됨, 무료 리소스만 쓰면 과금 없음)

## 2. 서버 만들기 (직접)
콘솔 왼쪽 메뉴 → **Compute → Instances → Create instance**

| 항목 | 선택 |
|---|---|
| Name | tarot |
| Image | **Change image → Ubuntu → Canonical Ubuntu 24.04** |
| Shape | **Change shape → Ampere → VM.Standard.A1.Flex**, OCPU 1~2 / 메모리 6~12GB |
| Networking | 기본값 (새 VCN 생성, **Assign a public IPv4 address** 체크) |
| SSH keys | **Generate a key pair for me → Save private key** (⚠️ 이 `.key` 파일 꼭 보관) |

**Create** 클릭.
- `Out of capacity` 에러가 나면: 잠시 후 재시도하거나, Shape을 **VM.Standard.E2.1.Micro**(AMD, 1GB)로 바꿔도 돼요. 스크립트가 스왑을 자동으로 잡아줘요.

만들어지면 인스턴스 화면의 **Public IP address** 를 복사해 두세요.

## 3. 8080 포트 열기 (직접)
인스턴스 화면 → **Primary VNIC의 Subnet 링크** 클릭 → **Security** 탭(또는 Security Lists) → Default Security List → **Add Ingress Rules**
- Source CIDR: `0.0.0.0/0`
- IP Protocol: TCP
- Destination Port Range: `8080`

## 4. 배포 (스크립트)
PowerShell에서 `C:\Ttarot_be\tarot` 폴더로 이동 후:

```powershell
.\deploy\upload.ps1 -ServerIp <공인IP> -KeyPath <저장한 .key 파일 경로>
```

실행 정책 에러가 나면 앞에 한 번만: `Set-ExecutionPolicy -Scope Process Bypass`

끝나면 앱에서 쓸 주소: **`http://<공인IP>:8080`**
확인: 브라우저에서 `http://<공인IP>:8080/api/rankings/cards` 접속 → 401/403 에러 화면이 나오면 **정상** (로그인이 필요한 API라서). 아예 접속이 안 되면 3번 포트 설정 확인.

## 이후 코드 수정 → 재배포
같은 명령을 다시 실행하면 됩니다. DB 데이터와 비밀값은 그대로 유지돼요.

## 문제 생겼을 때
```powershell
ssh -i <key파일> ubuntu@<공인IP>
sudo journalctl -u tarot -n 100     # 앱 로그
sudo systemctl restart tarot        # 재시작
```

## 참고
- 지금은 `http://`라서 안드로이드 앱에서 막힐 수 있어요 → `AndroidManifest.xml`의 `<application>`에 `android:usesCleartextTraffic="true"` 추가. (iOS는 ATS 예외 설정 필요.) 정식 출시 전에는 도메인 + HTTPS 붙이는 걸 추천.
- 서버 DB 비밀번호·JWT 키는 서버 `/etc/tarot.env` 에 자동 생성돼요.
