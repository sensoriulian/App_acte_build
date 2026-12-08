@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ro.sensoriulian.expirari.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.alerts.AlertScheduler
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.data.Prefs
import ro.sensoriulian.expirari.data.Templates
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun EditScreen(vm: MainViewModel, docId: Long, scannedDateMillis: Long?, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val isNew = docId == 0L

    var existing by remember { mutableStateOf<DocumentEntity?>(null) }
    var initialized by rememberSaveable { mutableStateOf(isNew) }
    var title by rememberSaveable { mutableStateOf("") }
    var subtitle by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(DocumentCategory.AUTO) }
    var templateKey by rememberSaveable { mutableStateOf("") }
    var issueDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var expiryDay by rememberSaveable {
        mutableStateOf(scannedDateMillis?.let { Dates.toLocalDate(it).toEpochDay() })
    }
    var lead by rememberSaveable { mutableIntStateOf(Prefs.defaultLead(ctx)) }
    var repeat by rememberSaveable { mutableIntStateOf(14) }
    var hour by rememberSaveable { mutableIntStateOf(Prefs.defaultHour(ctx)) }
    var minute by rememberSaveable { mutableIntStateOf(Prefs.defaultMinute(ctx)) }

    var showIssuePicker by remember { mutableStateOf(false) }
    var showExpiryPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(docId) {
        if (!isNew) {
            val d = vm.get(docId)
            existing = d
            if (d != null && !initialized) {
                title = d.title
                subtitle = d.subtitle
                notes = d.notes
                category = d.category
                templateKey = d.templateKey
                issueDay = d.issueDateMillis?.let { Dates.toLocalDate(it).toEpochDay() }
                expiryDay = Dates.toLocalDate(d.expiryDateMillis).toEpochDay()
                lead = d.leadWeeksBefore
                repeat = d.repeatIntervalDays
                hour = d.notifyHour
                minute = d.notifyMinute
                initialized = true
            }
        }
    }

    val baseDate: LocalDate = issueDay?.let { LocalDate.ofEpochDay(it) } ?: Dates.today()

    fun save() {
        if (title.isBlank()) {
            error = ctx.getString(R.string.err_title)
            return
        }
        val e = expiryDay
        if (e == null) {
            error = ctx.getString(R.string.err_expiry)
            return
        }
        val base = existing ?: DocumentEntity(title = "", category = category, expiryDateMillis = 0L)
        val doc = base.copy(
            title = title.trim(),
            subtitle = subtitle.trim(),
            notes = notes.trim(),
            category = category,
            templateKey = templateKey,
            issueDateMillis = issueDay?.let { Dates.toMillis(LocalDate.ofEpochDay(it)) },
            expiryDateMillis = Dates.toMillis(LocalDate.ofEpochDay(e)),
            leadWeeksBefore = lead,
            repeatIntervalDays = repeat,
            notifyHour = hour,
            notifyMinute = minute
        )
        vm.save(doc) { onBack() }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                title = { Text(stringResource(if (isNew) R.string.new_document else R.string.edit_document)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Șabloane rapide
            if (isNew) {
                SectionTitle(stringResource(R.string.templates))
                DocumentCategory.entries.filter { it != DocumentCategory.ALTELE }.forEach { cat ->
                    Text(stringResource(categoryLabel(cat)), style = MaterialTheme.typography.labelLarge, color = AppColors.TextDim)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Templates.byCategory(cat).forEach { t ->
                            FilterChip(
                                selected = templateKey == t.key,
                                onClick = {
                                    templateKey = t.key
                                    title = ctx.getString(t.nameRes)
                                    category = t.category
                                    if (expiryDay == null || scannedDateMillis == null) {
                                        expiryDay = baseDate.plusMonths(t.defaultMonths.toLong()).toEpochDay()
                                    }
                                },
                                label = { Text(stringResource(t.nameRes)) },
                                leadingIcon = {
                                    Icon(docIcon(t.key, t.category), contentDescription = null)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.Cyan,
                                    selectedLabelColor = AppColors.OnCyan,
                                    selectedLeadingIconColor = AppColors.OnCyan,
                                    containerColor = AppColors.Surface
                                )
                            )
                        }
                    }
                }
            }

            SectionTitle(stringResource(R.string.details))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = { Text(stringResource(R.string.field_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text(stringResource(subtitleHint(category))) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
            )

            Text(stringResource(R.string.category), style = MaterialTheme.typography.labelLarge, color = AppColors.TextDim)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DocumentCategory.entries.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(stringResource(categoryLabel(c))) },
                        leadingIcon = { Icon(categoryIcon(c), contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Cyan,
                            selectedLabelColor = AppColors.OnCyan,
                            selectedLeadingIconColor = AppColors.OnCyan,
                            containerColor = AppColors.Surface
                        )
                    )
                }
            }

            SectionTitle(stringResource(R.string.dates))
            PickerRow(
                icon = Icons.Filled.Event,
                label = stringResource(R.string.field_issue),
                value = issueDay?.let { Dates.format(LocalDate.ofEpochDay(it)) } ?: stringResource(R.string.optional),
                onClick = { showIssuePicker = true },
                onClear = if (issueDay != null) ({ issueDay = null }) else null
            )
            PickerRow(
                icon = Icons.Filled.Event,
                label = stringResource(R.string.field_expiry),
                value = expiryDay?.let { Dates.format(LocalDate.ofEpochDay(it)) } ?: stringResource(R.string.choose),
                highlight = expiryDay == null,
                onClick = { showExpiryPicker = true }
            )
            Text(
                stringResource(R.string.quick_duration, Dates.format(baseDate)),
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextDim
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    6 to R.string.plus_6_months,
                    12 to R.string.plus_1_year,
                    24 to R.string.plus_2_years,
                    48 to R.string.plus_4_years,
                    60 to R.string.plus_5_years,
                    120 to R.string.plus_10_years
                ).forEach { (months, label) ->
                    AssistChip(
                        onClick = {
                            expiryDay = baseDate.plusMonths(months.toLong()).toEpochDay()
                            error = null
                        },
                        label = { Text(stringResource(label)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = AppColors.Surface,
                            labelColor = AppColors.Cyan
                        )
                    )
                }
            }

            SectionTitle(stringResource(R.string.alerts))
            Text(
                stringResource(R.string.lead_weeks, lead),
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = lead.toFloat(),
                onValueChange = { lead = it.roundToInt() },
                valueRange = 1f..12f,
                steps = 10,
                colors = SliderDefaults.colors(thumbColor = AppColors.Cyan, activeTrackColor = AppColors.Cyan)
            )
            Text(stringResource(R.string.repeat_every), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 14, 30).forEach { d ->
                    FilterChip(
                        selected = repeat == d,
                        onClick = { repeat = d },
                        label = { Text(ctx.resources.getQuantityString(R.plurals.days, d, d)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Cyan,
                            selectedLabelColor = AppColors.OnCyan,
                            containerColor = AppColors.Surface
                        )
                    )
                }
            }
            PickerRow(
                icon = Icons.Filled.AccessTime,
                label = stringResource(R.string.notify_time),
                value = Dates.formatTime(hour, minute),
                onClick = { showTimePicker = true }
            )
            expiryDay?.let { e ->
                val tmp = DocumentEntity(
                    title = "",
                    category = category,
                    expiryDateMillis = Dates.toMillis(LocalDate.ofEpochDay(e)),
                    leadWeeksBefore = lead,
                    repeatIntervalDays = repeat,
                    notifyHour = hour,
                    notifyMinute = minute
                )
                val next = AlertScheduler.nextAfter(tmp, System.currentTimeMillis())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = AppColors.Cyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (next != null) stringResource(R.string.next_alert, Dates.formatDateTime(next))
                        else stringResource(R.string.no_next_alert),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextDim
                    )
                }
                Text(
                    stringResource(R.string.alerts_explained),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextDim
                )
            }

            SectionTitle(stringResource(R.string.notes))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.field_notes)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            error?.let { Text(it, color = AppColors.Red, style = MaterialTheme.typography.bodyMedium) }

            Button(
                onClick = { save() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = AppColors.OnCyan)
            ) {
                Text(stringResource(R.string.save), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showIssuePicker) {
        DatePickerDialogX(
            initial = issueDay?.let { LocalDate.ofEpochDay(it) } ?: Dates.today(),
            onDismiss = { showIssuePicker = false },
            onPick = {
                issueDay = it.toEpochDay()
                showIssuePicker = false
            }
        )
    }
    if (showExpiryPicker) {
        DatePickerDialogX(
            initial = expiryDay?.let { LocalDate.ofEpochDay(it) } ?: Dates.today().plusYears(1),
            onDismiss = { showExpiryPicker = false },
            onPick = {
                expiryDay = it.toEpochDay()
                error = null
                showExpiryPicker = false
            }
        )
    }
    if (showTimePicker) {
        TimePickerDialogX(
            hour = hour,
            minute = minute,
            onDismiss = { showTimePicker = false },
            onPick = { h, m ->
                hour = h
                minute = m
                showTimePicker = false
            }
        )
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text, title)) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    existing?.let { vm.delete(it) { onBack() } }
                }) { Text(stringResource(R.string.delete), color = AppColors.Red) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
fun PickerRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    highlight: Boolean = false,
    onClear: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AppColors.Cyan)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) AppColors.Amber else AppColors.Text
        )
        if (onClear != null) {
            IconButton(onClick = onClear) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = AppColors.TextDim)
            }
        }
    }
}
