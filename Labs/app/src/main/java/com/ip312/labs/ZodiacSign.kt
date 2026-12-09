package com.ip312.labs

import androidx.annotation.DrawableRes

enum class ZodiacSign(val title: String, @DrawableRes val imageRes: Int) {

    ARIES("Овен", R.drawable.aries),
    TAURUS("Телец", R.drawable.taurus),
    GEMINI("Близнецы", R.drawable.gemini),
    CANCER("Рак", R.drawable.cancer),
    LEO("Лев", R.drawable.leo),
    VIRGO("Дева", R.drawable.virgo),
    LIBRA("Весы", R.drawable.libra),
    SCORPIO("Скорпион", R.drawable.scorpio),
    SAGITTARIUS("Стрелец", R.drawable.sagittarius),
    CAPRICORN("Козерог", R.drawable.capricorn),
    AQUARIUS("Водолей", R.drawable.aquarius),
    PISCES("Рыбы", R.drawable.pisces);

    companion object {

        fun byTitle(title: String): ZodiacSign? =
            entries.firstOrNull { it.title == title }

        fun of(day: Int, month: Int): ZodiacSign = when {
            month == 1 && day >= 20 || month == 2 && day <= 18 -> AQUARIUS
            month == 2 && day >= 19 || month == 3 && day <= 20 -> PISCES
            month == 3 && day >= 21 || month == 4 && day <= 19 -> ARIES
            month == 4 && day >= 20 || month == 5 && day <= 20 -> TAURUS
            month == 5 && day >= 21 || month == 6 && day <= 20 -> GEMINI
            month == 6 && day >= 21 || month == 7 && day <= 22 -> CANCER
            month == 7 && day >= 23 || month == 8 && day <= 22 -> LEO
            month == 8 && day >= 23 || month == 9 && day <= 22 -> VIRGO
            month == 9 && day >= 23 || month == 10 && day <= 22 -> LIBRA
            month == 10 && day >= 23 || month == 11 && day <= 21 -> SCORPIO
            month == 11 && day >= 22 || month == 12 && day <= 21 -> SAGITTARIUS
            else -> CAPRICORN
        }
    }
}
