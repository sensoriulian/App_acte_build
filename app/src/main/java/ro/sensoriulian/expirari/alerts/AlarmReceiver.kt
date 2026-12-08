package ro.sensoriulian.expirari.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ro.sensoriulian.expirari.data.AppDatabase

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(AlertScheduler.EXTRA_ID, -1L)
        if (id <= 0L) return
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.get(appContext).documentDao()
                val doc = dao.getById(id)
                if (intent.action == AlertScheduler.ACTION_SNOOZE) {
                    NotificationHelper.cancel(appContext, id)
                    if (doc != null && !doc.isArchived) AlertScheduler.snooze(appContext, doc)
                } else if (doc != null && !doc.isArchived) {
                    NotificationHelper.show(appContext, doc)
                    val now = System.currentTimeMillis()
                    dao.setLastNotified(id, now)
                    AlertScheduler.schedule(appContext, doc.copy(lastNotifiedMillis = now))
                }
            } finally {
                pending.finish()
            }
        }
    }
}
