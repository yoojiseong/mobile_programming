# 포켓몬 도감 

Jetpack Compose 기반의 포켓몬 도감 안드로이드 앱이다. 본 문서는 프로젝트 전반의 작업 기준이며, 추가기능은 `features/` 디렉토리의 개별 작업문서를 따른다.

---

## 1. 프로젝트 개요

| 항목 | 값 |
|---|---|
| 언어 | Kotlin |
| UI 프레임워크 | Jetpack Compose + Material 3 |
| 최소 SDK | 26 |
| 타겟 SDK | 36 |
| 패키지 | `com.example.pokedex` |
| 앱 이름 | 포켓몬 도감 |

본 프로젝트는 두 단계로 구현된다.

- **Phase 1** — 1세대 포켓몬 30마리 이상의 데이터를 코드 내에 정의하고, 리스트·검색·타입 필터·상세 시트를 구현한다.
- **Phase 2** — Phase 1 의 내장 데이터를 fallback 으로 유지한 채 PokéAPI 와 연동하여 무한 스크롤·온라인 상태 표시를 구현한다.

`features/` 디렉토리의 추가기능은 Phase 2 완료 후 학생이 선택하여 도입한다.

---

## 2. 핵심 의존성

```kotlin
// Compose
implementation(platform("androidx.compose:compose-bom:2024.10.00"))
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")
implementation("androidx.activity:activity-compose:1.9.3")

// Lifecycle / ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

// Image loading
implementation("io.coil-kt:coil-compose:2.7.0")

// Phase 2 — Network
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
```

플러그인: `kotlin("plugin.serialization")`.

권한: `INTERNET`, `ACCESS_NETWORK_STATE`.

---

## 3. 패키지 구조

```
com.example.pokedex/
├── MainActivity.kt
├── data/
│   ├── model/        Pokemon, PokemonType, Stats
│   ├── local/        BuiltInPokemonData
│   ├── remote/       PokeApi, dto
│   └── repository/   PokemonRepository
├── ui/
│   ├── theme/        Color, Type, Theme
│   ├── list/         PokemonListScreen, ViewModel, components
│   └── detail/       PokemonDetailSheet, components
└── util/
```

---

## 4. 데이터 모델

```kotlin
data class Pokemon(
    val id: Int,
    val name: String,             // 한국어 이름
    val types: List<PokemonType>,
    val imageUrl: String,
    val height: Double,           // m
    val weight: Double,           // kg
    val stats: Stats
)

data class Stats(
    val hp: Int, val attack: Int, val defense: Int,
    val specialAttack: Int, val specialDefense: Int, val speed: Int
) {
    val total: Int get() = hp + attack + defense + specialAttack + specialDefense + speed
}

enum class PokemonType(val koName: String, val color: Long) {
    NORMAL("노말", 0xFFA8A77A), FIRE("불꽃", 0xFFEE8130),
    WATER("물", 0xFF6390F0),    ELECTRIC("전기", 0xFFF7D02C),
    GRASS("풀", 0xFF7AC74C),    ICE("얼음", 0xFF96D9D6),
    FIGHTING("격투", 0xFFC22E28), POISON("독", 0xFFA33EA1),
    GROUND("땅", 0xFFE2BF65),   FLYING("비행", 0xFFA98FF3),
    PSYCHIC("에스퍼", 0xFFF95587), BUG("벌레", 0xFFA6B91A),
    ROCK("바위", 0xFFB6A136),   GHOST("고스트", 0xFF735797),
    DRAGON("드래곤", 0xFF6F35FC), DARK("악", 0xFF705746),
    STEEL("강철", 0xFFB7B7CE),  FAIRY("페어리", 0xFFD685AD)
}
```

---

## 5. Phase 1 — 내장 데이터 기반

### 5.1 내장 데이터

`data/local/BuiltInPokemonData.kt` 에 1세대 포켓몬 **30마리 이상** 을 `val pokemons: List<Pokemon>` 으로 정의한다.

이미지 URL 패턴:
```
https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/{id}.png
```

### 5.2 메인 화면 — `PokemonListScreen`

- `Scaffold` + `TopAppBar`("포켓몬 도감")
- 헤더 아래에 `SearchBar` (이름·번호 실시간 필터) 와 `TypeFilterRow` (`LazyRow` 칩)
- 본문은 `LazyVerticalGrid(GridCells.Adaptive(160.dp))` — 화면 폭에 따라 2~5열 자동
- 카드 구성: 번호 / 이미지(Coil `AsyncImage`) / 한국어 이름 / 타입 칩
- 카드 터치 다운 시 scale·elevation 변화 (`pointerInput` + `animateFloatAsState`)

### 5.3 상세 화면 — `PokemonDetailSheet`

- `ModalBottomSheet(skipPartiallyExpanded = true)` 사용 (슬라이드업 + 스캐림 자동)
- 큰 이미지, 이름, 번호, 타입 칩, 키·몸무게·총 능력치, 능력치 바 6종

### 5.4 능력치 바

`LinearProgressIndicator` 기반. 색상 단계:

