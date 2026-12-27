# MashForge (`com.northfield.mashforge`)

**MashForge**는 안드로이드용으로 Kotlin과 Jetpack Compose를 사용하여 네이티브로 구축된 전문적이고 오프라인 우선(offline-first)인 홈브류 물 화학, 당화 온도 및 굴절계 ABV 계산 연구소입니다.

## 🧪 핵심 기능

- **올그레인 물 화학 및 염류 솔버**: Palmer & Mosher 방정식(`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`)을 사용하여 잔류 알칼리도(RA)를 계산하고, 맥아 Lovibond 산도로부터 매시 pH를 예측하며, 칼슘, 마그네슘, 나트륨, 염화물, 황산염 및 중탄산염 이온 비율을 맞춥니다.
- **염 및 산 첨가**: 석고($\text{CaSO}_4$), 염화칼슘($\text{CaCl}_2$), 엡솜염($\text{MgSO}_4$), 젖산(88%), 인산을 정확하게 투여하여 목표 Burton, Pilsen 또는 Munich 프로필을 달성합니다.
- **스트라이크 온도 계산기**: 열용량 보정이 포함된 정밀한 Palmer 곡물 온도 및 물 용량 계산.
- **Tinseth IBU 및 Morey SRM 추정기**: 실시간 홉 이용률 및 파인트 잔 색상 그라데이션 미리보기.
- **Sean Terrill 굴절계 ABV 계산기**: 발효된 굴절계 Brix 값에 대한 정확한 3차 다항식 맥즙 보정 방정식을 적용하여 알코올 간섭 오류 없이 정확한 최종 비중(FG)과 알코올 도수(ABV)를 계산합니다.
- **Jetpack Glance 위젯 및 타이머**: 홈 화면 위젯 및 매시 레스트와 홉 투입 카운트다운이 포함된 포어그라운드 알림.
- **선택적 Pro 동기화**: 안전한 Cloud Firestore 멀티 디바이스 브루 로그 백업 및 Firebase AI Logic 사진 영수증/수질 리포트 파서.

---

## 📐 순수 Kotlin 도메인 수식

MashForge는 브루잉 계산을 위한 강력한 순수 Kotlin 도메인 모델을 내장하고 있습니다:
1. **Palmer 잔류 알칼리도**: $\text{RA} = \text{Alkalinity} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Sean Terrill 굴절계 보정**: FG와 ABV를 결정하기 위한 발효 맥즙 Brix의 3차 다항식 보정.
3. **Tinseth 홉 이용률**: $\text{Utilization} = 1.65 \times 0.000125^{\text{BoilMin}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{GravityFactor}$

---

## 🔒 개인정보 처리방침

MashForge는 엄격한 프라이버시 우선 아키텍처로 구축되었습니다. 모든 물 계산, 레시피 및 브루 로그는 기기에서 100% 오프라인으로 실행됩니다. 선택적 클라우드 동기화가 활성화된 경우 데이터는 테넌트 범위의 Firebase 계정 아래에 안전하게 저장됩니다.

전체 [Northfield Software Ltd 개인정보 처리방침](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge)을 읽어보세요.

---

## 🚀 빌드 및 테스트 명령어

```bash
# JVM 유닛 테스트 실행
./gradlew testDebugUnitTest

# FOSS 디버그 APK 어셈블
./gradlew assembleFossDebug
```
