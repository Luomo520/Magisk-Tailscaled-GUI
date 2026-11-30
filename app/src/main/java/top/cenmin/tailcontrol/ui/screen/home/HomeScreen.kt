package top.cenmin.tailcontrol.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.core.model.BackendState
import top.cenmin.tailcontrol.core.model.TailscaleDevice
import top.cenmin.tailcontrol.ui.component.CompactOutlinedButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.cenmin.tailcontrol.ui.component.DeviceCard
import top.cenmin.tailcontrol.ui.component.HealthBanner
import top.cenmin.tailcontrol.ui.component.StatusCard
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
        contentWindowInsets = WindowInsets(0),
    ) { _ ->
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            CompactPageHeader(
                title = stringResource(R.string.app_name),
                actions = {
                    IconButton(onClick = onOpenAccounts) {
                        Icon(Icons.Filled.PeopleAlt, contentDescription = stringResource(R.string.nav_accounts))
                    }
                    IconButton(onClick = onOpenLogs) {
                        Icon(Icons.AutoMirrored.Filled.Article, contentDescription = stringResource(R.string.nav_logs))
                    }
                },
            )
            PullToRefreshBox(
                isRefreshing = ui.isRefreshing,
                onRefresh = viewModel::manualRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = viewModel::toggleTailscale,
                                modifier = Modifier.weight(1f),
                                minWidth = 0.dp,
                                minHeight = 42.dp,
                                insideMargin = PaddingValues(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = if (isRunning || status.backendState is BackendState.NeedsLogin) {
                                        stringResource(R.string.stop_tailscale)
                                    } else {
                                        stringResource(R.string.start_tailscale)
                                    },
                                    maxLines = 1,
                                )
                            }
                            CompactOutlinedButton(
                                onClick = viewModel::manualRefresh,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                                Text(
                                    text = stringResource(R.string.refresh),
                                    modifier = Modifier.padding(start = 6.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    item {
                        HomeSectionTitle(text = stringResource(R.string.home_devices))
                    }

                    item {
                        Text(
                            text = stringResource(R.string.device_list_autofresh, ui.countdownSeconds),
                            fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                    }

                    if (status.peers.isEmpty()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = stringResource(R.string.no_devices),
                                    fontSize = 14.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                    modifier = Modifier.padding(16.dp),
                                )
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
}

@Composable
private fun HomeSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = MiuixTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp),
    )
}
