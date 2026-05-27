package com.example.pokedex.data.local

import com.example.pokedex.data.model.*

object BuiltInPokemonData {
    val pokemons = listOf(
        Pokemon(1, "이상해씨", listOf(PokemonType.GRASS, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png", 0.7, 6.9, Stats(45, 49, 49, 65, 65, 45)),
        Pokemon(2, "이상해풀", listOf(PokemonType.GRASS, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/2.png", 1.0, 13.0, Stats(60, 62, 63, 80, 80, 60)),
        Pokemon(3, "이상해꽃", listOf(PokemonType.GRASS, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/3.png", 2.0, 100.0, Stats(80, 82, 83, 100, 100, 80)),
        Pokemon(4, "파이리", listOf(PokemonType.FIRE), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/4.png", 0.6, 8.5, Stats(39, 52, 43, 60, 50, 65)),
        Pokemon(5, "리자드", listOf(PokemonType.FIRE), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/5.png", 1.1, 19.0, Stats(58, 64, 58, 80, 65, 80)),
        Pokemon(6, "리자몽", listOf(PokemonType.FIRE, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/6.png", 1.7, 90.5, Stats(78, 84, 78, 109, 85, 100)),
        Pokemon(7, "꼬부기", listOf(PokemonType.WATER), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/7.png", 0.5, 9.0, Stats(44, 48, 65, 50, 64, 43)),
        Pokemon(8, "어니부기", listOf(PokemonType.WATER), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/8.png", 1.0, 22.5, Stats(59, 63, 80, 65, 80, 58)),
        Pokemon(9, "거북왕", listOf(PokemonType.WATER), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/9.png", 1.6, 85.5, Stats(79, 83, 100, 85, 105, 78)),
        Pokemon(10, "캐터피", listOf(PokemonType.BUG), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/10.png", 0.3, 2.9, Stats(45, 30, 35, 20, 20, 45)),
        Pokemon(11, "단데기", listOf(PokemonType.BUG), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/11.png", 0.7, 9.9, Stats(50, 20, 55, 25, 25, 30)),
        Pokemon(12, "버터플", listOf(PokemonType.BUG, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/12.png", 1.1, 32.0, Stats(60, 45, 50, 90, 80, 70)),
        Pokemon(13, "뿔충이", listOf(PokemonType.BUG, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/13.png", 0.3, 3.2, Stats(40, 35, 30, 20, 20, 50)),
        Pokemon(14, "딱충이", listOf(PokemonType.BUG, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/14.png", 0.6, 10.0, Stats(45, 25, 50, 25, 25, 35)),
        Pokemon(15, "독침붕", listOf(PokemonType.BUG, PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/15.png", 1.0, 29.5, Stats(65, 90, 40, 45, 80, 75)),
        Pokemon(16, "구구", listOf(PokemonType.NORMAL, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/16.png", 0.3, 1.8, Stats(40, 45, 40, 35, 35, 56)),
        Pokemon(17, "피죤", listOf(PokemonType.NORMAL, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/17.png", 1.1, 30.0, Stats(63, 60, 55, 50, 50, 71)),
        Pokemon(18, "피죤투", listOf(PokemonType.NORMAL, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/18.png", 1.5, 39.5, Stats(83, 80, 75, 70, 70, 101)),
        Pokemon(19, "꼬렛", listOf(PokemonType.NORMAL), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/19.png", 0.3, 3.5, Stats(30, 56, 35, 25, 35, 72)),
        Pokemon(20, "레트라", listOf(PokemonType.NORMAL), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/20.png", 0.7, 18.5, Stats(55, 81, 60, 50, 70, 97)),
        Pokemon(21, "깨비참", listOf(PokemonType.NORMAL, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/21.png", 0.3, 2.0, Stats(40, 60, 30, 31, 31, 70)),
        Pokemon(22, "깨비드릴조", listOf(PokemonType.NORMAL, PokemonType.FLYING), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/22.png", 1.2, 38.0, Stats(65, 90, 65, 61, 61, 100)),
        Pokemon(23, "아보", listOf(PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/23.png", 2.0, 6.9, Stats(35, 60, 44, 40, 54, 55)),
        Pokemon(24, "아보크", listOf(PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/24.png", 3.5, 65.0, Stats(60, 95, 69, 65, 79, 80)),
        Pokemon(25, "피카츄", listOf(PokemonType.ELECTRIC), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png", 0.4, 6.0, Stats(35, 55, 40, 50, 50, 90)),
        Pokemon(26, "라이츄", listOf(PokemonType.ELECTRIC), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/26.png", 0.8, 30.0, Stats(60, 90, 55, 90, 80, 110)),
        Pokemon(27, "모래두지", listOf(PokemonType.GROUND), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/27.png", 0.6, 12.0, Stats(50, 75, 85, 20, 30, 40)),
        Pokemon(28, "고지", listOf(PokemonType.GROUND), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/28.png", 1.0, 29.5, Stats(75, 100, 110, 45, 55, 65)),
        Pokemon(29, "니드런♀", listOf(PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/29.png", 0.4, 7.0, Stats(55, 47, 52, 40, 40, 41)),
        Pokemon(30, "니드리나", listOf(PokemonType.POISON), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/30.png", 0.8, 20.0, Stats(70, 62, 67, 55, 55, 56)),
        Pokemon(31, "니드퀸", listOf(PokemonType.POISON, PokemonType.GROUND), "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/31.png", 1.3, 60.0, Stats(90, 92, 87, 75, 85, 76))
    )
}
