@file:OptIn(ExperimentalMaterial3Api::class)

package ro.sensoriulian.expirari.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates
import java.time.LocalDate

@Composable
fun RenewSheet(doc: DocumentEntity, onDismiss: () -> Unit, onConfirm: (LocalDate, Double?) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPicker by remember { mutableStateOf(false) }
    var costText by remember { mutableStateOf("") }
    val oldExpiry = Dates.toLocalDate(doc.expiryDateMillis)
    val today = Dates.today()
    // Dacă reînnoiești înainte de expirare, noul termen curge de la vechea dată (ex. RCA).
    val base = if (oldExpiry.isAfter(today)) oldExpiry else today
    val options = listOf(
        6 to R.string.plus_6_months,
        12 to R.string.plus_1_year,
        24 to R.string.plus_2_years,
        60 to R.string.plus_5_years,
        120 to R.string.plus_10_years
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.SurfaceHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.renew_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                doc.title + if (doc.subtitle.isNotBlank()) " • ${doc.subtitle}" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.TextDim
            )
            Text(
                stringResource(R.string.renew_base, Dates.format(base)),
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextDim
            )
            OutlinedTextField(
                value = costText,
                onValueChange = { costText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                label = { Text(stringResource(R.string.renew_cost)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(Modifier.height(4.dp))
            options.forEach { (months, label) ->
                val newDate = base.plusMonths(months.toLong())
                RenewOption(stringResource(label), Dates.format(newDate)) { onConfirm(newDate, parseMoney(costText)) }
            }
            RenewOption(stringResource(R.string.pick_date), null) { showPicker = true }
            Text(
                stringResource(R.string.renew_note),
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextDim,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (showPicker) {
        DatePickerDialogX(
            initial = base.plusYears(1),
            onDismiss = { showPicker = false },
            onPick = {
                showPicker = false
                onConfirm(it, parseMoney(costText))
            }
        )
    }
}

@Composable
private fun RenewOption(label: String, date: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (date == null) {
            Icon(Icons.Filled.Event, contentDescription = null, tint = AppColors.Cyan)
            Spacer(Modifier.width(10.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = AppColors.Cyan,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (date != null) {
            Text("→ $date", style = MaterialTheme.typography.bodyMedium, color = AppColors.Text)
        }
    }
}
