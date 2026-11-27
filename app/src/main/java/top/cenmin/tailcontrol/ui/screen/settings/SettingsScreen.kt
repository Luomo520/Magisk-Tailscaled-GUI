package top.cenmin.tailcontrol.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.BuildConfig
import top.cenmin.tailcontrol.R
import androidx.compose.foundation.layout.width
import top.cenmin.tailcontrol.ui.component.CompactOutlinedButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.cenmin.tailcontrol.ui.component.UpdateDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenAccounts: () -> Unit,
    onOpenExitNode: () -> Unit,
    onOpenSubnet: () -> Unit,
    onOpenExperimental: () -> Unit,
    onOpenLogs: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    updateViewModel: UpdateViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Toast 提示
    LaunchedEffect(updateState) {
        when (updateState) {
            is UpdateViewModel.UpdateUiState.NoUpdate -> {
                android.widget.Toast.makeText(
                    context,
                    R.string.update_already_latest,
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                updateViewModel.resetState()
            }
            is UpdateViewModel.UpdateUiState.Error -> {
                val errorMsg = (updateState as UpdateViewModel.UpdateUiState.Error).message
                android.widget.Toast.makeText(
                    context,
                    errorMsg,
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                updateViewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        floatingActionButton = {
            SmallFloatingActionButton(onClick = viewModel::save) {
                Icon(Icons.Filled.Save, contentDescription = stringResource(R.string.save))
            }
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            CompactPageHeader(title = stringResource(R.string.tailscale_settings))
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {

            // User info card
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${stringResource(R.string.user)}:",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                            Spacer(Modifier.height(0.dp))
                            Text(
                                text = ui.username.ifBlank { stringResource(if (ui.isLoggedIn) R.string.unknown else R.string.status_service_needslogin) },
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 6.dp).horizontalScroll(rememberScrollState()),
                            )
                        }
                    }
                    CompactOutlinedButton(onClick = onOpenAccounts, modifier = Modifier.width(84.dp)) {
                        Text(stringResource(R.string.manage), maxLines = 1)
                    }
                }
            }

            // Toggle settings
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp)) {
                    CheckRow(
                        label = "${stringResource(R.string.subnet)} (--accept-routes)",
                        checked = ui.settings.acceptRoutes,
                    ) { v -> viewModel.update { it.copy(acceptRoutes = v) } }
                    CheckRow(
                        label = "${stringResource(R.string.accept_dns)} (--accept-dns)",
                        checked = ui.settings.acceptDns,
                    ) { v -> viewModel.update { it.copy(acceptDns = v) } }
                    CheckRow(
                        label = "${stringResource(R.string.advertise_exit_node)} (--advertise-exit-node)",
                        checked = ui.settings.advertiseExitNode,
                    ) { v -> viewModel.update { it.copy(advertiseExitNode = v) } }
                }
            }

            // Pickers
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column {
                    PickerRow(
                        label = stringResource(R.string.exit_node),
                        valuePreview = ui.settings.exitNode.ifBlank { stringResource(R.string.exit_node_none) },
                        onClick = onOpenExitNode,
                    )
                    PickerRow(
                        label = stringResource(R.string.advertise_subnets_routes),
                        valuePreview = ui.settings.advertiseRoutes.ifBlank { stringResource(R.string.none) },
                        onClick = onOpenSubnet,
                    )
                }
            }

            // Free-form fields
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ui.settings.customName,
                        onValueChange = { v -> viewModel.update { it.copy(customName = v) } },
                        label = { Text("${stringResource(R.string.hostname_set)} (--hostname)") },
                        placeholder = { Text(stringResource(R.string.hostname_set_descripe)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    )
                    OutlinedTextField(
                        value = ui.settings.customParams,
                        onValueChange = { v -> viewModel.update { it.copy(customParams = v) } },
                        label = { Text(stringResource(R.string.custom_parameters)) },
                        placeholder = { Text("--webclient --update-check=false", maxLines = 1) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        minLines = 1,
                        maxLines = 2,
                    )
                }
            }

            // SSH server (advertise self as Tailscale SSH server)
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.advertise_ssh), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.advertise_ssh_desc), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = ui.sshServerEnabled,
                        onCheckedChange = viewModel::setSshServer,
                        enabled = !ui.sshUpdating,
                    )
                }
            }

            // DNS status (read-only summary)
            ui.dnsStatus?.let { dns ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    SelectionContainer {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("DNS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                            Text(
                                "${stringResource(R.string.dns_tailscale_dns)}: " +
                                    if (dns.tailscaleDnsEnabled) stringResource(R.string.dns_enabled) else stringResource(R.string.dns_disabled),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                "MagicDNS: " +
                                    if (dns.magicDnsEnabled) stringResource(R.string.dns_enabled) else stringResource(R.string.dns_disabled),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            if (!dns.magicDnsSuffix.isNullOrBlank())
                                Text("Suffix: ${dns.magicDnsSuffix}", style = MaterialTheme.typography.bodySmall)
                            if (!dns.deviceDnsName.isNullOrBlank())
                                Text("This device: ${dns.deviceDnsName}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            // Experimental Pickers
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column {
                    PickerRow(
                        label = stringResource(R.string.experimental_title),
                        valuePreview = stringResource(R.string.experimental_subtitle),
                        onClick = onOpenExperimental,
                    )
                }
            }

            // Logs shortcut
            ElevatedCard(Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.nav_logs)) },
                    trailingContent = { Icon(Icons.Filled.ChevronRight, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenLogs),
                )
            }

            // Binary paths (which tailscale / tailscaled / tailscaled.service actually run)
            ElevatedCard(Modifier.fillMaxWidth()) {
                SelectionContainer {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.binary_path_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Text(
                            stringResource(R.string.binary_path_desc),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(4.dp))
                        val missing = stringResource(R.string.binary_path_missing)
                        BinaryRow("tailscale", ui.binaries?.tailscale ?: missing)
                        BinaryRow("tailscaled", ui.binaries?.tailscaled ?: missing)
                        BinaryRow("tailscaled.service", ui.binaries?.service ?: missing)
                    }
                }
            }

            // Dynamic color
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.dynamic_color), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.dynamic_color_desc), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = ui.dynamicColor, onCheckedChange = viewModel::setDynamicColor)
                }
            }

            // About card with update check
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.about),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                stringResource(R.string.project_name),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                stringResource(R.string.project_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    "https://github.com/ArchChen1/Magisk-Tailscaled-GUI".toUri()
                                )
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.github),
                                contentDescription = stringResource(R.string.github_repo)
                            )
                        }
                    }

                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                    // 版本信息和检查更新按钮
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "${stringResource(R.string.current_version)}: ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        // 检查更新按钮区域（根据状态显示不同内容）
                        when (updateState) {
                            is UpdateViewModel.UpdateUiState.Checking -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        stringResource(R.string.checking_update),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                            else -> {
                                TextButton(
                                    onClick = { updateViewModel.checkUpdate(showNoUpdateTip = true) }
                                ) {
                                    Icon(
                                        Icons.Default.SystemUpdate,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.check_updates))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(96.dp))
        }
    }
    }

    if (ui.saveError != null) {
        AlertDialog(
            onDismissRequest = viewModel::consumeSaveError,
            title = { Text(stringResource(R.string.save_failed)) },
            text = { Text("${stringResource(R.string.save_failed_text)}:\n${ui.saveError}") },
            confirmButton = {
                TextButton(onClick = viewModel::consumeSaveError) { Text(stringResource(R.string.done)) }
            },
        )
    }
    if (ui.saveSuccess) {
        AlertDialog(
            onDismissRequest = viewModel::consumeSaveSuccess,
            title = { Text(stringResource(R.string.save_success)) },
            confirmButton = {
                TextButton(onClick = viewModel::consumeSaveSuccess) { Text(stringResource(R.string.done)) }
            },
        )
    }

    UpdateDialog(
        result = if (updateState is UpdateViewModel.UpdateUiState.HasUpdate)
            (updateState as UpdateViewModel.UpdateUiState.HasUpdate).result
        else null,
        onDismiss = { updateViewModel.resetState() },
        onOpenDownloadPage = { updateViewModel.openDownloadPage() }
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BinaryRow(name: String, path: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "$name:",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            path,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun PickerRow(label: String, valuePreview: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                valuePreview,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null)
    }
}
