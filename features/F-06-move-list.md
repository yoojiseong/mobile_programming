# F-06 — 기술 목록 표시

| 항목 | 값 |
|---|---|
| 우선순위 | Medium |
| 예상 변경 파일 수 | 3~4 |
| 신규 의존성 | 없음 |
| 선행 조건 | Phase 2 완료 (PokéAPI 의존) |

---

## 1. 목표

상세 시트에 해당 포켓몬이 보유한 기술 목록을 습득 방법별로 분류하여 표시한다. 데이터는 PokéAPI 의 `pokemon/{id}` 응답에 포함된 `moves` 배열에서 추출한다.

## 2. 인수 기준

- [ ] 상세 시트 하단에 "보유 기술" 섹션이 존재한다.
- [ ] 섹션 내부에 `TabRow` 가 있고 탭은 "레벨업 / 기술머신 / 기타" 3개다.
- [ ] 레벨업 탭은 습득 레벨 오름차순으로 정렬되며 각 항목에 "Lv.15" 형식의 레벨 표시가 있다.
- [ ] 기술머신 탭은 "TM" 표시와 함께 기술명을 보인다.
- [ ] 기타 탭은 그 외 (`tutor`, `egg`, `transfer` 등) 모든 학습법을 모은다.
- [ ] 기술 이름은 PokéAPI 응답의 영문 이름을 그대로 사용한다.
- [ ] 기술이 많아도 시트가 무한히 늘어나지 않는다 — 섹션 자체가 자체 스크롤된다.
- [ ] Phase 2 의 fallback 모드(오프라인) 에서는 "오프라인 모드에서는 기술 정보를 제공하지 않습니다" 안내를 보인다.

## 3. 변경 범위

### 신규 파일
- `data/model/Move.kt` — 도메인 모델
- `data/remote/dto/MoveDto.kt` — PokéAPI 응답 매핑
- `ui/detail/components/MoveListSection.kt`

### 수정 파일
- `data/remote/PokeApi.kt` — `pokemon/{id}` 응답 모델에 `moves` 필드 추가 (이미 있다면 활용)
- `data/repository/PokemonRepository.kt` — 기술 데이터를 도메인 모델로 변환
- `ui/detail/PokemonDetailSheet.kt` — `MoveListSection` 호출

## 4. 구현 가이드

### 4.1 도메인 모델

```kotlin
enum class LearnMethod(val tabLabel: String) {
    LEVEL_UP("레벨업"),
    MACHINE("기술머신"),
    OTHER("기타")
}

data class Move(
    val name: String,            // 영문, 예: "thunder-shock"
    val displayName: String,     // 표기용, 예: "Thunder Shock"
    val method: LearnMethod,
    val level: Int? = null       // 레벨업일 때만
)
```

`displayName` 변환: `name.split("-").joinToString(" ") { it.replaceFirstChar(Char::uppercase) }`.

### 4.2 PokéAPI 응답 변환

`pokemon/{id}` 응답의 각 `move` 항목에는 여러 게임 버전별 학습 정보(`version_group_details`)가 들어 있다. 같은 기술이 여러 학습법으로 등장할 수 있으므로 다음 우선순위로 단일 학습법을 결정한다.

1. `version_group_details` 중 가장 최신 게임의 항목을 선택 (또는 첫 번째 항목 사용도 허용)
2. `move_learn_method.name` 값을 매핑:
   - `level-up` → `LEVEL_UP`, `level` = `level_learned_at`
   - `machine` → `MACHINE`
   - 그 외 → `OTHER`

```kotlin
fun MoveDto.toDomain(): Move {
    val detail = version_group_details.firstOrNull() ?: return /* 빈 Move 처리 */
    val methodName = detail.move_learn_method.name
    return Move(
        name = move.name,
        displayName = move.name.toDisplayName(),
        method = when (methodName) {
            "level-up" -> LearnMethod.LEVEL_UP
            "machine"  -> LearnMethod.MACHINE
            else       -> LearnMethod.OTHER
        },
        level = detail.level_learned_at.takeIf { methodName == "level-up" && it > 0 }
    )
}
```

### 4.3 정렬

- 레벨업 탭: `sortedBy { it.level ?: Int.MAX_VALUE }`
- 기술머신 / 기타: 알파벳순 (`sortedBy { it.displayName }`)

### 4.4 UI 구조

```kotlin
@Composable
fun MoveListSection(moves: List<Move>) {
    var tab by remember { mutableIntStateOf(0) }
    val grouped = remember(moves) {
        LearnMethod.values().associateWith { m ->
            moves.filter { it.method == m }
        }
    }

    Column(Modifier.padding(top = 16.dp)) {
        Text("보유 기술", style = MaterialTheme.typography.titleMedium)
        TabRow(selectedTabIndex = tab) {
            LearnMethod.values().forEachIndexed { i, m ->
                Tab(selected = tab == i, onClick = { tab = i }) {
                    Text(m.tabLabel, modifier = Modifier.padding(12.dp))
                }
            }
        }
        LazyColumn(Modifier.heightIn(max = 320.dp)) {
            items(grouped[LearnMethod.values()[tab]].orEmpty(), key = { it.name }) {
                MoveRow(it)
            }
        }
    }
}
```

### 4.5 `MoveRow`

```
[Lv.15]   Thunder Shock
[TM]      Thunderbolt
          Volt Tackle             ← 기타
```

`Row` 좌측에 고정 폭(56.dp) 라벨, 우측에 기술명. 라벨은 `Surface(shape = RoundedCornerShape(50), color = ...)` 로 작은 칩 스타일.

## 5. 검증

1. 피카츄 상세 → 레벨업 탭에 "Lv.X Thunder Shock" 같은 항목들이 레벨 순으로 표시.
2. 탭 전환 시 리스트가 즉시 갱신.
3. 기술이 100개 이상인 포켓몬도 시트 전체가 늘어나지 않고 섹션만 스크롤됨.
4. 비행기 모드에서 진입 → 안내 문구 표시.

## 6. 비고

- PokéAPI 의 `moves` 배열은 한 포켓몬당 100개를 넘는 경우가 흔하므로, 상세 데이터를 추가로 호출하지 않는다(이름·학습법·레벨만으로 충분).
- 기술 한국어 번역은 별도 API 호출(기술별 species 호출)이 필요하여 비용이 크므로 본 작업에서는 영문을 사용한다.
