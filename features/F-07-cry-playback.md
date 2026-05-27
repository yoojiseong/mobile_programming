# F-07 — 울음소리 재생

| 항목 | 값 |
|---|---|
| 우선순위 | Low |
| 예상 변경 파일 수 | 3~4 |
| 신규 의존성 | `androidx.media3:media3-exoplayer:1.4.1` |
| 선행 조건 | Phase 1 완료 |

---

## 1. 목표

각 포켓몬의 울음소리를 상세 시트와 카드 그리드에서 재생할 수 있도록 한다. 음원은 PokéAPI 의 `cries.latest` 필드(또는 동일 패턴의 GitHub URL)에서 받아오는 OGG 파일이다.

## 2. 인수 기준

- [ ] 상세 시트에 스피커 `IconButton` 이 존재한다.
- [ ] 버튼 클릭 시 해당 포켓몬의 울음소리가 재생된다.
- [ ] 재생 중에는 아이콘이 `Icons.Filled.GraphicEq` 등으로 변경되거나 음파 애니메이션이 동반된다.
- [ ] 재생이 끝나면 아이콘이 원상태(`Icons.AutoMirrored.Filled.VolumeUp`) 로 복귀한다.
- [ ] 카드 그리드의 각 카드 우상단에도 작은 스피커 아이콘이 있어, 카드 본문 클릭(상세 열기) 과 분리되어 동작한다.
- [ ] 어떤 포켓몬의 소리가 재생 중일 때 다른 포켓몬의 스피커를 누르면, 이전 재생을 중지하고 새 소리가 재생된다.
- [ ] 네트워크 오류 시 짧은 `Snackbar` 또는 `Toast` 로 안내한다.

## 3. 변경 범위

### 신규 파일
- `audio/CryPlayer.kt` — ExoPlayer 단일 인스턴스 래퍼
- `audio/LocalCryPlayer.kt` — `CompositionLocal` 정의

### 수정 파일
- `MainActivity.kt` — `CryPlayer` 생성 및 `CompositionLocalProvider` 로 주입, `onDestroy` 에서 `release()`
- `ui/detail/PokemonDetailSheet.kt` — 스피커 버튼 추가
- `ui/list/components/PokemonCard.kt` — 우상단 작은 스피커 추가, 클릭 영역 분리

## 4. 구현 가이드

### 4.1 음원 URL

```
https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/latest/{id}.ogg
```

PokéAPI 응답에 `cries.latest` 필드가 있는 경우 그것을 우선 사용하고, 없으면 위 패턴으로 폴백한다.

### 4.2 `CryPlayer`

ExoPlayer 인스턴스를 앱 전체에서 1개만 유지한다. 새로운 재생 요청 시 이전 트랙을 중지하고 새 미디어 아이템으로 교체한다.

```kotlin
class CryPlayer(context: Context) {
    private val player = ExoPlayer.Builder(context).build()
    private val _playingId = MutableStateFlow<Int?>(null)
    val playingId: StateFlow<Int?> = _playingId.asStateFlow()

    init {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) _playingId.value = null
            }
            override fun onPlayerError(error: PlaybackException) {
                _playingId.value = null
            }
        })
    }

    fun play(id: Int, url: String) {
        player.stop()
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
        _playingId.value = id
    }

    fun release() = player.release()
}
```

### 4.3 CompositionLocal 주입

```kotlin
val LocalCryPlayer = staticCompositionLocalOf<CryPlayer> {
    error("CryPlayer not provided")
}
```

`MainActivity` 의 `setContent` 에서:

```kotlin
val cryPlayer = remember { CryPlayer(applicationContext) }
DisposableEffect(Unit) { onDispose { cryPlayer.release() } }
CompositionLocalProvider(LocalCryPlayer provides cryPlayer) {
    PokedexApp()
}
```

### 4.4 스피커 버튼 (상세 시트)

```kotlin
val cryPlayer = LocalCryPlayer.current
val playingId by cryPlayer.playingId.collectAsState()
val isPlaying = playingId == pokemon.id

IconButton(onClick = { cryPlayer.play(pokemon.id, pokemon.cryUrl()) }) {
    Icon(
        imageVector = if (isPlaying) Icons.Filled.GraphicEq
                      else Icons.AutoMirrored.Filled.VolumeUp,
        contentDescription = "울음소리 재생"
    )
}
```

`pokemon.cryUrl()` 확장 함수에 위의 URL 패턴을 구현한다.

### 4.5 카드 그리드의 작은 스피커

`PokemonCard` 의 가장 바깥 `Card` 는 본문 클릭(상세 열기)을 담당하고, 우상단 `IconButton` 은 자체 클릭 이벤트를 가진다. 클릭 이벤트 충돌은 다음과 같이 처리한다.

```kotlin
Box {
    Card(modifier = Modifier.clickable { onCardClick(pokemon) }) { ... }
    IconButton(
        onClick = { cryPlayer.play(pokemon.id, pokemon.cryUrl()) },
        modifier = Modifier.align(Alignment.TopEnd).size(32.dp)
    ) { Icon(...) }
}
```

`IconButton` 이 카드 위 별도 레이어에 있으므로 `clickable` 와 충돌하지 않는다.

### 4.6 음파 애니메이션 (선택)

재생 중 아이콘 주변에 미세한 펄스 효과를 주려면 `infiniteRepeatable` 의 `animateFloatAsState` 로 `scale` 을 1.0 ↔ 1.15 로 진동시킨다.

## 5. 검증

1. 상세 시트에서 피카츄의 스피커 버튼 → 울음소리 재생, 아이콘 변경.
2. 재생 종료 후 아이콘 원복.
3. 그리드의 다른 카드 스피커를 빠르게 누름 → 직전 소리 즉시 중지, 새 소리 재생.
4. 비행기 모드에서 시도 → `Snackbar` 또는 `Toast` 로 안내.
5. 앱 백그라운드 → 포그라운드 전환 후 재생 시도 정상 동작.
6. 앱 종료 시 ExoPlayer 가 정상 release 되어 ANR / 메모리 누수 없음 (`adb shell dumpsys media` 로 확인 가능).

## 6. 비고

- ExoPlayer 가 부담스러우면 `MediaPlayer` 로 대체 가능하다. 단 동일하게 "이전 재생 중지 → 새로 재생" 패턴을 구현해야 한다.
- 별도 오디오 권한은 필요 없다. `INTERNET` 권한만으로 충분하다.
- 재생 중 카드가 화면에서 벗어나도 소리는 끊지 않는 것이 자연스럽다 — 본 작업은 재생 도중 화면 이동을 막지 않는다.
