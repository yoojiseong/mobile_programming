# F-04 — 능력치 순위 정렬

| 항목 | 값 |
|---|---|
| 우선순위 | Low |
| 예상 변경 파일 수 | 3 |
| 신규 의존성 | 없음 |
| 선행 조건 | Phase 1 완료 (Compose 1.7+ 권장) |

---

## 1. 목표

포켓몬 리스트를 도감 번호 외에도 각 능력치 값(또는 총합) 기준으로 정렬할 수 있도록 한다. 정렬 변경 시 카드는 부드럽게 위치를 바꾼다.

## 2. 인수 기준

- [ ] `TopAppBar` 또는 헤더 영역에 정렬 드롭다운(`ExposedDropdownMenuBox`) 이 존재한다.
- [ ] 정렬 옵션은 다음 8가지: 번호순(기본), HP, 공격, 방어, 특수공격, 특수방어, 스피드, 총합.
- [ ] 능력치 정렬은 모두 내림차순(높은 값이 위).
- [ ] 능력치 정렬 시 각 카드에 정렬 기준 능력치 값이 추가 표시된다 (예: "공격: 134").
- [ ] 정렬 결과 1·2·3위 카드에는 각각 👑 / 🥈 / 🥉 가 표시된다.
- [ ] 번호순으로 돌아오면 능력치 표시와 메달이 사라진다.
- [ ] 정렬 변경 시 카드들이 위치를 바꾸는 부드러운 애니메이션이 적용된다.
- [ ] 검색 / 타입 필터와 함께 동작한다 (필터된 결과 내에서만 순위 부여).

## 3. 변경 범위

### 수정 파일
- `ui/list/PokemonListViewModel.kt` — 정렬 상태(`sortKey: SortKey`) 추가
- `ui/list/PokemonListScreen.kt` — 정렬 드롭다운 UI, `LazyVerticalGrid` 의 `items` 에 `key` 와 `Modifier.animateItem()` 적용
- `ui/list/components/PokemonCard.kt` — 정렬 기준 값 표시 영역, 메달 슬롯 추가

## 4. 구현 가이드

### 4.1 SortKey 정의

```kotlin
enum class SortKey(val label: String, val selector: (Pokemon) -> Int) {
    ID("번호순",       { it.id }),
    HP("HP순",         { it.stats.hp }),
    ATTACK("공격순",   { it.stats.attack }),
    DEFENSE("방어순",  { it.stats.defense }),
    SP_ATK("특수공격순", { it.stats.specialAttack }),
    SP_DEF("특수방어순", { it.stats.specialDefense }),
    SPEED("스피드순",  { it.stats.speed }),
    TOTAL("총합순",    { it.stats.total })
}
```

`ID` 만 오름차순, 나머지는 내림차순이다.

### 4.2 ViewModel

```kotlin
data class ListUiState(
    ...,
    val sortKey: SortKey = SortKey.ID
)

val sorted: List<Pokemon>
    get() = filtered.let { list ->
        if (sortKey == SortKey.ID) list.sortedBy { it.id }
        else list.sortedByDescending { sortKey.selector(it) }
    }
```

### 4.3 정렬 드롭다운

```kotlin
ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
    OutlinedTextField(
        readOnly = true,
        value = state.sortKey.label,
        onValueChange = {},
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        modifier = Modifier.menuAnchor()
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        SortKey.values().forEach { key ->
            DropdownMenuItem(text = { Text(key.label) }, onClick = {
                viewModel.setSortKey(key)
                expanded = false
            })
        }
    }
}
```

### 4.4 위치 애니메이션

`LazyVerticalGrid` 의 `items` 에 안정적인 `key` 와 `animateItem()` 을 적용해야 위치 전환이 부드럽다.

```kotlin
LazyVerticalGrid(...) {
    itemsIndexed(state.sorted, key = { _, p -> p.id }) { index, p ->
        PokemonCard(
            pokemon = p,
            sortKey = state.sortKey,
            rank = if (state.sortKey != SortKey.ID) index + 1 else null,
            modifier = Modifier.animateItem()
        )
    }
}
```

### 4.5 카드 표시

- 메달: `rank` 이 1·2·3 일 때 카드 좌상단에 👑 / 🥈 / 🥉 (`Text(emoji, fontSize = 20.sp)`).
- 능력치 표시: `sortKey != ID` 일 때 카드 하단에 `Text("${sortKey.label.removeSuffix("순")}: ${sortKey.selector(p)}")`.

## 5. 검증

1. "공격순" 선택 → 공격 수치 내림차순 정렬, 1위에 👑.
2. 검색어 "이상" 입력 후 "총합순" → 이상해씨/이상해풀/이상해꽃 사이에서만 순위가 매겨짐.
3. "번호순" 복귀 → 메달과 추가 능력치 표시 사라짐.
4. 정렬 변경 시 카드 위치 변경이 점프 없이 보간됨.

## 6. 비고

- `Modifier.animateItem()` 은 Compose Foundation 1.7 이상에서 사용 가능하다. 그 미만이면 `animateItemPlacement()` 로 대체한다.
- 1·2·3위 표시는 이모지 대신 아이콘으로 대체 가능하나, 본 작업에서는 이모지를 채택한다.
