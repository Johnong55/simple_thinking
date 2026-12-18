package com.dongian.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dongian.app.domain.model.ThemeMode
import com.dongian.app.ui.navigation.DonGianNavHost
import com.dongian.app.ui.navigation.MainDestination
import com.dongian.app.ui.theme.DonGianTheme

class MainActivity : ComponentActivity() {

    private var requestedRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as DonGianApp).container
        requestedRoute = intent?.getStringExtra(EXTRA_START_ROUTE)

        setContent {
            val themeMode by container.preferencesStore.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)

            DonGianTheme(themeMode = themeMode) {
                DonGianNavHost(
                    container = container,
                    requestedRoute = requestedRoute,
                    onRouteConsumed = { requestedRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_START_ROUTE)?.let { route ->
            requestedRoute = route
        }
    }

    companion object {
        const val EXTRA_START_ROUTE = "extra_start_route"
    }
}
