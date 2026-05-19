# CardGameApp - 스파이더 솔리테어 & 프리셀

스파이더 솔리테어와 프리셀을 즐길 수 있는 Android 카드게임 앱입니다.

---

## 주요 기능

### 스파이더 솔리테어
- **3단계 난이도** — 초급(1suit) / 중급(2suit) / 고급(4suit)
- **패 뒤집기** — 스톡에서 카드를 각 열에 한 장씩 추가
- **되돌리기(Undo)** — 이전 상태로 복원
- **새 게임** — 언제든 재시작
- **기록 저장** — 난이도, 점수, 플레이 시간 저장

### 프리셀
- **8열 tableau + 4 free cell + 4 foundation** 구성
- **전 카드 오픈** — 모든 카드가 처음부터 보임
- **되돌리기(Undo)** — 이전 상태로 복원
- **새 게임** — 언제든 재시작
- **기록 저장** — 이동 횟수, 플레이 시간 저장

---

## 기술 스택

| 분야 | 내용 |
|---|---|
| 언어 | Kotlin |
| 플랫폼 | Android (minSdk 29 / targetSdk 34) |
| UI | Material Design 3, ConstraintLayout |
| 데이터 저장 | SharedPreferences + Gson (JSON 직렬화) |
| 빌드 | Gradle (Kotlin DSL) |

---

## 아키텍처

```
app/src/main/java/com/example/cardgameapp/
├── model/
│   ├── Card.kt              # 카드 모델 (suit + rank)
│   ├── Deck.kt              # 덱 생성 (1/2/4 suit 지원)
│   ├── Suit.kt              # 카드 문양 enum
│   └── record/              # 게임 기록 모델
├── spider/
│   ├── SpiderActivity.kt
│   ├── SpiderGameManager.kt # 게임 로직 (Undo, Deal, 승리 판정)
│   └── SpiderDifficulty.kt  # 난이도 enum
├── freecell/
│   ├── FreeCellActivity.kt
│   └── FreeCellGameManager.kt
└── util/
    ├── RecordStorage.kt     # SharedPreferences 기록 저장/조회
    └── DifficultySettings.kt
```

---

## 구현 상세

### Undo 구현 — Deep Copy 방식
단순 참조 복사가 아닌 각 열의 카드 리스트를 깊은 복사(`copyColumns()`)하여 스냅샷을 저장하고, Undo 시 `restoreColumns()`로 완전히 복원합니다. 카드의 앞면/뒷면 상태까지 보존됩니다.

### 난이도 시스템 — Enum 기반 덱 생성
`SpiderDifficulty` enum이 suit 수(1/2/4)를 결정하고, `Deck`이 이를 받아 104장을 동적으로 생성합니다. 하드코딩 없이 확장 가능한 구조입니다.

### 게임 기록 — JSON 직렬화
Gson을 이용해 게임 기록을 JSON으로 직렬화하여 SharedPreferences에 저장합니다. 스파이더와 프리셀의 기록 모델이 다르지만 게임 타입 필드로 분리 조회가 가능합니다.

---

## 빌드 방법

Android Studio에서 프로젝트를 열고 Run하면 됩니다.

```
minSdk: 29 (Android 10)
targetSdk: 34 (Android 14)
```
