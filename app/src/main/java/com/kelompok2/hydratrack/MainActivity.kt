
package com.kelompok2.hydratrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.view.WindowCompat
import com.kelompok2.hydratrack.ui.navigation.HydraNavGraph
import com.kelompok2.hydratrack.ui.theme.HydraTrackTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val preferences = getSharedPreferences(
            "hydratrack_settings",
            MODE_PRIVATE
        )

        setContent {

            var isDarkTheme by rememberSaveable {
                mutableStateOf(
                    preferences.getBoolean(
                        "dark_mode",
                        false
                    )
                )
            }

            SideEffect {
                val controller = WindowCompat.getInsetsController(
                    window,
                    window.decorView
                )

                controller.isAppearanceLightStatusBars =
                    !isDarkTheme

                controller.isAppearanceLightNavigationBars =
                    !isDarkTheme
            }

            HydraTrackTheme(
                darkTheme = isDarkTheme,
                dynamicColor = false
            ) {

                HydraNavGraph(
                    darkTheme = isDarkTheme,
                    onThemeChange = { selectedTheme ->

                        isDarkTheme = selectedTheme

                        preferences.edit()
                            .putBoolean(
                                "dark_mode",
                                selectedTheme
                            )
                            .apply()
                    }
                )
            }
        }
    }
}
