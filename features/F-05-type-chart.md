# F-05 — 타입 상성표

| 항목 | 값 |
|---|---|
| 우선순위 | Medium |
| 예상 변경 파일 수 | 4 |
| 신규 의존성 | 없음 |
| 선행 조건 | Phase 1 완료 |

---

## 1. 목표

18종 타입 간의 데미지 배율을 한눈에 볼 수 있는 매트릭스 화면을 제공하고, 상세 시트에서도 해당 포켓몬 타입의 약점·저항 요약을 보인다.

## 2. 인수 기준

- [ ] `TopAppBar` 우측에 "타입 상성표" 진입 버튼이 있다.
- [ ] 진입 시 풀스크린 다이얼로그 또는 별도 화면으로 18×18 매트릭스가 표시된다.
- [ ] 행 = 공격 타입, 열 = 방어 타입.
- [ ] 셀 색상 규칙:
  - 2배: `Color(0xFF22C55E)` (초록)
  - 1배: 투명 또는 회색
  - 0.5배: `Color(0xFFEF4444)` (빨강)
  - 0배: `Color(0xFF111827)` + 셀 안에 "×"
- [ ] 타입 라벨은 한국어이며 각 타입 고유색 배경 칩으로 표시한다.
- [ ] 화면이 좁아 매트릭스가 잘리는 경우 가로 스크롤이 가능하다.
- [ ] 행 또는 열 라벨을 탭하면 해당 행과 열 전체가 하이라이트된다(다른 셀은 alpha 감소).
- [ ] 상세 시트에 해당 포켓몬 타입의 약점(2배 받는 타입) / 저항(0.5배 또는 0배 받는 타입) 요약이 표시된다.

## 3. 변경 범위

### 신규 파일
- `data/local/TypeChart.kt` — 상수 데이터
- `ui/typechart/TypeChartScreen.kt` — 매트릭스 화면
- `ui/typechart/components/TypeChartCell.kt`

### 수정 파일
- `ui/list/PokemonListScreen.kt` — 헤더 진입 버튼
- `ui/detail/PokemonDetailSheet.kt` — 약점/저항 요약 섹션 추가
- `MainActivity.kt` 또는 Navigation — 화면 전환 라우팅

## 4. 구현 가이드

### 4.1 데이터 정의

```kotlin
// 1배는 생략 가능. Map 에 없으면 1배로 간주.
val typeChart: Map<PokemonType, Map<PokemonType, Float>> = mapOf(
    FIRE to mapOf(
        GRASS to 2f, BUG to 2f, ICE to 2f, STEEL to 2f,
        FIRE to 0.5f, WATER to 0.5f, ROCK to 0.5f, DRAGON to 0.5f
    ),
    WATER to mapOf(
        FIRE to 2f, GROUND to 2f, ROCK to 2f,
        WATER to 0.5f, GRASS to 0.5f, DRAGON to 0.5f
    ),
    // ... 18종 모두
)

fun multiplier(attack: PokemonType, defense: PokemonType): Float =
    typeChart[attack]?.get(defense) ?: 1f
```

### 4.2 매트릭스 레이아웃

`Column` 안에 헤더 행(가로 스크롤 동기) + 본문 행들을 배치한다. 가장 단순한 구현은 전체를 `Box(Modifier.horizontalScroll(...))` 로 감싸는 것이다.

```
        [방어 타입 헤더 18개]
[공격]  [셀 18개]
[공격]  [셀 18개]
...
```

좌상단 모서리(2칸 × 2칸 영역)는 비워둔다.

### 4.3 셀 색상

```kotlin
fun cellColor(mult: Float): Color = when (mult) {
    0f -> Color(0xFF111827)
    0.5f -> Color(0xFFEF4444)
    2f -> Color(0xFF22C55E)
    else -> Color.Transparent
}
```

0배 셀에는 "×" 텍스트를 흰색으로 중앙 배치.

### 4.4 행/열 하이라이트

ViewModel 또는 `rememberSaveable` 로 `selectedAttack: PokemonType?` 와 `selectedDefense: PokemonType?` 을 관리. 선택된 행/열 외 셀은 `Modifier.alpha(0.3f)`.

라벨 탭 동작:
- 행 라벨 탭 → `selectedAttack = type`
- 열 라벨 탭 → `selectedDefense = type`
- 동일 라벨 재탭 → 해제

### 4.5 상세 시트의 약점·저항 요약

상세 시트 하단에 다음 섹션을 추가한다.

```kotlin
@Composable
fun WeaknessSummary(types: List<PokemonType>) {
    // 포켓몬이 두 타입을 갖는 경우, 받는 데미지 배율은 두 타입의 곱
    val received: Map<PokemonType, Float> = PokemonType.values().associateWith { atk ->
        types.fold(1f) { acc, def -> acc * multiplier(atk, def) }
    }
    val weakness = received.filter { it.value > 1f }.keys
    val resistance = received.filter { it.value < 1f && it.value > 0f }.keys
    val immunity = received.filter { it.value == 0f }.keys
    // 각 그룹을 칩 행으로 렌더링
}
```

## 5. 검증

1. 헤더의 상성표 버튼 → 18×18 매트릭스 표시.
2. 좁은 화면에서 가로 스크롤로 모든 열 접근 가능.
3. "불꽃" 행 라벨 탭 → 불꽃 행과 열만 진하게 표시, 나머지 흐려짐.
4. 0배 셀에 "×" 표시 (예: 노말 → 고스트 = 0).
5. 피카츄 상세 시트에서 약점에 "땅" 이 포함됨.
6. 두 타입 포켓몬(예: 이상해씨 = 풀/독)의 약점이 곱 연산으로 정확히 계산됨 (예: 비행 2 × 1 = 2배, 에스퍼 1 × 2 = 2배).

## 6. 비고

- 본 작업은 6세대 이후의 페어리 타입을 포함한 표준 상성표를 사용한다.
- 매트릭스를 비트맵으로 캐싱하면 성능이 개선되지만, 18×18 정도면 일반 Compose 렌더링으로도 충분하다.
- 라벨 탭 대신 호버로 하이라이트하는 방식은 모바일에 적합하지 않으므로 채택하지 않는다.
