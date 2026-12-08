package ro.sensoriulian.expirari.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates

@Composable
fun HistoryScreen(vm: MainViewModel) {
    val docs by vm.archived.collectAsStateWithLifecycle()
    HistoryContent(docs) { vm.delete(it) }
}

@Composable
internal fun HistoryContent(docs: List<DocumentEntity>, onDelete: (DocumentEntity) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    var toDelete by remember { mutableStateOf<DocumentEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    stringResource(R.string.tab_history),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.history_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextDim
                )
            }
        }
        if (docs.isEmpty()) {
            item { EmptyState(stringResource(R.string.history_empty_title), stringResource(R.string.history_empty_text)) }
        }
        items(docs, key = { it.id }) { doc ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.Surface)
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.SurfaceHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(docIcon(doc.templateKey, doc.category), contentDescription = null, tint = AppColors.TextDim)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        listOf(doc.title, doc.subtitle, doc.owner).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(R.string.history_old_expiry, Dates.format(doc.expiryDateMillis)),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextDim
                    )
                    doc.cost?.let {
                        Text(
                            stringResource(R.string.cost_paid, formatMoney(it, locale)),
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.TextDim
                        )
                    }
                    doc.renewedAtMillis?.let {
                        Text(
                            stringResource(R.string.history_renewed_at, Dates.format(it)),
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.Green
                        )
                    }
                }
                IconButton(onClick = { toDelete = doc }) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = AppColors.TextDim)
                }
            }
        }
    }

    toDelete?.let { d ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_history_text, d.title)) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(d)
                    toDelete = null
                }) { Text(stringResource(R.string.delete), color = AppColors.Red) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
