package com.webtoapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.navigation.NavType
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.webtoapp.ui.screens.AppModifierAboutScreen
import com.webtoapp.ui.screens.AppModifierHubScreen
import com.webtoapp.ui.screens.apktool.ApkToolScreen
import com.webtoapp.ui.screens.apktool.ApkToolViewModel
import com.webtoapp.ui.screens.AppModifierScreen
import com.webtoapp.ui.screens.AppModifierSettingsScreen
import com.webtoapp.ui.screens.AppModifyFullScreen
import com.webtoapp.ui.theme.WebToAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            WebToAppTheme { isDarkTheme ->
                val themeColors = MaterialTheme.colorScheme
                LaunchedEffect(isDarkTheme, themeColors.background) {
                    val bg = themeColors.background.toArgb()
                    val lightSurface = isColorLight(bg)
                    val style = if (lightSurface) {
                        SystemBarStyle.light(bg, bg)
                    } else {
                        SystemBarStyle.dark(bg)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                    window.decorView.setBackgroundColor(bg)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME
                        ) {
                            composable(ROUTE_HOME) {
                                AppModifierHubScreen(
                                    onOpenApps = { navController.navigate(ROUTE_LIST) },
                                    onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                                    onOpenAbout = { navController.navigate(ROUTE_ABOUT) },
                                    onBack = { finish() },
                                    onOpenApkTool = { navController.navigate(ROUTE_APK_TOOL) }
                                )
                            }
                            composable(ROUTE_LIST) {
                                AppModifierScreen(
                                    onBack = { navController.popBackStack() },
                                    onSelectApp = { packageName ->
                                        navController.navigate("$ROUTE_MODIFY/$packageName")
                                    }
                                )
                            }
                            composable(ROUTE_APK_TOOL) {
                                val toolViewModel: ApkToolViewModel = viewModel()
                                ApkToolScreen(
                                    viewModel = toolViewModel,
                                    onExit = { navController.popBackStack() }
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                AppModifierSettingsScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ROUTE_ABOUT) {
                                AppModifierAboutScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = "$ROUTE_MODIFY/{packageName}",
                                arguments = listOf(navArgument("packageName") {
                                    type = NavType.StringType
                                })
                            ) { entry ->
                                AppModifyFullScreen(
                                    packageName = entry.arguments?.getString("packageName").orEmpty(),
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun isColorLight(color: Int): Boolean {
        val red = android.graphics.Color.red(color)
        val green = android.graphics.Color.green(color)
        val blue = android.graphics.Color.blue(color)
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255
        return luminance > 0.5
    }

    private companion object {
        const val ROUTE_HOME = "app_modifier/home"
        const val ROUTE_LIST = "app_modifier/list"
        const val ROUTE_APK_TOOL = "app_modifier/apk_tool"
        const val ROUTE_SETTINGS = "app_modifier/settings"
        const val ROUTE_ABOUT = "app_modifier/about"
        const val ROUTE_MODIFY = "app_modifier/modify"
    }
}
