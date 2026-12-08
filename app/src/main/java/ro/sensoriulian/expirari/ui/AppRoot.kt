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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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

private data class Tab(val route: String, val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", R.string.tab_home, Icons.Filled.Home),
    Tab("categories", R.string.tab_categories, Icons.Filled.Category),
    Tab("history", R.string.tab_history, Icons.Filled.History),
    Tab("settings", R.string.tab_settings, Icons.Filled.Settings)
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

    Scaffold(
        containerColor = AppColors.Bg,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = AppColors.Surface) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route,
                            onClick = { nav.goTab(t.route) },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(stringResource(t.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.Cyan,
                                selectedTextColor = AppColors.Cyan,
                                indicatorColor = AppColors.Cyan.copy(alpha = 0.15f),
                                unselectedIconColor = AppColors.TextDim,
                                unselectedTextColor = AppColors.TextDim
                            )
                        )
                    }
                }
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
