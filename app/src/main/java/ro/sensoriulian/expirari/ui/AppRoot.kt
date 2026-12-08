package ro.sensoriulian.expirari.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.GridView as OGridView
import androidx.compose.material.icons.outlined.History as OHistory
import androidx.compose.material.icons.outlined.Home as OHome
import androidx.compose.material.icons.outlined.Settings as OSettings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.data.Prefs
import ro.sensoriulian.expirari.ocr.ScanScreen
import ro.sensoriulian.expirari.ui.theme.AppColors

internal data class Tab(val route: String, val label: Int, val icon: ImageVector, val iconOutlined: ImageVector)

internal val tabs = listOf(
    Tab("home", R.string.tab_home, Icons.Filled.Home, Icons.Outlined.OHome),
    Tab("categories", R.string.tab_categories, Icons.Filled.GridView, Icons.Outlined.OGridView),
    Tab("history", R.string.tab_history, Icons.Filled.History, Icons.Outlined.OHistory),
    Tab("settings", R.string.tab_settings, Icons.Filled.Settings, Icons.Outlined.OSettings)
)

private fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppRoot(vm: MainViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = tabs.any { it.route == route }

    NotificationPermissionRequest()

    val openSettings by vm.openSettings.collectAsStateWithLifecycle()
    LaunchedEffect(openSettings) {
        if (openSettings) {
            nav.goTab("settings")
            vm.openSettings.value = false
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = AppColors.Text,
        bottomBar = {
            if (showBar) {
                BottomBar(route) { nav.goTab(it) }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onAdd = { nav.navigate("edit/0") },
                    onScan = { nav.navigate("scan") },
                    onEdit = { id -> nav.navigate("edit/$id") }
                )
            }
            composable("categories") {
                CategoriesScreen(vm) { cat ->
                    vm.filter.value = cat
                    nav.goTab("home")
                }
            }
            composable("history") { HistoryScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
            composable(
                route = "edit/{id}?date={date}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("date") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val date = entry.arguments?.getLong("date")?.takeIf { it > 0L }
                EditScreen(vm = vm, docId = id, scannedDateMillis = date, onBack = { nav.popBackStack() })
            }
            composable("scan") {
                ScanScreen(
                    onBack = { nav.popBackStack() },
                    onDateChosen = { millis ->
                        nav.navigate("edit/0?date=$millis") {
                            popUpTo("scan") { inclusive = true }
                        }
                    },
                    onManual = {
                        nav.navigate("edit/0") {
                            popUpTo("scan") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < 33) return
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted && !Prefs.notificationPermissionAsked(ctx)) {
            Prefs.setNotificationPermissionAsked(ctx)
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
fun LockScreen(onUnlock: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.lock_subtitle), color = AppColors.TextDim)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onUnlock,
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = AppColors.OnCyan)
        ) { Text(stringResource(R.string.unlock)) }
    }
}

@Composable
internal fun BottomBar(route: String?, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.NavBg)
            .navigationBarsPadding()
            .height(68.dp)
    ) {
        tabs.forEach { t ->
            val selected = route == t.route
            val tint = if (selected) AppColors.Cyan else AppColors.TextDim
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onSelect(t.route) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(3.dp)
                        .background(
                            if (selected) AppColors.Cyan else Color.Transparent,
                            RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)
                        )
                )
                Spacer(Modifier.height(10.dp))
                Icon(if (selected) t.icon else t.iconOutlined, contentDescription = null, tint = tint)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(t.label),
                    color = tint,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
