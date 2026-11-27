package top.cenmin.tailcontrol.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.core.model.BackendState
import top.cenmin.tailcontrol.core.model.TailscaleDevice
import top.cenmin.tailcontrol.ui.component.DeviceCard
import top.cenmin.tailcontrol.ui.component.HealthBanner
import top.cenmin.tailcontrol.ui.component.SectionHeader
import top.cenmin.tailcontrol.ui.component.StatusCard
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPeerClick: (TailscaleDevice) -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenLogs: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val status = ui.status
    val self = status.self
    val isRunning = status.backendState is BackendState.Running
    val undismissedHealthCheck = viewModel.getUndismissedHealthCheck()

    Scaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = stringResource(R.string.app_name),
                largeTitle = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.home_subtitle),
                actions = {
                    IconButton(onClick = onOpenAccounts) {
                        Icon(Icons.Filled.PeopleAlt, contentDescription = stringResource(R.string.nav_accounts))
                    }
                    IconButton(onClick = onOpenLogs) {
                        Icon(Icons.AutoMirrored.Filled.Article, contentDescription = stringResource(R.string.nav_logs))
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = ui.isRefreshing,
            onRefresh = viewModel::manualRefresh,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (undismissedHealthCheck.isNotEmpty()) {
                    item {
                        HealthBanner(
                            healthCheck = undismissedHealthCheck,
                            onDismiss = viewModel::dismissAllHealthCheck,
                        )
                    }
                }

                item {
                    StatusCard(
                        state = status.backendState,
                        online = self?.online == true,
                        hostName = self?.name ?: stringResource(R.string.unknown),
                        ip = self?.ipv4 ?: self?.ipv6 ?: "—",
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = viewModel::toggleTailscale,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                if (isRunning || status.backendState is BackendState.NeedsLogin)
                                    stringResource(R.string.stop_tailscale)
                                else
                                    stringResource(R.string.start_tailscale),
                            )
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            onClick = viewModel::manualRefresh,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                                Text(
                                    text = stringResource(R.string.refresh),
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        text = stringResource(R.string.home_devices),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.device_list_autofresh, ui.countdownSeconds),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }

                if (status.peers.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.no_devices))
                        }
                    }
                } else {
                    items(status.peers, key = { it.name + it.rawHostName }) { peer ->
                        DeviceCard(device = peer, onClick = { onPeerClick(peer) })
                    }
                }
            }
        }
    }
}
