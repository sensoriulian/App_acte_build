package ro.sensoriulian.expirari

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.ui.BottomBar
import ro.sensoriulian.expirari.ui.CategoriesContent
import ro.sensoriulian.expirari.ui.DocumentCard
import ro.sensoriulian.expirari.ui.HistoryContent
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.ui.theme.ExpirariTheme
import ro.sensoriulian.expirari.util.Dates

/** Capturi de ecran pentru README, generate fără telefon (Paparazzi). */
class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "ro"),
        theme = "android:Theme.Material.NoActionBar",
        maxPercentDifference = 1.0
    )

    private val today = Dates.today()
    private fun d(days: Long) = Dates.toMillis(today.plusDays(days))

    private val active = listOf(
        DocumentEntity(
            id = 1, title = "RCA Auto", subtitle = "B 123 ABC", owner = "Logan", templateKey = "rca",
            category = DocumentCategory.AUTO, issueDateMillis = d(-351), expiryDateMillis = d(14), cost = 1250.0
        ),
        DocumentEntity(
            id = 2, title = "Card bancar", subtitle = "BT •••• 4821", templateKey = "card",
            category = DocumentCategory.CARDURI, issueDateMillis = d(-1432), expiryDateMillis = d(29)
        ),
        DocumentEntity(
            id = 3, title = "Permis de conducere", owner = "Andrei", templateKey = "permis",
            category = DocumentCategory.ACTE, issueDateMillis = d(-3410), expiryDateMillis = d(245)
        ),
        DocumentEntity(
            id = 4, title = "Verificare centrală (ISCIR)", subtitle = "Comana", templateKey = "iscir",
            category = DocumentCategory.CASA, issueDateMillis = d(-560), expiryDateMillis = d(170), cost = 350.0
        )
    )

    private val archived = listOf(
        DocumentEntity(
            id = 10, title = "RCA Auto", subtitle = "B 123 ABC", owner = "Logan", templateKey = "rca",
            category = DocumentCategory.AUTO, issueDateMillis = d(-716), expiryDateMillis = d(-351),
            isArchived = true, renewedAtMillis = d(-355), cost = 1180.0
        ),
        DocumentEntity(
            id = 11, title = "Asigurare PAD", subtitle = "București", templateKey = "pad",
            category = DocumentCategory.CASA, issueDateMillis = d(-40), expiryDateMillis = d(-41),
            isArchived = true, renewedAtMillis = d(-40), cost = 130.0
        )
    )

    @Composable
    private fun Background(content: @Composable BoxScope.() -> Unit) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AppColors.BgTop, AppColors.BgBottom)))
        ) { content() }
    }

    @Composable
    private fun HomeMock() {
        Background {
            Column(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .weight(1f)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.app_name), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            Text(
                                stringResource(R.string.summary_urgent, 2, active.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.Red
                            )
                        }
                        Icon(Icons.Filled.Search, contentDescription = null)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(R.string.filter_all, R.string.cat_auto, R.string.cat_acte, R.string.cat_carduri)
                            .forEachIndexed { i, label ->
                                FilterChip(
                                    selected = i == 0,
                                    onClick = {},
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
                    active.take(3).forEach { DocumentCard(it, onClick = {}, onRenew = {}) }
                }
                BottomBar("home") {}
            }
            Column(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = {},
                    shape = CircleShape,
                    containerColor = AppColors.SurfaceHighest,
                    contentColor = AppColors.Cyan
                ) { Icon(Icons.Filled.CameraAlt, contentDescription = null) }
                FloatingActionButton(
                    onClick = {},
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(20.dp, CircleShape, ambientColor = AppColors.Cyan, spotColor = AppColors.Cyan),
                    shape = CircleShape,
                    containerColor = AppColors.Cyan,
                    contentColor = AppColors.OnCyan
                ) { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(30.dp)) }
            }
        }
    }

    @Test
    fun home() {
        paparazzi.snapshot("1_acasa") { ExpirariTheme { HomeMock() } }
    }

    @Test
    fun categories() {
        paparazzi.snapshot("2_categorii") {
            ExpirariTheme {
                Background {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).statusBarsPadding()) { CategoriesContent(active, archived) {} }
                        BottomBar("categories") {}
                    }
                }
            }
        }
    }

    @Test
    fun history() {
        paparazzi.snapshot("3_istoric") {
            ExpirariTheme {
                Background {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).statusBarsPadding()) { HistoryContent(archived) {} }
                        BottomBar("history") {}
                    }
                }
            }
        }
    }

    @Test
    fun homeEnglish() {
        paparazzi.unsafeUpdateConfig(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))
        paparazzi.snapshot("4_home_english") { ExpirariTheme { HomeMock() } }
    }
}
