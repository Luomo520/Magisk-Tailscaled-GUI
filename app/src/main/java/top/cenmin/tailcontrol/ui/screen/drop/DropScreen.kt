package top.cenmin.tailcontrol.ui.screen.drop

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.core.model.BackendState
import top.cenmin.tailcontrol.core.model.ConflictBehavior
import top.cenmin.tailcontrol.ui.component.CompactOutlinedButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropScreen(viewModel: DropViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val daemonOutput by viewModel.daemonOutput.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pathSelectedLabel = stringResource(R.string.path_selected)

    LaunchedEffect(ui.errorToast) {
        ui.errorToast?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeError()
        }
    }

    val pickFolder = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            val path = uri.path?.replace("/tree/primary:", "/sdcard/") ?: return@rememberLauncherForActivityResult
            viewModel.setPath(path)
            Toast.makeText(context, "$pathSelectedLabel: $path", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0),
    ) { _ ->
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            CompactPageHeader(title = "Tailscale Drop")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!ui.fileCommandSupported) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.drop_unavailable_title),
                                fontWeight = FontWeight.SemiBold,
                                color = MiuixTheme.colorScheme.error,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.drop_unavailable_msg),
                                fontSize = MiuixTheme.textStyles.body1.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            )
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.file_receiver_daemon),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            Switch(
                                checked = ui.config.enabled,
                                onCheckedChange = viewModel::setEnabled,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.current_path),
                            fontSize = MiuixTheme.textStyles.body1.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary,
                        )
                        Text(
                            text = ui.config.path,
                            modifier = Modifier.padding(top = 2.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = MiuixTheme.textStyles.body1.fontSize,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            CompactOutlinedButton(
                                onClick = { pickFolder.launch(null) },
                                modifier = Modifier.width(104.dp),
                            ) {
                                Text(stringResource(R.string.select_path), maxLines = 1)
                            }
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.conflict_behavior),
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            ConflictDropdown(
                                current = ui.config.conflict,
                                onSelect = viewModel::setConflict,
                            )
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text(
                            text = "Ping",
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextField(
                                value = ui.pingAddress,
                                onValueChange = viewModel::setPingAddress,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                label = stringResource(R.string.ping_placeholder),
                                useLabelAsPlaceholder = true,
                                singleLine = true,
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = viewModel::startPing,
                                enabled = ui.tailscaleState is BackendState.Running,
                                modifier = Modifier.width(72.dp),
                                minWidth = 0.dp,
                                minHeight = 40.dp,
                                insideMargin = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                            ) {
                                Text(stringResource(R.string.test), maxLines = 1)
                            }
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.fix_duplicate_file),
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.width(10.dp))
                        CompactOutlinedButton(
                            onClick = viewModel::openKillDialog,
                            modifier = Modifier.width(72.dp),
                        ) {
                            Text(stringResource(R.string.execute), maxLines = 1)
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.daemon_output),
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(if (daemonOutput.isBlank()) 72.dp else 148.dp)
                                .border(
                                    width = 1.dp,
                                    color = MiuixTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = daemonOutput.ifBlank { "—" },
                                fontSize = MiuixTheme.textStyles.body1.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.tip),
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 8.dp),
                )
            }
        }
    }

    if (ui.pingDialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::closePingDialog,
            title = { Text("Ping ${stringResource(R.string.test)}") },
            text = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(ui.pingOutput)
                }
            },
            confirmButton = {
                Button(
                    onClick = if (ui.isPinging) viewModel::stopPing else viewModel::closePingDialog,
                    minWidth = 0.dp,
                    minHeight = 40.dp,
                ) {
                    Text(if (ui.isPinging) stringResource(R.string.cancel) else stringResource(R.string.done))
                }
            },
        )
    }

    if (ui.killDialogOpen) {
        val (titleRes, textRes) = when {
            ui.processCount == 0 -> R.string.oops to R.string.no_tail_process
            ui.processCount in 1..2 -> R.string.kill_process to R.string.only_one_process
            else -> R.string.kill_process to R.string.multi_process
        }
        AlertDialog(
            onDismissRequest = viewModel::dismissKillDialog,
            title = { Text(stringResource(titleRes)) },
            text = { Text(stringResource(textRes)) },
            confirmButton = {
                TextButton(
                    text = stringResource(if (ui.processCount == 0) R.string.done else R.string.confirm),
                    onClick = if (ui.processCount == 0) viewModel::dismissKillDialog else viewModel::confirmKillProcesses,
                )
            },
            dismissButton = if (ui.processCount > 0) {
                {
                    TextButton(
                        text = stringResource(R.string.cancel),
                        onClick = viewModel::dismissKillDialog,
                    )
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun ConflictDropdown(
    current: ConflictBehavior,
    onSelect: (ConflictBehavior) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val conflictBehaviorSetLabel = stringResource(R.string.conflict_behavior_set_to)
    Box {
        CompactOutlinedButton(onClick = { expanded = true }, modifier = Modifier.width(108.dp)) {
            Text(
                when (current) {
                    ConflictBehavior.Rename -> stringResource(R.string.rename)
                    ConflictBehavior.Skip -> stringResource(R.string.skip)
                    ConflictBehavior.Overwrite -> stringResource(R.string.overwrite)
                },
                maxLines = 1,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ConflictBehavior.entries.forEach { value ->
                val label = when (value) {
                    ConflictBehavior.Rename -> stringResource(R.string.rename)
                    ConflictBehavior.Skip -> stringResource(R.string.skip)
                    ConflictBehavior.Overwrite -> stringResource(R.string.overwrite)
                }
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onSelect(value)
                        expanded = false
                        Toast.makeText(
                            context,
                            "$conflictBehaviorSetLabel: $label",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
            }
        }
    }
}
