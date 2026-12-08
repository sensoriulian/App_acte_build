package ro.sensoriulian.expirari.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.util.Dates
import java.util.Locale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.ui.theme.AppColors

@Composable
fun CategoriesScreen(vm: MainViewModel, onOpen: (DocumentCategory) -> Unit) {
    val docs by vm.active.collectAsStateWithLifecycle()
    val archived by vm.archived.collectAsStateWithLifecycle()
    CategoriesContent(docs, archived, onOpen)
}

@Composable
internal fun CategoriesContent(docs: List<DocumentEntity>, archived: List<DocumentEntity>, onOpen: (DocumentCategory) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                stringResource(R.string.tab_categories),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        item { CostSummary(docs + archived, locale) }
        items(DocumentCategory.entries.toList()) { cat ->
            val inCat = docs.filter { it.category == cat }
            val urgent = inCat.count { it.daysLeft() <= 14 }
            val soon = inCat.count { it.daysLeft() in 15..45 }
            val shape = RoundedCornerShape(20.dp)
            val accent = when {
                urgent > 0 -> AppColors.Red
                soon > 0 -> AppColors.Amber
                else -> AppColors.Cyan
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(AppColors.Surface)
                    .border(1.dp, accent.copy(alpha = 0.5f), shape)
                    .clickable { onOpen(cat) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(categoryIcon(cat), contentDescription = null, tint = accent)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(categoryLabel(cat)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(R.string.cat_summary, inCat.size, urgent, soon),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextDim
                    )
                }
                Text(
                    inCat.size.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun CostSummary(all: List<DocumentEntity>, locale: Locale) {
    val year = Dates.today().year
    val withCost = all.filter { it.cost != null }
    val thisYear = withCost.filter { it.costYear() == year }
    val lastYear = withCost.filter { it.costYear() == year - 1 }
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Cyan.copy(alpha = 0.4f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = AppColors.Cyan)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.costs_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Row {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.costs_year, year), style = MaterialTheme.typography.bodySmall, color = AppColors.TextDim)
                Text(
                    formatMoney(thisYear.sumOf { it.cost ?: 0.0 }, locale),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Cyan
                )
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.costs_year, year - 1), style = MaterialTheme.typography.bodySmall, color = AppColors.TextDim)
                Text(
                    formatMoney(lastYear.sumOf { it.cost ?: 0.0 }, locale),
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.Text
                )
            }
        }
        if (thisYear.isEmpty()) {
            Text(stringResource(R.string.costs_empty), style = MaterialTheme.typography.bodySmall, color = AppColors.TextDim)
        } else {
            DocumentCategory.entries.forEach { c ->
                val sum = thisYear.filter { it.category == c }.sumOf { it.cost ?: 0.0 }
                if (sum > 0.0) {
                    Row {
                        Text(stringResource(categoryLabel(c)), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = AppColors.TextDim)
                        Text(formatMoney(sum, locale), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
