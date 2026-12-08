package ro.sensoriulian.expirari.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Repornire telefon, update aplicație, schimbare oră/fus orar → reprogramează toate alertele. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlertWorker.runNow(context.applicationContext)
    }
}
