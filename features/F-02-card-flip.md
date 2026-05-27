# F-02 — 카드 3D 플립 효과

| 항목 | 값 |
|---|---|
| 우선순위 | Low |
| 예상 변경 파일 수 | 2~3 |
| 신규 의존성 | 없음 |
| 선행 조건 | Phase 1 완료 |

---

## 1. 목표

상세 정보를 `ModalBottomSheet` 대신 카드 자체의 Y축 회전 애니메이션으로 표현한다. 카드 클릭 시 앞면(이미지·이름·타입)에서 뒷면(능력치·키·몸무게)으로 3D 플립된다.

## 2. 인수 기준

- [ ] 그리드의 카드를 클릭하면 해당 카드가 Y축 기준으로 180° 회전한다.
- [ ] 회전 중간 단계(0~90°, 90°~180°)에 따라 앞면/뒷면이 자연스럽게 전환된다.
- [ ] 뒷면의 텍스트가 좌우 반전되지 않는다.
- [ ] 뒷면 상태에서 다시 클릭하면 앞면으로 복귀한다.
- [ ] 다른 카드를 클릭하면 그 카드만 뒤집히고 이전 카드는 자동으로 앞면으로 돌아온다.
- [ ] 회전 애니메이션이 600ms 내외로 부드럽게 진행된다.

## 3. 변경 범위

### 신규 파일
- `ui/list/components/FlippablePokemonCard.kt`

### 수정 파일
- `ui/list/PokemonListScreen.kt` — 기존 `PokemonCard` 호출을 `FlippablePokemonCard` 로 교체. `selectedPokemon` 기반의 `ModalBottomSheet` 호출을 제거 또는 비활성.
- `ui/list/PokemonListViewModel.kt` — 어떤 카드가 뒤집혀 있는지 단일 상태로 관리(`flippedId: Int?`).

## 4. 구현 가이드

### 4.1 회전 상태

```kotlin
val rotation by animateFloatAsState(
    targetValue = if (isFlipped) 180f else 0f,
    animationSpec = tween(durationMillis = 600),
    label = "card-flip"
)
```

### 4.2 graphicsLayer 설정

```kotlin
Modifier.graphicsLayer {
    rotationY = rotation
    cameraDistance = 12f * density   // 충분히 크게 — 작으면 왜곡됨
}
```

### 4.3 앞면/뒷면 분기

회전각이 90° 를 넘기면 뒷면이 보이는 시점이다. 이때 뒷면 컴포저블 내부에서 한 번 더 `rotationY = 180f` 를 적용해야 텍스트가 정상으로 보인다.

```kotlin
if (rotation <= 90f) {
    CardFront(pokemon)
} else {
    Box(Modifier.graphicsLayer { rotationY = 180f }) {
        CardBack(pokemon)
    }
}
```

### 4.4 단일 플립 보장

ViewModel 에 `flippedId: Int?` 를 두고, 카드 클릭 시 `flippedId = if (flippedId == p.id) null else p.id` 로 토글한다. 각 카드는 `isFlipped = (flippedId == p.id)` 를 prop 으로 받는다.

### 4.5 뒷면 레이아웃 (`CardBack`)

- 상단에 작은 이름 + 번호
- 능력치 바 6종 (`StatBar` 재사용)
- 하단에 키 / 몸무게 / 총합

## 5. 검증

1. 카드 클릭 → 600ms 내외 회전, 뒷면 텍스트가 정상 방향으로 보임.
2. 다른 카드 클릭 → 직전 카드가 자동으로 앞면 복귀.
3. 회전 중 다시 클릭해도 깨지지 않음(애니메이션 재시작).
4. 어두운 그라데이션 배경 위에서 카드 깊이감(`cameraDistance`) 이 자연스러움.
5. 그리드 스크롤 중 회전 상태가 유지됨 — Compose `key` 사용 확인.

## 6. 비고

- 본 기능을 도입하면 `ModalBottomSheet` 와 충돌할 수 있다. 두 기능의 동시 운용을 원할 경우, 헤더 토글로 "플립 모드"를 별도 ON/OFF 하도록 확장한다.
- `cameraDistance` 가 작으면 회전이 지나치게 평면적으로 보인다 — `12f * density` 이상을 권장한다.
