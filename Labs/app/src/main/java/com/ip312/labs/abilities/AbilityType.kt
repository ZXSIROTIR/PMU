package com.ip312.labs.abilities

enum class AbilityType(
    val id: String,
    val title: String,
    val description: String,
    val price: Int,
    val durationMs: Long
) {
    FREEZE(
        id = "freeze",
        title = "Заморозка",
        description = "Все жуки замирают на 4 секунды, но по ним можно бить",
        price = 40,
        durationMs = 4_000L
    ),

    BOMB(
        id = "bomb",
        title = "Бомба",
        description = "Нажмите на поле: жуки в радиусе взрыва уничтожаются и приносят очки",
        price = 60,
        durationMs = 0L
    ),

    SLOW(
        id = "slow",
        title = "Замедление",
        description = "На 8 секунд жуки движутся в 2,5 раза медленнее",
        price = 30,
        durationMs = 8_000L
    ),

    MULTI_STRIKE(
        id = "multi",
        title = "Мультиудар",
        description = "8 секунд бьют все пальцы сразу, радиус попадания больше",
        price = 50,
        durationMs = 8_000L
    );

    companion object {

        fun fromId(id: String): AbilityType? =
            entries.firstOrNull { it.id == id }
    }
}
