package kishore.beacon.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kishore.beacon.domain.Alert
import kishore.beacon.domain.AlertRepository
import kishore.beacon.presentation.AlertDetailScreen
import kishore.beacon.presentation.AlertsScreen
import kishore.beacon.presentation.AlertsViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module

@Serializable
private data object Inbox

@Serializable
private data class Detail(val id: String)

@Composable
internal fun App(
    inbox: PushInbox,
    onNotifications: () -> Unit,
    presentDetail: ((Alert, () -> Unit) -> Unit)? = null,
) {
    KoinApplication(koinConfiguration {
        modules(module {
            single<AlertRepository> { inbox.repository }
            viewModelOf(::AlertsViewModel)
        })
    }) {
        MaterialTheme {
            val viewModel = koinViewModel<AlertsViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val nav = rememberNavController()
            val lifecycle = LocalLifecycleOwner.current.lifecycle

            fun open(alert: Alert) {
                if (presentDetail == null) {
                    nav.navigate(Detail(alert.id)) {
                        popUpTo<Inbox>()
                        launchSingleTop = true
                    }
                } else {
                    presentDetail(alert) { viewModel.toggle(alert) }
                }
            }

            LaunchedEffect(inbox, lifecycle) {
                lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    inbox.selections.collect { id ->
                        inbox.repository.alerts.value.firstOrNull { it.id == id }?.let(::open)
                    }
                }
            }
            NavHost(nav, startDestination = Inbox, modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                composable<Inbox> {
                    AlertsScreen(state, viewModel::selectFilter, onNotifications, ::open)
                }
                composable<Detail> { entry ->
                    val id = entry.toRoute<Detail>().id
                    val alert = state.alerts.firstOrNull { it.id == id }
                    if (alert == null) {
                        LaunchedEffect(id) {
                            if (inbox.repository.alerts.value.none { it.id == id }) nav.popBackStack()
                        }
                        return@composable
                    }
                    AlertDetailScreen(alert, onBack = { nav.popBackStack() }) {
                        viewModel.toggle(alert)
                        nav.popBackStack()
                    }
                }
            }
        }
    }
}
