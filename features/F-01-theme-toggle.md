# F-01 — 다크/라이트 모드 전환

| 항목 | 값 |
|---|---|
| 우선순위 | Medium |
| 예상 변경 파일 수 | 4~5 |
| 신규 의존성 | `androidx.datastore:datastore-preferences:1.1.1` |
| 선행 조건 | Phase 1 완료 |

---

## 1. 목표

사용자가 앱 내에서 다크 테마와 라이트 테마를 즉시 전환할 수 있고, 선택한 테마가 앱을 종료한 뒤에도 유지되도록 한다.

## 2. 인수 기준 (Acceptance Criteria)

- [ ] `TopAppBar` 우측에 테마 토글 아이콘 버튼이 존재한다 (`LightMode` ↔ `DarkMode`).
- [ ] 토글 시 화면 전반의 배경, 카드, 텍스트 색상이 부드럽게 보간되며 전환된다.
- [ ] 라이트 모드에서 배경은 밝은 그라데이션, 카드 배경은 흰색, 텍스트는 어두운 색이다.
- [ ] 앱을 강제 종료한 뒤 재실행해도 직전 모드가 유지된다.
- [ ] 시스템 다크모드 설정과 무관하게 사용자 선택이 우선된다.

## 3. 변경 범위

### 신규 파일
- `data/local/ThemeDataStore.kt` — DataStore Preferences 래퍼

### 수정 파일
- `ui/theme/Color.kt` — 라이트 팔레트 추가
- `ui/theme/Theme.kt` — `darkColorScheme` / `lightColorScheme` 분기, 배경 그라데이션 분기
- `ui/list/PokemonListScreen.kt` — `TopAppBar.actions` 에 토글 버튼 추가
- `MainActivity.kt` (또는 `PokedexApp`) — DataStore 값 수집 후 `PokedexTheme(darkTheme = ...)` 에 주입

## 4. 구현 가이드

### 4.1 DataStore 키

```kotlin
private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")
private val THEME_KEY = booleanPreferencesKey("is_dark")

class ThemeDataStore(private val context: Context) {
    val isDark: Flow<Boolean> = context.themeDataStore.data
        .map { it[THEME_KEY] ?: true }   // 기본값: 다크

    suspend fun setDark(value: Boolean) {
        context.themeDataStore.edit { it[THEME_KEY] = value }
    }
}
```

### 4.2 라이트 팔레트 가이드

- 배경 그라데이션: `Color(0xFFF1F5F9)` → `Color(0xFFE2E8F0)`
- 카드 배경: `Color.White`
- 카드 테두리: `Color.Black.copy(alpha = 0.06f)`
- 본문 텍스트: `Color(0xFF0F172A)`

### 4.3 색상 보간

배경·카드·텍스트 등 주요 색상을 `animateColorAsState(targetValue = ..., animationSpec = tween(400))` 로 감싸서 즉각적인 색상 점프가 일어나지 않게 한다.

### 4.4 토글 버튼

```kotlin
IconButton(onClick = { viewModel.toggleTheme() }) {
    Icon(
        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
        contentDescription = if (isDark) "라이트 모드로 전환" else "다크 모드로 전환"
    )
}
```

## 5. 검증

1. 다크 모드에서 토글 → 라이트 팔레트로 부드럽게 전환됨을 시각 확인.
2. 라이트 모드 상태에서 앱을 시스템에서 강제 종료한 뒤 재실행 → 라이트 모드로 시작.
3. 시스템 설정의 다크모드를 변경 → 사용자 선택이 그대로 유지.
4. 카드, 타입 칩, 검색창, 시트 모두 두 테마에서 가독성 OK.

## 6. 비고

- 시스템 모드 추종 옵션(System / Light / Dark 3단)을 도입할 경우 Boolean 대신 enum 으로 확장한다. 본 작업에서는 단순 토글로 한정한다.
