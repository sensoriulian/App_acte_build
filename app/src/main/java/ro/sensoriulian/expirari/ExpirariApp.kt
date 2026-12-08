package ro.sensoriulian.expirari

import android.app.Application
import ro.sensoriulian.expirari.alerts.AlertWorker
import ro.sensoriulian.expirari.alerts.BackupWorker
import ro.sensoriulian.expirari.data.Prefs
import ro.sensoriulian.expirari.alerts.NotificationHelper

class ExpirariApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        AlertWorker.schedulePeriodic(this)
        AlertWorker.runNow(this)
        if (Prefs.autoBackupUri(this) != null) BackupWorker.schedule(this)
    }
}