| 값 | 색 |
|---|---|
| ≥ 130 | `Color(0xFF4CAF50)` 초록 |
| ≥ 90  | `Color(0xFF8BC34A)` 연두 |
| ≥ 60  | `Color(0xFFFFC107)` 노랑 |
| 그 외 | `Color(0xFFF44336)` 빨강 |

### 5.5 상태 관리

`PokemonListViewModel` 이 단일 `StateFlow<ListUiState>` 노출.

```kotlin
data class ListUiState(
    val all: List<Pokemon> = emptyList(),
    val query: String = "",
    val selectedType: PokemonType? = null,
    val selectedPokemon: Pokemon? = null,
    val isLoading: Boolean = false
)
```

`filtered` 는 `query`(이름·번호 contains) + `selectedType` 으로 계산한다.

### 5.6 디자인 원칙

- 다크 테마 기본. 배경은 `Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))`.
- 카드: 반투명 surface + `Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))`.
- 메인 타입 색상의 글로우(`Brush.radialGradient`, alpha 0.25) 를 카드 뒤에 은은하게.
- 타입 칩: 타입 고유 색 + 흰 글씨, `RoundedCornerShape(50)`, padding `(8.dp, 4.dp)`.
- 색상 하드코딩 금지. `MaterialTheme.colorScheme` 또는 `PokemonType.color` 를 사용한다.
- 로딩 중에는 `SkeletonCard` (회색 박스 + shimmer) 를 표시한다.

---

## 6. Phase 2 — PokéAPI 연동

### 6.1 변경 범위

- `BuiltInPokemonData` 는 **삭제하지 않고 fallback** 으로 유지한다.
- `PokemonRepository` 가 데이터 소스를 결정한다.

### 6.2 Retrofit 인터페이스

Base URL: `https://pokeapi.co/api/v2/`

```kotlin
interface PokeApi {
    @GET("pokemon")
    suspend fun getList(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): PokemonDetailResponse

    @GET("pokemon-species/{id}")
    suspend fun getSpecies(@Path("id") id: Int): SpeciesResponse
}
```

한국어 이름: `species.names.firstOrNull { it.language.name == "ko" }?.name ?: detail.name`.

### 6.3 무한 스크롤

`rememberLazyGridState()` + `snapshotFlow { layoutInfo.visibleItemsInfo.lastOrNull()?.index }` 로 마지막에서 5개 이내 도달 시 다음 20마리를 로드한다. 로딩 중에는 하단에 `SkeletonCard` 4~6개를 보인다.

### 6.4 Fallback

API 호출 실패 시 `_isOnline = false` 로 전환하고 `BuiltInPokemonData` 의 해당 페이지(`drop(offset).take(limit)`) 를 반환한다. `TopAppBar` `actions` 슬롯에 작은 점 + "온라인" / "오프라인 모드" 텍스트를 표시한다.

### 6.5 이미지 로딩

`AsyncImage` 의 `ImageRequest` 에 `crossfade(true)` 와 메모리 캐시 키를 지정한다.

---

## 7. 추가기능

학생이 선택하여 도입하는 기능이다. 각 기능은 독립 작업문서로 관리하며, 다른 추가기능 없이도 적용 가능해야 한다.

| ID | 기능 | 작업문서 |
|---|---|---|
| F-01 | 다크/라이트 모드 전환 | `features/F-01-theme-toggle.md` |
| F-02 | 카드 3D 플립 효과 | `features/F-02-card-flip.md` |
| F-03 | 포켓몬 비교 모드 | `features/F-03-compare-mode.md` |
| F-04 | 능력치 순위 정렬 | `features/F-04-stat-sorting.md` |
| F-05 | 타입 상성표 | `features/F-05-type-chart.md` |
| F-06 | 기술 목록 표시 | `features/F-06-move-list.md` |
| F-07 | 울음소리 재생 | `features/F-07-cry-playback.md` |

---

## 8. 구현 순서

1. 프로젝트 생성 + 의존성 + 빌드 확인
2. 데이터 모델 + 내장 데이터(`BuiltInPokemonData`)
3. `PokemonListViewModel` + `ListUiState`
4. `PokemonListScreen` 그리드
5. `SearchBar` + `TypeFilterRow` + 필터 로직
6. `PokemonDetailSheet` + 능력치 바
7. 디자인 마감 (글로우·테두리·스켈레톤)
8. Phase 2 — Retrofit / Repository / fallback / 무한 스크롤
9. 추가기능 — `features/` 작업문서별 진행

각 단계 완료 시 빌드와 에뮬레이터 동작을 확인한 뒤 다음 단계로 진행한다.

---

## 9. 코딩 규칙

- 모든 Composable 에 `@Composable`, 가능하면 `@Preview` 동반.
- UI 상태는 ViewModel 의 단일 `StateFlow<UiState>` 로 노출한다.
- 회전 후에도 유지되어야 하는 단순 값은 `rememberSaveable` 을 사용한다.
- 색상 하드코딩 금지 — `MaterialTheme.colorScheme` 또는 `PokemonType.color` 사용.
- 매직 넘버는 `dp` 또는 명명된 상수로 분리한다.
- 한글 주석 허용. 함수·변수명은 영문.
