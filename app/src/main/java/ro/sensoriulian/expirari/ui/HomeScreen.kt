@file:OptIn(ExperimentalMaterial3Api::class)

package ro.sensoriulian.expirari.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.theme.AppColors

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onAdd: () -> Unit,
    onScan: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val docs by vm.visible.collectAsStateWithLifecycle()
    val all by vm.active.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val owners by vm.owners.collectAsStateWithLifecycle()
    val ownerFilter by vm.ownerFilter.collectAsStateWithLifecycle()
    val renewReq by vm.renewRequest.collectAsStateWithLifecycle()
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var renewDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    LaunchedEffect(renewReq) {
        val id = renewReq
        if (id != null) {
            renewDoc = vm.get(id)?.takeIf { !it.isArchived }
            vm.renewRequest.value = null
        }
    }

    val urgentCount = all.count { it.daysLeft() <= 14 }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = AppColors.Text,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = onScan,
                    shape = CircleShape,
                    containerColor = AppColors.SurfaceHighest,
                    contentColor = AppColors.Cyan
                ) { Icon(Icons.Filled.CameraAlt, contentDescription = stringResource(R.string.scan)) }
                FloatingActionButton(
                    onClick = onAdd,
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(20.dp, CircleShape, ambientColor = AppColors.Cyan, spotColor = AppColors.Cyan),
                    shape = CircleShape,
                    containerColor = AppColors.Cyan,
                    contentColor = AppColors.OnCyan
                ) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add), modifier = Modifier.size(30.dp)) }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.app_name),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (urgentCount > 0) stringResource(R.string.summary_urgent, urgentCount, all.size)
                            else stringResource(R.string.summary_ok, all.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (urgentCount > 0) AppColors.Red else AppColors.TextDim
                        )
                    }
                    IconButton(onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) vm.query.value = ""
                    }) {
                        Icon(
                            if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search)
                        )
                    }
                }
            }
            if (searchOpen) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { vm.query.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.search_hint)) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
            item {
                val chips: List<Pair<DocumentCategory?, Int>> = listOf(
                    null to R.string.filter_all,
                    DocumentCategory.AUTO to R.string.cat_auto,
                    DocumentCategory.ACTE to R.string.cat_acte,
                    DocumentCategory.CARDURI to R.string.cat_carduri,
                    DocumentCategory.CASA to R.string.cat_casa,
                    DocumentCategory.ALTELE to R.string.cat_altele
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chips) { (cat, label) ->
                        FilterChip(
                            selected = filter == cat,
                            onClick = { vm.filter.value = cat },
                            label = { Text(stringResource(label)) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AppColors.Cyan,
                                selectedLabelColor = AppColors.OnCyan,
                                containerColor = AppColors.Surface,
                                labelColor = AppColors.Text
                            )
                        )
                    }
                }
            }
            if (owners.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = ownerFilter == null,
                                onClick = { vm.ownerFilter.value = null },
                                label = { Text(stringResource(R.string.owner_all)) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.SurfaceHighest,
                                    selectedLabelColor = AppColors.Cyan,
                                    selectedLeadingIconColor = AppColors.Cyan,
                                    containerColor = Color.Transparent,
                                    labelColor = AppColors.TextDim,
                                    iconColor = AppColors.TextDim
                                )
                            )
                        }
                        items(owners) { o ->
                            FilterChip(
                                selected = ownerFilter.equals(o, true),
                                onClick = { vm.ownerFilter.value = if (ownerFilter.equals(o, true)) null else o },
                                label = { Text(o) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.SurfaceHighest,
                                    selectedLabelColor = AppColors.Cyan,
                                    containerColor = Color.Transparent,
                                    labelColor = AppColors.TextDim
                                )
                            )
                        }
                    }
                }
            }
            if (docs.isEmpty()) {
                item {
                    EmptyState(
                        stringResource(if (all.isEmpty()) R.string.empty_title else R.string.empty_filter_title),
                        stringResource(if (all.isEmpty()) R.string.empty_text else R.string.empty_filter_text)
                    )
                }
            }
            items(docs, key = { it.id }) { doc ->
                DocumentCard(doc, onClick = { onEdit(doc.id) }, onRenew = { renewDoc = doc })
            }
        }
    }

    renewDoc?.let { d ->
        RenewSheet(
            doc = d,
            onDismiss = { renewDoc = null },
            onConfirm = { date, cost ->
                vm.renew(d, date, cost)
                renewDoc = null
            }
        )
    }
}
