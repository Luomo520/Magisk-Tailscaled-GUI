package top.cenmin.tailcontrol.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.state.ToggleableState
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.BuildConfig
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.ui.component.CompactOutlinedButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.cenmin.tailcontrol.ui.component.UpdateDialog
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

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

    LaunchedEffect(updateState) {
        when (updateState) {
            is UpdateViewModel.UpdateUiState.NoUpdate -> {
                android.widget.Toast.makeText(
                    context,
                    R.string.update_already_latest,
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
                updateViewModel.resetState()
            }
            is UpdateViewModel.UpdateUiState.Error -> {
                val errorMsg = (updateState as UpdateViewModel.UpdateUiState.Error).message
                android.widget.Toast.makeText(
                    context,
                    errorMsg,
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
                updateViewModel.resetState()
            }
            else -> Unit
        }
    }

    MiuixScaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            SmallFloatingActionButton(
                onClick = viewModel::save,
                modifier = Modifier.padding(end = 4.dp, bottom = 4.dp),
            ) {
                Icon(Icons.Filled.Save, contentDescription = stringResource(R.string.save))
            }
        },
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
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiuixCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            MiuixText(
                                stringResource(R.string.user),
                                fontSize = 12.sp,
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            )
                            MiuixText(
                                ui.username.ifBlank {
                                    stringResource(if (ui.isLoggedIn) R.string.unknown else R.string.status_service_needslogin)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                fontSize = 16.sp,
                                maxLines = 1,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                        CompactOutlinedButton(onClick = onOpenAccounts, modifier = Modifier.width(80.dp)) {
                            MiuixText(stringResource(R.string.manage), maxLines = 1)
                        }
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        CheckRow(
                            label = "${stringResource(R.string.subnet)} (--accept-routes)",
                            checked = ui.settings.acceptRoutes,
                        ) { value -> viewModel.update { it.copy(acceptRoutes = value) } }
                        CheckRow(
                            label = "${stringResource(R.string.accept_dns)} (--accept-dns)",
                            checked = ui.settings.acceptDns,
                        ) { value -> viewModel.update { it.copy(acceptDns = value) } }
                        CheckRow(
                            label = "${stringResource(R.string.advertise_exit_node)} (--advertise-exit-node)",
                            checked = ui.settings.advertiseExitNode,
                        ) { value -> viewModel.update { it.copy(advertiseExitNode = value) } }
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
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

                MiuixCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ui.settings.customName,
                            onValueChange = { value -> viewModel.update { it.copy(customName = value) } },
                            label = { androidx.compose.material3.Text("${stringResource(R.string.hostname_set)} (--hostname)") },
                            placeholder = { androidx.compose.material3.Text(stringResource(R.string.hostname_set_descripe)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                        )
                        OutlinedTextField(
                            value = ui.settings.customParams,
                            onValueChange = { value -> viewModel.update { it.copy(customParams = value) } },
                            label = { androidx.compose.material3.Text(stringResource(R.string.custom_parameters)) },
                            placeholder = { androidx.compose.material3.Text("--webclient --update-check=false", maxLines = 1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp, max = 84.dp),
                            minLines = 1,
                            maxLines = 2,
                        )
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        title = stringResource(R.string.advertise_ssh),
                        description = stringResource(R.string.advertise_ssh_desc),
                        checked = ui.sshServerEnabled,
                        enabled = !ui.sshUpdating,
                        onCheckedChange = viewModel::setSshServer,
                    )
                }

                ui.dnsStatus?.let { dns ->
                    MiuixCard(Modifier.fillMaxWidth()) {
                        SelectionContainer {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                MiuixText(
                                    "DNS",
                                    fontSize = 15.sp,
                                    color = MiuixTheme.colorScheme.onSurface,
                                )
                                MiuixText(
                                    "${stringResource(R.string.dns_tailscale_dns)}: " +
                                        if (dns.tailscaleDnsEnabled) stringResource(R.string.dns_enabled) else stringResource(R.string.dns_disabled),
                                    fontSize = 13.sp,
                                )
                                MiuixText(
                                    "MagicDNS: " +
                                        if (dns.magicDnsEnabled) stringResource(R.string.dns_enabled) else stringResource(R.string.dns_disabled),
                                    fontSize = 13.sp,
                                )
                                if (!dns.magicDnsSuffix.isNullOrBlank()) {
                                    MiuixText("Suffix: ${dns.magicDnsSuffix}", fontSize = 12.sp)
                                }
                                if (!dns.deviceDnsName.isNullOrBlank()) {
                                    MiuixText("This device: ${dns.deviceDnsName}", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    PickerRow(
                        label = stringResource(R.string.experimental_title),
                        valuePreview = stringResource(R.string.experimental_subtitle),
                        onClick = onOpenExperimental,
                    )
                }

                MiuixCard(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLogs),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiuixText(
                            stringResource(R.string.nav_logs),
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                        )
                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    SelectionContainer {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MiuixText(
                                stringResource(R.string.binary_path_title),
                                fontSize = 15.sp,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            MiuixText(
                                stringResource(R.string.binary_path_desc),
                                fontSize = 12.sp,
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            )
                            Spacer(Modifier.height(2.dp))
                            val missing = stringResource(R.string.binary_path_missing)
                            BinaryRow("tailscale", ui.binaries?.tailscale ?: missing)
                            BinaryRow("tailscaled", ui.binaries?.tailscaled ?: missing)
                            BinaryRow("tailscaled.service", ui.binaries?.service ?: missing)
                        }
                    }
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        title = stringResource(R.string.dynamic_color),
                        description = stringResource(R.string.dynamic_color_desc),
                        checked = ui.dynamicColor,
                        onCheckedChange = viewModel::setDynamicColor,
                    )
                }

                MiuixCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiuixText(
                            stringResource(R.string.about),
                            fontSize = 15.sp,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                MiuixText(
                                    stringResource(R.string.project_name),
                                    fontSize = 16.sp,
                                    color = MiuixTheme.colorScheme.onSurface,
                                )
                                MiuixText(
                                    stringResource(R.string.project_description),
                                    fontSize = 12.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        "https://github.com/ArchChen1/Magisk-Tailscaled-GUI".toUri(),
                                    )
                                    context.startActivity(intent)
                                },
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.github),
                                    contentDescription = stringResource(R.string.github_repo),
                                )
                            }
                        }

                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color,
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiuixText(
                                "${stringResource(R.string.current_version)}: ${BuildConfig.VERSION_NAME}",
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp,
                            )
                            when (updateState) {
                                is UpdateViewModel.UpdateUiState.Checking -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        MiuixText(
                                            stringResource(R.string.checking_update),
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                                else -> {
                                    TextButton(onClick = { updateViewModel.checkUpdate(showNoUpdateTip = true) }) {
                                        Icon(
                                            Icons.Default.SystemUpdate,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        MiuixText(stringResource(R.string.check_updates), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(72.dp))
            }
        }
    }

    if (ui.saveError != null) {
        AlertDialog(
            onDismissRequest = viewModel::consumeSaveError,
            title = { MiuixText(stringResource(R.string.save_failed)) },
            text = { MiuixText("${stringResource(R.string.save_failed_text)}:\n${ui.saveError}") },
            confirmButton = {
                TextButton(onClick = viewModel::consumeSaveError) {
                    MiuixText(stringResource(R.string.done))
                }
            },
        )
    }
    if (ui.saveSuccess) {
        AlertDialog(
            onDismissRequest = viewModel::consumeSaveSuccess,
            title = { MiuixText(stringResource(R.string.save_success)) },
            confirmButton = {
                TextButton(onClick = viewModel::consumeSaveSuccess) {
                    MiuixText(stringResource(R.string.done))
                }
            },
        )
    }

    UpdateDialog(
        result = if (updateState is UpdateViewModel.UpdateUiState.HasUpdate)
            (updateState as UpdateViewModel.UpdateUiState.HasUpdate).result
        else null,
        onDismiss = { updateViewModel.resetState() },
        onOpenDownloadPage = { updateViewModel.openDownloadPage() },
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixCheckbox(
            if (checked) ToggleableState.On else ToggleableState.Off,
            onClick = { onChange(!checked) },
        )
        MiuixText(
            label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            fontSize = 14.sp,
            lineHeight = 19.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MiuixTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MiuixText(title, fontSize = 15.sp, color = MiuixTheme.colorScheme.onSurface)
            MiuixText(
                description,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun BinaryRow(name: String, path: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixText(
            "$name:",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(end = 8.dp),
        )
        MiuixText(
            path,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            color = MiuixTheme.colorScheme.onSurfaceSecondary,
        )
    }
}

@Composable
private fun PickerRow(label: String, valuePreview: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MiuixText(
                label,
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            MiuixText(
                valuePreview,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
            )
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null)
    }
}
