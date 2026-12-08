@file:OptIn(ExperimentalLayoutApi::class)

package ro.sensoriulian.expirari.ui

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import ro.sensoriulian.expirari.BuildConfig
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.alerts.AlertWorker
import ro.sensoriulian.expirari.alerts.BackupWorker
import ro.sensoriulian.expirari.data.BackupManager
import ro.sensoriulian.expirari.alerts.NotificationHelper
import ro.sensoriulian.expirari.data.Prefs
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates
import ro.sensoriulian.expirari.util.LocaleHelper
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }

    var language by remember { mutableStateOf(Prefs.language(ctx)) }
    var biometric by remember { mutableStateOf(Prefs.biometricEnabled(ctx)) }
    var hour by remember { mutableIntStateOf(Prefs.defaultHour(ctx)) }
    var minute by remember { mutableIntStateOf(Prefs.defaultMinute(ctx)) }
    var lead by remember { mutableIntStateOf(Prefs.defaultLead(ctx)) }
    var showTime by remember { mutableStateOf(false) }
    var confirmImport by remember { mutableStateOf(false) }
    var autoUri by remember { mutableStateOf(Prefs.autoBackupUri(ctx)) }
    var lastBackup by remember { mutableStateOf(if (Prefs.neverBackedUp(ctx)) null else Prefs.lastBackup(ctx)) }

    fun toastResult(r: Result<Int>, ok: Int, fail: Int) {
        val msg = r.fold({ ctx.getString(ok, it) }, { ctx.getString(fail, it.message ?: "") })
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        if (r.isSuccess) lastBackup = if (Prefs.neverBackedUp(ctx)) null else Prefs.lastBackup(ctx)
    }

    val treeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                ctx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            Prefs.setAutoBackupUri(ctx, uri.toString())
            autoUri = uri.toString()
            BackupWorker.schedule(ctx)
            vm.backupNow { toastResult(it, R.string.backup_ok, R.string.export_fail) }
        }
    }
    val icsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")) { uri ->
        if (uri != null) vm.exportCalendar(uri) { toastResult(it, R.string.ics_ok, R.string.export_fail) }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            vm.exportTo(uri) { toastResult(it, R.string.export_ok, R.string.export_fail) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            vm.importFrom(uri) { toastResult(it, R.string.import_ok, R.string.import_fail) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.tab_settings), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // Limbă
        SectionTitle(stringResource(R.string.language))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "system" to R.string.lang_system,
                "ro" to R.string.lang_ro,
                "en" to R.string.lang_en
            ).forEach { (code, label) ->
                FilterChip(
                    selected = language == code,
                    onClick = {
                        language = code
                        LocaleHelper.apply(ctx, code)
                    },
                    label = { Text(stringResource(label)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AppColors.Cyan,
                        selectedLabelColor = AppColors.OnCyan,
                        containerColor = AppColors.Surface
                    )
                )
            }
        }

        // Securitate
        SectionTitle(stringResource(R.string.security))
        SettingRow(
            icon = Icons.Filled.Fingerprint,
            title = stringResource(R.string.biometric_lock),
            subtitle = stringResource(R.string.biometric_lock_desc),
            trailing = {
                Switch(
                    checked = biometric,
                    onCheckedChange = { on ->
                        if (on) {
                            val ok = BiometricManager.from(ctx).canAuthenticate(
                                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
                            ) == BiometricManager.BIOMETRIC_SUCCESS
                            if (!ok) {
                                Toast.makeText(ctx, R.string.biometric_unavailable, Toast.LENGTH_LONG).show()
                                return@Switch
                            }
                        }
                        biometric = on
                        Prefs.setBiometricEnabled(ctx, on)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Cyan, checkedThumbColor = AppColors.OnCyan)
                )
            }
        )

        // Notificări
        SectionTitle(stringResource(R.string.notifications))
        key(tick) {
            val notifOk = NotificationHelper.canPost(ctx)
            StatusRow(
                icon = Icons.Filled.Notifications,
                title = stringResource(R.string.perm_notifications),
                ok = notifOk,
                onFix = { openNotificationSettings(ctx) }
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val am = ctx.getSystemService(AlarmManager::class.java)
                StatusRow(
                    icon = Icons.Filled.Alarm,
                    title = stringResource(R.string.perm_exact_alarms),
                    ok = am?.canScheduleExactAlarms() == true,
                    onFix = {
                        runCatching {
                            ctx.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + ctx.packageName))
                            )
                        }
                    }
                )
            }
            val pm = ctx.getSystemService(PowerManager::class.java)
            StatusRow(
                icon = Icons.Filled.BatteryAlert,
                title = stringResource(R.string.perm_battery),
                ok = pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true,
                onFix = { requestIgnoreBattery(ctx) }
            )
        }
        SettingRow(
            icon = Icons.Filled.AccessTime,
            title = stringResource(R.string.default_time),
            subtitle = Dates.formatTime(hour, minute),
            onClick = { showTime = true }
        )
        Text(stringResource(R.string.default_lead, lead), style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = lead.toFloat(),
            onValueChange = { lead = it.roundToInt() },
            onValueChangeFinished = { Prefs.setDefaultLead(ctx, lead) },
            valueRange = 1f..12f,
            steps = 10,
            colors = SliderDefaults.colors(thumbColor = AppColors.Cyan, activeTrackColor = AppColors.Cyan)
        )
        SettingRow(
            icon = Icons.Filled.NotificationsActive,
            title = stringResource(R.string.test_notification),
            subtitle = stringResource(R.string.test_notification_desc),
            onClick = {
                if (NotificationHelper.canPost(ctx)) {
                    NotificationHelper.showTest(ctx)
                } else {
                    openNotificationSettings(ctx)
                }
            }
        )

        // Backup
        SectionTitle(stringResource(R.string.backup))
        SettingRow(
            icon = Icons.Filled.FileUpload,
            title = stringResource(R.string.export_json),
            subtitle = stringResource(R.string.export_json_desc),
            onClick = { exportLauncher.launch("expirari_backup_${LocalDate.now()}.zip") }
        )
        SettingRow(
            icon = Icons.Filled.FileDownload,
            title = stringResource(R.string.import_json),
            subtitle = stringResource(R.string.import_json_desc),
            onClick = { confirmImport = true }
        )
        val folder = autoUri?.let { BackupManager.folderName(ctx) ?: "?" }
        val autoTrailing: (@Composable () -> Unit)? = if (folder == null) null else {
            {
                Switch(
                    checked = true,
                    onCheckedChange = {
                        autoUri?.let { u ->
                            runCatching {
                                ctx.contentResolver.releasePersistableUriPermission(
                                    Uri.parse(u),
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                )
                            }
                        }
                        Prefs.setAutoBackupUri(ctx, null)
                        BackupWorker.cancel(ctx)
                        autoUri = null
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Cyan, checkedThumbColor = AppColors.OnCyan)
                )
            }
        }
        SettingRow(
            icon = Icons.Filled.Backup,
            title = if (folder == null) stringResource(R.string.auto_backup) else stringResource(R.string.auto_backup_on, folder),
            subtitle = if (folder == null) stringResource(R.string.auto_backup_desc)
            else stringResource(R.string.auto_backup_weekly),
            onClick = { treeLauncher.launch(null) },
            trailing = autoTrailing
        )
        if (folder != null) {
            SettingRow(
                icon = Icons.Filled.Sync,
                title = stringResource(R.string.backup_now),
                subtitle = lastBackup?.let { stringResource(R.string.last_backup, Dates.formatDateTime(it)) }
                    ?: stringResource(R.string.last_backup_never),
                onClick = { vm.backupNow { toastResult(it, R.string.backup_ok, R.string.export_fail) } }
            )
        } else {
            Text(
                lastBackup?.let { stringResource(R.string.last_backup, Dates.formatDateTime(it)) }
                    ?: stringResource(R.string.last_backup_never),
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextDim
            )
        }

        SectionTitle(stringResource(R.string.calendar))
        SettingRow(
            icon = Icons.Filled.Event,
            title = stringResource(R.string.ics_export),
            subtitle = stringResource(R.string.ics_export_desc),
            onClick = { icsLauncher.launch("expirari_${LocalDate.now()}.ics") }
        )

        SectionTitle(stringResource(R.string.about))
        SettingRow(
            icon = Icons.Filled.Info,
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.about_text, BuildConfig.VERSION_NAME)
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showTime) {
        TimePickerDialogX(
            hour = hour,
            minute = minute,
            onDismiss = { showTime = false },
            onPick = { h, m ->
                hour = h
                minute = m
                Prefs.setDefaultTime(ctx, h, m)
                showTime = false
            }
        )
    }
    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            title = { Text(stringResource(R.string.import_json)) },
            text = { Text(stringResource(R.string.import_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmImport = false
                    importLauncher.launch(arrayOf("application/zip", "application/json", "text/plain", "application/octet-stream", "*/*"))
                }) { Text(stringResource(R.string.continue_label)) }
            },
            dismissButton = { TextButton(onClick = { confirmImport = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

private fun openNotificationSettings(ctx: Context) {
    runCatching {
        ctx.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
        )
    }
    AlertWorker.runNow(ctx)
}

@SuppressLint("BatteryLife")
private fun requestIgnoreBattery(ctx: Context) {
    runCatching {
        ctx.startActivity(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + ctx.packageName))
        )
    }.onFailure {
        runCatching { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AppColors.Cyan)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppColors.TextDim)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun StatusRow(icon: ImageVector, title: String, ok: Boolean, onFix: () -> Unit) {
    SettingRow(
        icon = icon,
        title = title,
        subtitle = stringResource(if (ok) R.string.status_ok else R.string.status_fix),
        onClick = if (ok) null else onFix,
        trailing = {
            Icon(
                if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (ok) AppColors.Green else AppColors.Amber
            )
        }
    )
}
