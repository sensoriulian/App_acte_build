package ro.sensoriulian.expirari.alerts

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ro.sensoriulian.expirari.MainActivity
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.util.Dates
import ro.sensoriulian.expirari.util.LocaleHelper

object NotificationHelper {
    const val CHANNEL_ID = "expirari_alerts"

    fun createChannel(context: Context) {
        val lc = LocaleHelper.localized(context)
        val channel = NotificationChannel(
            CHANNEL_ID,
            lc.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = lc.getString(R.string.channel_desc)
            enableVibration(true)
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun show(context: Context, doc: DocumentEntity) {
        if (!canPost(context)) return
        val lc = LocaleHelper.localized(context)
        val days = Dates.daysUntil(doc.expiryDateMillis)
        val title = when {
            days < 0 -> lc.getString(R.string.notif_title_expired, doc.title)
            days == 0L -> lc.getString(R.string.notif_title_today, doc.title)
            else -> lc.resources.getQuantityString(R.plurals.notif_title_days, days.toInt(), doc.title, days.toInt())
        }
        val text = buildString {
            if (doc.subtitle.isNotBlank()) append(doc.subtitle).append(" • ")
            append(lc.getString(R.string.notif_text_expires, Dates.format(doc.expiryDateMillis)))
        }
        val big = text + "\n" + lc.getString(R.string.notif_text_hint)

        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            context, doc.id.toInt(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val renew = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_RENEW_ID, doc.id)
        }
        val renewPi = PendingIntent.getActivity(
            context, 100_000 + doc.id.toInt(), renew,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snooze = Intent(context, AlarmReceiver::class.java)
            .setAction(AlertScheduler.ACTION_SNOOZE)
            .putExtra(AlertScheduler.EXTRA_ID, doc.id)
        val snoozePi = PendingIntent.getBroadcast(
            context, 200_000 + doc.id.toInt(), snooze,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val color = when {
            days <= 14 -> 0xFFEF4444.toInt()
            days <= 45 -> 0xFFF59E0B.toInt()
            else -> 0xFF10B981.toInt()
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(big))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(color)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(0, lc.getString(R.string.renewed), renewPi)
            .addAction(0, lc.getString(R.string.snooze_tomorrow), snoozePi)
            .build()
        NotificationManagerCompat.from(context).notify(doc.id.toInt(), notification)
    }

    @SuppressLint("MissingPermission")
    fun showBackupReminder(context: Context) {
        if (!canPost(context)) return
        val lc = LocaleHelper.localized(context)
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_SETTINGS, true)
        }
        val pi = PendingIntent.getActivity(
            context, 777_777, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(lc.getString(R.string.backup_reminder_title))
            .setContentText(lc.getString(R.string.backup_reminder_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(lc.getString(R.string.backup_reminder_text)))
            .setColor(0xFF22D3EE.toInt())
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        NotificationManagerCompat.from(context).notify(777_777, n)
    }

    fun cancel(context: Context, id: Long) {
        NotificationManagerCompat.from(context).cancel(id.toInt())
    }

    fun showTest(context: Context) {
        val sample = DocumentEntity(
            id = 999_999,
            title = LocaleHelper.localized(context).getString(R.string.tpl_rca),
            subtitle = "B 123 ABC",
            category = DocumentCategory.AUTO,
            expiryDateMillis = Dates.toMillis(Dates.today().plusDays(12))
        )
        show(context, sample)
    }
}
