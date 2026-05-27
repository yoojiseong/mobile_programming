# F-03 — 포켓몬 비교 모드

| 항목 | 값 |
|---|---|
| 우선순위 | Medium |
| 예상 변경 파일 수 | 4~5 |
| 신규 의존성 | 없음 |
| 선행 조건 | Phase 1 완료 |

---

## 1. 목표

두 마리의 포켓몬을 선택하여 능력치를 나란히 비교할 수 있는 모드를 도입한다.

## 2. 인수 기준

- [ ] `TopAppBar` 우측에 "비교 모드" 토글 버튼이 있다.
- [ ] 비교 모드 OFF 상태에서는 카드 클릭이 기존대로 상세 시트를 연다.
- [ ] 비교 모드 ON 상태에서는 카드 클릭 시 비교 슬롯에 추가되며, 시트는 열리지 않는다.
- [ ] 슬롯은 최대 2개. 이미 2개가 차 있으면 새 클릭은 무시되거나 가장 오래된 슬롯을 교체한다 (택1, 본 작업은 무시).
- [ ] 선택된 카드는 금색 테두리(`Color(0xFFFBBF24)`, 3.dp) 로 강조된다.
- [ ] 같은 카드를 한 번 더 클릭하면 슬롯에서 제거된다.
- [ ] 슬롯이 2개 채워지면 화면 하단에서 비교 시트가 슬라이드업된다.
- [ ] 비교 시트에는 양쪽으로 뻗는 능력치 바, 더 높은 쪽 강조, 총합 비교, "다시 선택" 버튼이 있다.

## 3. 변경 범위

### 신규 파일
- `ui/list/components/ComparisonSheet.kt`
- `ui/list/components/MirroredStatBar.kt` — 양쪽으로 뻗는 바

### 수정 파일
- `ui/list/PokemonListViewModel.kt` — 비교 상태 추가
- `ui/list/PokemonListScreen.kt` — 헤더 토글 + 카드 클릭 분기 + `ComparisonSheet` 표시
- `ui/list/components/PokemonCard.kt` — 선택 상태 prop 추가 (테두리 강조)

## 4. 구현 가이드

### 4.1 ViewModel 상태

```kotlin
val isCompareMode: StateFlow<Boolean>
val compareSlots: StateFlow<List<Pokemon>>   // size 0..2

fun toggleCompareMode() { ... }
fun selectForCompare(p: Pokemon) {
    val current = _compareSlots.value
    _compareSlots.value = when {
        p in current -> current - p
        current.size >= 2 -> current        // 무시
        else -> current + p
    }
}
fun clearCompare() { _compareSlots.value = emptyList() }
```

비교 모드를 끄면 슬롯도 함께 비운다.

### 4.2 카드 클릭 분기

```kotlin
val onCardClick: (Pokemon) -> Unit = { p ->
    if (isCompareMode) viewModel.selectForCompare(p)
    else viewModel.openDetail(p)
}
```

### 4.3 `MirroredStatBar`

좌우 정렬을 분리한 두 개의 `LinearProgressIndicator` 를 `Row` 로 배치한다. 좌측은 RTL 처럼 오른쪽에서 왼쪽으로 차오르도록 `Modifier.scale(scaleX = -1f, scaleY = 1f)` 를 사용한다.

```
[ <======= 좌측 값  ]  스탯명  [ 우측 값 =======>  ]
                      (라벨)
```

각 스탯에서 더 큰 값 쪽 막대만 강조 색상(예: `Color(0xFFFBBF24)`)으로, 작은 쪽은 기본색으로 칠한다.

### 4.4 `ComparisonSheet`

`ModalBottomSheet` 또는 `BottomSheetScaffold` 로 구현. 슬롯이 2개일 때만 `show = true`.

구성:
- 상단: 두 포켓몬의 이미지·이름·번호
- 중간: `MirroredStatBar` 6개
- 하단: 총합 비교 한 줄(승자 강조) + "다시 선택" `TextButton`

### 4.5 카드 강조

```kotlin
val borderColor = if (isSelected) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.08f)
val borderWidth = if (isSelected) 3.dp else 1.dp
Card(
    modifier = Modifier.border(borderWidth, borderColor, RoundedCornerShape(20.dp))
)
```

## 5. 검증

1. 비교 모드 ON → 카드 1개 선택 → 금색 테두리 강조.
2. 같은 카드 재클릭 → 슬롯에서 제거되고 테두리 원복.
3. 다른 카드 선택하여 슬롯 2개 채움 → 비교 시트가 슬라이드업.
4. 비교 시트의 각 스탯에서 더 큰 값 쪽 막대가 강조됨.
5. "다시 선택" → 슬롯 초기화, 시트 닫힘.
6. 비교 모드 OFF 전환 → 슬롯·강조 자동 해제.

## 6. 비고

- 슬롯 2개가 찼을 때 새 선택을 어떻게 처리할지(무시 vs 교체)는 학생이 선택 가능하다. 본 인수 기준은 "무시" 정책을 채택한다.
- 비교 시트가 열린 상태에서 비교 모드를 OFF 하면 시트도 함께 닫혀야 한다.
