package ro.sensoriulian.expirari.alerts

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import ro.sensoriulian.expirari.data.AppDatabase
import ro.sensoriulian.expirari.data.DocumentEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Motorul de alerte în cascadă:
 *  - pre-alertă la (expirare - N săptămâni), la ora aleasă
 *  - repetare la fiecare X zile (implicit 14) până la reînnoire (și după expirare, max. 1 an)
 *  - alerte fixe cu 3 zile înainte și în ziua expirării
 * Se programează mereu doar următoarea alertă per document (AlarmManager exact, permis în Doze);
 * la declanșare se reprogramează următoarea. WorkManager + BootReceiver refac totul la nevoie.
 */
object AlertScheduler {
    const val ACTION_ALERT = "ro.sensoriulian.expirari.ACTION_ALERT"
    const val ACTION_SNOOZE = "ro.sensoriulian.expirari.ACTION_SNOOZE"
    const val EXTRA_ID = "doc_id"
    private const val SNOOZE_OFFSET = 300_000
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun occurrences(doc: DocumentEntity, zone: ZoneId = ZoneId.systemDefault()): List<Long> {
        val expiry = Instant.ofEpochMilli(doc.expiryDateMillis).atZone(zone).toLocalDate()
        val time = LocalTime.of(doc.notifyHour.coerceIn(0, 23), doc.notifyMinute.coerceIn(0, 59))
        fun at(d: LocalDate): Long = d.atTime(time).atZone(zone).toInstant().toEpochMilli()

        val result = sortedSetOf<Long>()
        val start = expiry.minusWeeks(doc.leadWeeksBefore.coerceIn(1, 52).toLong())
        val step = doc.repeatIntervalDays.coerceAtLeast(1).toLong()
        val end = expiry.plusDays(365)
        var d = start
        while (!d.isAfter(end)) {
            result.add(at(d))
            d = d.plusDays(step)
        }
        result.add(at(expiry.minusDays(3)))
        result.add(at(expiry))
        return result.toList()
    }

    fun nextAfter(doc: DocumentEntity, from: Long): Long? = occurrences(doc).firstOrNull { it > from }

    fun lastAtOrBefore(doc: DocumentEntity, now: Long): Long? = occurrences(doc).lastOrNull { it <= now }

    fun schedule(context: Context, doc: DocumentEntity) {
        cancel(context, doc.id)
        if (doc.isArchived || doc.id == 0L) return
        val next = nextAfter(doc, System.currentTimeMillis() + 60_000) ?: return
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = pendingIntent(context, doc.id)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
        }
    }

    fun cancel(context: Context, id: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        am.cancel(pendingIntent(context, id))
        am.cancel(pendingIntent(context, id, SNOOZE_OFFSET))
    }

    /** „Amintește-mi mâine”: o alarmă separată mâine la ora notificării documentului. */
    fun snooze(context: Context, doc: DocumentEntity) {
        val zone = ZoneId.systemDefault()
        val time = LocalTime.of(doc.notifyHour.coerceIn(0, 23), doc.notifyMinute.coerceIn(0, 59))
        var at = LocalDate.now(zone).plusDays(1).atTime(time).atZone(zone).toInstant().toEpochMilli()
        val minAt = System.currentTimeMillis() + 3 * 3600 * 1000L
        if (at < minAt) at = minAt
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = pendingIntent(context, doc.id, SNOOZE_OFFSET)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    private fun pendingIntent(context: Context, id: Long, offset: Int = 0): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(ACTION_ALERT)
            .putExtra(EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            context,
            id.toInt() + offset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    suspend fun rescheduleAll(context: Context) {
        AppDatabase.get(context).documentDao().getActive().forEach { schedule(context, it) }
    }

    /** Trimite alertele ratate (telefon oprit, alarmă omorâtă de sistem) din ultimele 3 zile. */
    suspend fun notifyMissed(context: Context) {
        val dao = AppDatabase.get(context).documentDao()
        val now = System.currentTimeMillis()
        dao.getActive().forEach { doc ->
            val last = lastAtOrBefore(doc, now) ?: return@forEach
            val notified = doc.lastNotifiedMillis ?: 0L
            if (notified < last && now - last < 3 * DAY_MS) {
                NotificationHelper.show(context, doc)
                dao.setLastNotified(doc.id, now)
            }
        }
    }
}
