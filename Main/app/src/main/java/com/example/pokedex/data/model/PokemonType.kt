package com.example.pokedex.data.model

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
