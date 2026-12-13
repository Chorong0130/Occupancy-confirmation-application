<div align="center">

# 📺 Occupancy confirmation application

**연구실 구성원의 지금 상태를 한 화면에 보여 주는 Android 키오스크 앱**

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-34A853?style=flat-square&logo=android&logoColor=white)
![ConstraintLayout](https://img.shields.io/badge/ConstraintLayout-757575?style=flat-square&logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-3DA639?style=flat-square&logo=opensourceinitiative&logoColor=white)

</div>

> 연구실 구성원의 **지금 상태를 한 화면에 보여 주는** Android 키오스크 앱입니다.
> 문 앞 태블릿에 띄워 두면 "지금 재실인지, 회의 중인지, 외출 중인지"를 묻지 않고 바로 알 수 있습니다.

---

## ✨ 주요 기능

| | 기능 | 내용 |
|---|---|---|
| 👆 | **아바타 탭으로 상태 전환** | 구성원 6명의 아바타를 누르면 상태가 순환합니다 |
| 🎞️ | **상태별 애니메이션** | 상태가 바뀔 때마다 해당 아바타에 애니메이션이 재생됩니다 |
| 🌈 | **RGB 색상 순환** | 하단 안내 문구에 RGB 색상 순환 효과 (화면이 백그라운드면 자동 중지) |
| 💾 | **상태 유지** | 화면을 돌리거나 Activity가 재생성돼도 구성원별 상태가 그대로 유지됩니다 |
| ♿ | **접근성** | 아바타·버튼에 구성원 이름을 contentDescription 으로 넣어 화면 낭독기가 누구 자리인지 읽어 줍니다 |
| 🖥️ | **키오스크 화면 설정** | 전체 화면, 화면 자동 꺼짐 방지, 잠금 화면 위 표시 |

## 🔄 상태 순환

```mermaid
%%{init: {"flowchart": {"wrappingWidth": 360}} }%%
flowchart TD
    A["재실"] --> B["회의"] --> C["강의"] --> D["교내"] --> E["교외"] --> F["퇴근"]
    F -->|"다시"| A
    E -->|"구성원 2명"| R["연구실"] --> F
```

`재실 → 회의 → 강의 → 교내 → 교외 → 퇴근 → 재실` 순으로 돌며, 구성원 2명은 「연구실」 단계가 하나 더 있습니다.

## 🖼️ 화면 구성

- 중앙: 구성원 아바타 6개 (픽셀아트 캐릭터) + 각자의 상태 문구
- 배경: 픽셀아트로 그린 연구실 평면도
- 조작: 아바타 이미지를 누를 때마다 그 사람의 상태가 다음 단계로 바뀝니다

## 🗂 프로젝트 구조

```
app/src/main/java/com/example/myapplication/MainActivity.java   화면 구성 · 상태 전환
app/src/main/res/
├── layout/activity_main.xml     아바타 6개 · 상태 문구 6개 배치
├── drawable/                    픽셀아트 아바타와 배경
└── anim/                        구성원별 이동 애니메이션 (재실 / 강의 상태에서 재생)
```

- 상태 전환은 `MainActivity`가 구성원별 상태 인덱스 배열(`memberStates`)을 들고, 클릭 한 번에 공통 메서드가 다음 인덱스로 넘기는 방식입니다. 1~4번 구성원은 6단계, 5·6번은 「연구실」이 하나 더 붙은 7단계입니다.
- 상태 인덱스는 `onSaveInstanceState`로 저장되어 화면 회전에도 유지되고, 문구·구성원 이름은 `res/values/strings.xml`에 모아 두었습니다.
- 문구 색상 순환은 17ms 간격 `Timer`가 RGB 값을 누적해 적용하며, `onStart`에서 시작하고 `onStop`에서 정리해 화면이 꺼져 있을 때는 돌지 않습니다.

## ▶️ 실행 방법

```bash
git clone https://github.com/Chorong0130/Occupancy-confirmation-application.git
```

Android Studio에서 폴더를 열고 실행하면 됩니다. `compileSdk 34`, `minSdk 24`, `targetSdk 34`.

> 화면을 계속 켜 두는 플래그가 켜져 있어, 태블릿에 설치해 상시 표시하는 용도로 쓰기 좋습니다.

## 🧱 기술 스택

`Java` · `Android` (AppCompat, Material, ConstraintLayout) · `Animation` · `Timer`

## 📄 라이선스

MIT © 2024–2026 윤수인 (Chorong0130)
