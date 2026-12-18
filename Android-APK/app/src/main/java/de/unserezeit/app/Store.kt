package de.unserezeit.app

import android.content.Context
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

object Store {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("unsere_zeit", Context.MODE_PRIVATE)

    fun start(ctx: Context): LocalDateTime {
        val p = prefs(ctx)
        if (!p.contains("start")) {
            val now = LocalDateTime.now().withSecond(0).withNano(0)
            setStart(ctx, now)
            return now
        }
        val ms = p.getLong("start", System.currentTimeMillis())
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault())
    }

    fun setStart(ctx: Context, dt: LocalDateTime) {
        val ms = dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        prefs(ctx).edit().putLong("start", ms).apply()
    }

    fun blur(ctx: Context) = prefs(ctx).getInt("blur", 0)
    fun dim(ctx: Context) = prefs(ctx).getInt("dim", 25)
    fun sat(ctx: Context) = prefs(ctx).getInt("sat", 100)
    fun setBlur(ctx: Context, v: Int) = prefs(ctx).edit().putInt("blur", v).apply()
    fun setDim(ctx: Context, v: Int) = prefs(ctx).edit().putInt("dim", v).apply()
    fun setSat(ctx: Context, v: Int) = prefs(ctx).edit().putInt("sat", v).apply()
}
