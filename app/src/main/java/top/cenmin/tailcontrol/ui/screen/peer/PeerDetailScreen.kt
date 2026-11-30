package top.cenmin.tailcontrol.ui.screen.peer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.ui.component.CopyTextButton
import top.cenmin.tailcontrol.ui.component.SpeedChart
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun String.toLocalTime(): String {
    return try {
        LocalDateTime.parse(trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            .atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    } catch (e: Exception) {
        "$this (UTC)"
    }
}

@Composable
fun PeerDetailScreen(
    peerName: String,
    onBack: () -> Unit,
    viewModel: PeerDetailViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = peerName,
                color = MiuixTheme.colorScheme.surface,
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp),
                    ) {
                        MiuixIcon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
        containerColor = MiuixTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val peer = ui.peer
            if (ui.notFound || peer == null) {
                MiuixText(
                    text = stringResource(R.string.unknown),
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                )
                return@Column
            }

            MiuixCard(modifier = Modifier.fillMaxWidth()) {
                SelectionContainer {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        MiuixText(
                            text = peer.name,
                            fontSize = 18.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        InfoRow(stringResource(R.string.peer_os), peer.os)
                        if (!peer.relay.isNullOrBlank()) {
                            InfoRow(stringResource(R.string.peer_relay), peer.relay)
                        }
                        InfoRow(stringResource(R.string.peer_active), peer.active.toString())
                        InfoRow(
                            stringResource(R.string.status),
                            if (peer.online) stringResource(R.string.status_online)
                            else stringResource(R.string.status_offline),
                        )
                        if (peer.exitNodeOption) {
                            InfoRow(stringResource(R.string.peer_exit_node_option), null)
                        }
                        if (peer.isExitNode) {
                            InfoRow(stringResource(R.string.peer_is_exit_node), null)
                        }
                        if (!peer.online && !peer.lastSeen.isNullOrBlank()) {
                            InfoRow(stringResource(R.string.last_seen), peer.lastSeen.toLocalTime())
                        }
                    }
                }
            }

            DetailSection(title = stringResource(R.string.peer_addresses)) {
                SelectionContainer {
                    peer.ips.forEach { address ->
                        MiuixText(
                            text = address,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary,
                        )
                    }
                }
            }

            ui.whois?.let { whois ->
                DetailSection(title = stringResource(R.string.peer_owner)) {
                    SelectionContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!whois.userName.isNullOrBlank()) {
                                InfoRow(stringResource(R.string.peer_user), whois.userName)
                            }
                            if (!whois.machineName.isNullOrBlank()) {
                                InfoRow(stringResource(R.string.peer_machine), whois.machineName)
                            }
                            if (!whois.machineId.isNullOrBlank()) {
                                InfoRow("ID", whois.machineId, valueFontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            viewModel.sshCommand?.let { command ->
                MiuixCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiuixText(
                                text = stringResource(R.string.peer_ssh_command),
                                modifier = Modifier.weight(1f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            CopyTextButton(text = command, modifier = Modifier.size(36.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MiuixTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(9.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            SelectionContainer {
                                MiuixText(
                                    text = command,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                )
                            }
                        }
                        MiuixText(
                            text = stringResource(R.string.peer_ssh_hint),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }

            if (peer.primaryRoutes.isNotEmpty()) {
                DetailSection(title = stringResource(R.string.peer_routes)) {
                    SelectionContainer {
                        DetailValues(peer.primaryRoutes)
                    }
                }
            }

            if (peer.allowedIps.isNotEmpty()) {
                DetailSection(title = stringResource(R.string.peer_allowed_ips)) {
                    SelectionContainer {
                        DetailValues(peer.allowedIps)
                    }
                }
            }

            MiuixCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiuixText(
                            text = "Ping",
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        MiuixButton(
                            onClick = if (ui.pingActive) viewModel::stopPing else viewModel::startPing,
                            modifier = Modifier.height(38.dp),
                            cornerRadius = 10.dp,
                            insideMargin = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                        ) {
                            MiuixText(
                                text = stringResource(if (ui.pingActive) R.string.peer_stop_ping else R.string.peer_start_ping),
                                maxLines = 1,
                            )
                        }
                    }
                    if (ui.rttSamples.isNotEmpty()) {
                        SpeedChart(
                            rxValues = ui.rttSamples,
                            txValues = emptyList(),
                            rxLabel = "RTT (ms)",
                            txLabel = "",
                            height = 144.dp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PingMetric(
                                label = stringResource(R.string.peer_ping_avg),
                                value = "%.1f ms".format(viewModel.avgRtt),
                            )
                            PingMetric(
                                label = stringResource(R.string.peer_ping_p95),
                                value = "%.1f ms".format(viewModel.p95Rtt),
                            )
                            PingMetric(
                                label = stringResource(R.string.peer_ping_count),
                                value = ui.rttSamples.size.toString(),
                            )
                        }
                    }
                    if (ui.pingLines.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .background(
                                    color = MiuixTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(9.dp),
                                )
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            SelectionContainer {
                                MiuixText(
                                    text = ui.pingLines.joinToString("\n"),
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit,
) {
    MiuixCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            content = {
                MiuixText(
                    text = title,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                content()
            },
        )
    }
}

@Composable
private fun DetailValues(values: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        values.forEach { value ->
            MiuixText(
                text = value,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
            )
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String?,
    valueFontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        MiuixText(
            text = "$label${if (value == null) "" else ":"}",
            modifier = Modifier.width(88.dp),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (value != null) {
            MiuixText(
                text = value,
                modifier = Modifier.weight(1f),
                fontSize = valueFontSize,
                lineHeight = 18.sp,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RowScope.PingMetric(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MiuixText(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MiuixTheme.colorScheme.onSurface,
        )
        MiuixText(
            text = label,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}
