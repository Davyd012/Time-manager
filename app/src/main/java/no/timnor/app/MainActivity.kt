package no.timnor.app

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.remember
import no.timnor.app.shared.features.shared_hours.presentation.PlannorSpotlightHost
import no.timnor.app.shared.features.shared_hours.presentation.PlannorSpotlightState
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import no.timnor.app.navigation.AppNavHost
import no.timnor.app.ui.theme.TimeMangerTheme

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        configureEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TimeMangerTheme {
                val spotlight = remember {
                    val prefs = getSharedPreferences("plannor_guidance", MODE_PRIVATE)
                    PlannorSpotlightState(
                        readDismissed = { prefs.getBoolean(it, false) },
                        writeDismissed = { prefs.edit().putBoolean(it, true).apply() },
                    )
                }
                PlannorSpotlightHost(spotlight) {
                    AppNavHost(
                        diContainer = (application as App).diContainer,
                        onExit = ::finish,
                    )
                    BackHandler(enabled = spotlight.isShowing) { spotlight.dismiss() }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
        }
    }

    private fun configureEdgeToEdge() {
        WindowCompat.enableEdgeToEdge(window)

        val isDarkTheme =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                    Configuration.UI_MODE_NIGHT_YES

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDarkTheme
            isAppearanceLightNavigationBars = !isDarkTheme
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }
}
