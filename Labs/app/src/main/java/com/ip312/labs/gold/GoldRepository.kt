package com.ip312.labs.gold

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class GoldRepository(
    private val api: CbrApi,
    context: Context
) {

    private val prefs = context.applicationContext
        .getSharedPreferences("gold_rate", Context.MODE_PRIVATE)

    fun cached(): GoldRate? {
        val rate = prefs.getString(KEY_RATE, null)?.toDoubleOrNull()
        val date = prefs.getString(KEY_DATE, null)

        return if (rate != null && date != null) GoldRate(rate, date) else null
    }

    suspend fun refresh(): GoldRate? = withContext(Dispatchers.IO) {
        try {
            val (from, to) = requestRange()

            val rate = api.getMetals(from, to).use {
                CbrXmlParser.parseGold(it.byteStream())
            }

            if (rate != null) {
                prefs.edit()
                    .putString(KEY_RATE, rate.rubPerGram.toString())
                    .putString(KEY_DATE, rate.date)
                    .apply()
            }

            rate
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Не удалось загрузить курс золота", e)
            null
        }
    }

    private fun requestRange(): Pair<String, String> {
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Europe/Moscow")
        }

        val now = System.currentTimeMillis()

        return Pair(
            format.format(Date(now - 14 * DAY_MS)),
            format.format(Date(now))
        )
    }

    private companion object {
        const val TAG = "GoldRepository"
        const val KEY_RATE = "rate"
        const val KEY_DATE = "date"
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
