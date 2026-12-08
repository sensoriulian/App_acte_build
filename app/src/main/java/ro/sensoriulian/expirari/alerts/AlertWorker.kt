package ro.sensoriulian.expirari.alerts

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ro.sensoriulian.expirari.data.AppDatabase
import ro.sensoriulian.expirari.data.PhotoStore
import ro.sensoriulian.expirari.data.Prefs
import java.util.concurrent.TimeUnit

/** Plasă de siguranță: reprogramează alarmele și livrează alertele ratate. */
class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        AlertScheduler.rescheduleAll(applicationContext)
        AlertScheduler.notifyMissed(applicationContext)
        checkBackupReminder()
        runCatching { PhotoStore.cleanup(applicationContext) }
        return Result.success()
    }

    /** Dacă n-ai făcut backup de 30 de zile (și nu e setat cel automat), trimite un memento lunar. */
    private suspend fun checkBackupReminder() {
        val c = applicationContext
        val now = System.currentTimeMillis()
        val month = 30L * 24 * 3600 * 1000
        val hasDocs = AppDatabase.get(c).documentDao().getActive().isNotEmpty()
        if (!hasDocs) return
        if (Prefs.autoBackupUri(c) != null && now - Prefs.lastBackup(c) < 10L * 24 * 3600 * 1000) return
        if (now - Prefs.lastBackup(c) > month && now - Prefs.lastBackupReminder(c) > month) {
            NotificationHelper.showBackupReminder(c)
            Prefs.setLastBackupReminder(c, now)
        }
    }

    companion object {
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<AlertWorker>(6, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "expirari_periodic",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun runNow(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "expirari_now",
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<AlertWorker>().build()
            )
        }
    }
}
