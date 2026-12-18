package de.unserezeit.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews

class LoveWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        updateAll(context)
        schedule(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TICK) {
            updateAll(context)
            schedule(context)
        }
    }

    override fun onEnabled(context: Context) {
        schedule(context)
    }

    override fun onDisabled(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(tickIntent(context))
    }

    companion object {
        const val ACTION_TICK = "de.unserezeit.app.TICK"

        private fun tickIntent(ctx: Context): PendingIntent {
            val i = Intent(ctx, LoveWidget::class.java).setAction(ACTION_TICK)
            return PendingIntent.getBroadcast(
                ctx, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun hasWidgets(ctx: Context): Boolean {
            val mgr = AppWidgetManager.getInstance(ctx)
            return mgr.getAppWidgetIds(ComponentName(ctx, LoveWidget::class.java)).isNotEmpty()
        }

        /** Nächstes Update zur vollen Minute. */
        fun schedule(ctx: Context) {
            if (!hasWidgets(ctx)) return
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val next = (System.currentTimeMillis() / 60000 + 1) * 60000
            am.setAndAllowWhileIdle(AlarmManager.RTC, next, tickIntent(ctx))
        }

        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, LoveWidget::class.java))
            if (ids.isEmpty()) return

            val start = Store.start(ctx)
            val now = Calc.clampNow(start)
            val p = Calc.parts(start, now)
            val totalMs = Calc.totalSeconds(start, now) * 1000L

            val v = RemoteViews(ctx.packageName, R.layout.widget)
            v.setImageViewBitmap(R.id.w_bg, Bg.forWidget(ctx))
            v.setTextViewText(R.id.w_line1, Calc.yearMonthWeekDay(p))
            v.setTextViewText(R.id.w_line2, Calc.hourMinute(p))
            // Live-Sekunden: Chronometer zählt Std:Min:Sek der gesamten Zeit selbst hoch
            v.setChronometer(R.id.w_chrono, SystemClock.elapsedRealtime() - totalMs, null, true)

            val open = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            v.setOnClickPendingIntent(R.id.w_root, open)
            mgr.updateAppWidget(ids, v)
        }
    }
}
