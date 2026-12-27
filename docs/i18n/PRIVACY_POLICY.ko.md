# 개인정보 처리방침 — MashForge

**시행일:** 2026년 12월 27일
**패키지:** `com.northfield.mashforge`
**개발자:** Northfield Software LTD (Maani Singh)
**등록 주소:** 89 Queens Head Road, Birmingham, UK
**지원 및 개인정보 문의:** `maanindersinghsidhu@gmail.com`

---

## 1. 오프라인 우선 아키텍처 및 추적 제로 보장

MashForge는 모든 물 화학, 스트라이크 온도, 자비 쓴맛/색상, 굴절계 ABV, 레시피 및 타이머 기능이 계정 벽, 타사 광고 SDK, 행동 분석 또는 크래시 추적 SDK 없이 **100% 오프라인**으로 작동하도록 설계되었습니다.

## 2. 기기에 로컬로 저장되는 데이터

모든 레시피, 사용자 정의 수돗물 프로필, 배치 로그, 단위 설정 및 활성 브루데이 타이머 상태는 OS가 암호화한 앱 스토리지(`Room` SQLite 데이터베이스 및 `DataStore` 환경 설정) 내에 기기에 로컬로 저장됩니다. 앱을 제거하거나 앱 스토리지를 지우면 클라우드 동기화를 명시적으로 활성화하지 않는 한 로컬 데이터가 영구적으로 삭제됩니다.

## 3. 사용자가 제어하는 선택적 기능

- **선택적 Google 로그인 및 Cloud Firestore 동기화 (Pro):** Google Credential Manager로 로그인을 선택한 경우 인증은 MashForge의 격리된 Identity Platform 테넌트로 범위가 지정되며, 디바이스 간에 레시피를 백업하고 동기화하기 위해 사용자의 사용자 ID(`uid`) 아래에 명명된 Cloud Firestore 데이터베이스(`mash-forge`)에 저장됩니다. **연구소 설정 및 클라우드 동기화**에서 언제든지 로그아웃하거나 `maanindersinghsidhu@gmail.com`을 통해 클라우드 레코드 삭제를 요청할 수 있습니다.
- **선택적 AI 수질 리포트 및 맥아 스캐너 (Pro):** AI 수질 리포트 스캐너에서 텍스트 붙여넣기를 명시적으로 제출하거나 이미지를 선택하면, 해당 페이로드는 구조화된 이온 및 맥아 데이터를 반환하기 위한 목적으로만 Firebase AI Logic(`gemini-2.5-flash`)을 통해 일시적으로 전송됩니다. MashForge는 Google Cloud API 약관 외의 모델 학습을 위해 제출된 사진을 판매하거나 보유하지 않습니다.
- **Google Play 결제:** 구독 및 평생 Pro 라이선스는 Google Play Billing 라이브러리 v8에 의해 직접 처리됩니다. MashForge는 결제 카드 세부 정보에 접근하거나 저장하지 않습니다.
- **권한:** 브루잉 타이머 시작 시 Android 13+ 런타임 프롬프트인 `POST_NOTIFICATIONS`만 요청되며, 브루잉 중에도 매시 레스트와 홉 카운트다운이 정상적으로 표시되도록 보장합니다.

## 4. 데이터 삭제 및 연락처

선택적으로 클라우드에 동기화된 브루 데이터를 내보내거나, 검토하거나, 삭제하려면 Google 계정 이메일 또는 로그인한 사용자 식별자를 포함하여 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.
