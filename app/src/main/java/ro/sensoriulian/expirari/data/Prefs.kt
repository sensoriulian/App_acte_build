package ro.sensoriulian.expirari.data

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private fun sp(c: Context): SharedPreferences =
        c.applicationContext.getSharedPreferences("expirari_prefs", Context.MODE_PRIVATE)

    /** "system", "ro" sau "en" */
    fun language(c: Context): String = sp(c).getString("language", "system") ?: "system"
    fun setLanguage(c: Context, value: String) = sp(c).edit().putString("language", value).apply()

    fun biometricEnabled(c: Context): Boolean = sp(c).getBoolean("biometric", false)
    fun setBiometricEnabled(c: Context, value: Boolean) = sp(c).edit().putBoolean("biometric", value).apply()

    fun defaultHour(c: Context): Int = sp(c).getInt("default_hour", 9)
    fun defaultMinute(c: Context): Int = sp(c).getInt("default_minute", 0)
    fun setDefaultTime(c: Context, hour: Int, minute: Int) =
        sp(c).edit().putInt("default_hour", hour).putInt("default_minute", minute).apply()

    fun defaultLead(c: Context): Int = sp(c).getInt("default_lead", 6)
    fun setDefaultLead(c: Context, weeks: Int) = sp(c).edit().putInt("default_lead", weeks).apply()

    fun notificationPermissionAsked(c: Context): Boolean = sp(c).getBoolean("notif_asked", false)
    fun setNotificationPermissionAsked(c: Context) = sp(c).edit().putBoolean("notif_asked", true).apply()

    /** Folder (SAF tree URI) pentru backup automat săptămânal; null = dezactivat. */
    fun autoBackupUri(c: Context): String? = sp(c).getString("auto_backup_uri", null)
    fun setAutoBackupUri(c: Context, value: String?) = sp(c).edit().putString("auto_backup_uri", value).apply()

    /** Momentul ultimului backup (manual sau automat). La prima citire pornește de acum. */
    fun lastBackup(c: Context): Long {
        val v = sp(c).getLong("last_backup", 0L)
        if (v == 0L) {
            val now = System.currentTimeMillis()
            sp(c).edit().putLong("last_backup", now).putBoolean("never_backed_up", true).apply()
            return now
        }
        return v
    }
    fun neverBackedUp(c: Context): Boolean = sp(c).getBoolean("never_backed_up", true)
    fun setLastBackup(c: Context, time: Long) =
        sp(c).edit().putLong("last_backup", time).putBoolean("never_backed_up", false).apply()

    fun lastBackupReminder(c: Context): Long = sp(c).getLong("last_backup_reminder", 0L)
    fun setLastBackupReminder(c: Context, time: Long) = sp(c).edit().putLong("last_backup_reminder", time).apply()
}
