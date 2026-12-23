package kishore.beacon.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kishore.beacon.data.Acknowledgements
import kishore.beacon.data.LocalAlertRepository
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
    store: Acknowledgements,
    presentDetail: ((Alert, () -> Unit) -> Unit)? = null,
) {
    KoinApplication(koinConfiguration {
        modules(module {
            single<AlertRepository> { LocalAlertRepository(store) }
            viewModelOf(::AlertsViewModel)
        })
    }) {
        MaterialTheme {
            val viewModel = koinViewModel<AlertsViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val nav = rememberNavController()
            NavHost(nav, startDestination = Inbox, modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                composable<Inbox> {
                    AlertsScreen(state, viewModel::selectFilter) { alert ->
                        if (presentDetail == null) {
                            nav.navigate(Detail(alert.id))
                        } else {
                            presentDetail(alert) { viewModel.toggle(alert) }
                        }
                    }
                }
                composable<Detail> { entry ->
                    val id = entry.toRoute<Detail>().id
                    val alert = state.alerts.first { it.id == id }
                    AlertDetailScreen(alert, onBack = { nav.popBackStack() }) {
                        viewModel.toggle(alert)
                        nav.popBackStack()
                    }
                }
            }
        }
    }
}
