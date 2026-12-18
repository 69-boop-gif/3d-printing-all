package de.unserezeit.app

import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

object Calc {
    data class Parts(
        val years: Long, val months: Long, val weeks: Long, val days: Long,
        val hours: Long, val minutes: Long, val seconds: Long
    )

    /** Liefert "jetzt", aber nie vor dem Startzeitpunkt. */
    fun clampNow(start: LocalDateTime): LocalDateTime {
        val n = LocalDateTime.now()
        return if (n.isBefore(start)) start else n
    }

    fun parts(s: LocalDateTime, now: LocalDateTime): Parts {
        val y = ChronoUnit.YEARS.between(s, now)
        val s1 = s.plusYears(y)
        val m = ChronoUnit.MONTHS.between(s1, now)
        val s2 = s1.plusMonths(m)
        val d = ChronoUnit.DAYS.between(s2, now)
        val s3 = s2.plusDays(d)
        val rem = Duration.between(s3, now).seconds
        return Parts(y, m, d / 7, d % 7, rem / 3600, (rem % 3600) / 60, rem % 60)
    }

    fun totalSeconds(s: LocalDateTime, now: LocalDateTime): Long = Duration.between(s, now).seconds

    private fun u(v: Long, one: String, many: String) = "$v ${if (v == 1L) one else many}"

    /** Jahre und Monate werden nur gezeigt, wenn es sie gibt. */
    fun yearMonthWeekDay(p: Parts): String {
        val l = mutableListOf<String>()
        if (p.years > 0) l.add(u(p.years, "Jahr", "Jahre"))
        if (p.months > 0) l.add(u(p.months, "Monat", "Monate"))
        l.add(u(p.weeks, "Woche", "Wochen"))
        l.add(u(p.days, "Tag", "Tage"))
        return l.joinToString(" · ")
    }

    fun hourMinute(p: Parts) = "${p.hours} Std · ${p.minutes} Min"

    fun allLines(p: Parts): List<String> {
        val l = mutableListOf<String>()
        if (p.years > 0) l.add(u(p.years, "Jahr", "Jahre"))
        if (p.months > 0) l.add(u(p.months, "Monat", "Monate"))
        l.add(u(p.weeks, "Woche", "Wochen"))
        l.add(u(p.days, "Tag", "Tage"))
        l.add(u(p.hours, "Stunde", "Stunden"))
        l.add(u(p.minutes, "Minute", "Minuten"))
        l.add(u(p.seconds, "Sekunde", "Sekunden"))
        return l
    }
}
