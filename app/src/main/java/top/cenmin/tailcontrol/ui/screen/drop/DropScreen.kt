package top.cenmin.tailcontrol.ui.screen.drop

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import top.cenmin.tailcontrol.ui.component.CompactActionButton
import top.cenmin.tailcontrol.ui.component.CompactOutlinedButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader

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

    Scaffold {
        padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            CompactPageHeader(title = "Tailscale Drop")
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!ui.fileCommandSupported) {
                    ElevatedCard(
                        Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                stringResource(R.string.drop_unavailable_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.drop_unavailable_msg),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.file_receiver_daemon),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                            Switch(
                                checked = ui.config.enabled,
                                onCheckedChange = viewModel::setEnabled,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${stringResource(R.string.current_path)}: ${ui.config.path}",
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                            CompactOutlinedButton(
                                onClick = { pickFolder.launch(null) },
                                modifier = Modifier.width(108.dp),
                            ) { Text(stringResource(R.string.select_path), maxLines = 1) }
                        }
                    }
                }

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.conflict_behavior),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        ConflictDropdown(
                            current = ui.config.conflict,
                            onSelect = viewModel::setConflict,
                        )
                    }
                }

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text(
                            "Ping",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = ui.pingAddress,
                                onValueChange = viewModel::setPingAddress,
                                modifier = Modifier.weight(1f).height(56.dp),
                                singleLine = true,
                                placeholder = { Text(stringResource(R.string.ping_placeholder), maxLines = 1) },
                                shape = RoundedCornerShape(12.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            CompactActionButton(
                                onClick = viewModel::startPing,
                                enabled = ui.tailscaleState is BackendState.Running,
                                modifier = Modifier.width(78.dp),
                            ) { Text(stringResource(R.string.test), maxLines = 1) }
                        }
                    }
                }

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.fix_duplicate_file),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        CompactOutlinedButton(
                            onClick = viewModel::openKillDialog,
                            modifier = Modifier.width(78.dp),
                        ) { Text(stringResource(R.string.execute), maxLines = 1) }
                    }
                }

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text("${stringResource(R.string.daemon_output)}:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(if (daemonOutput.isBlank()) 96.dp else 160.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(daemonOutput.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Text(
                    stringResource(R.string.tip),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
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
                ) { Text(ui.pingOutput) }
            },
            confirmButton = {
                Button(onClick = if (ui.isPinging) viewModel::stopPing else viewModel::closePingDialog) {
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
                    onClick = if (ui.processCount == 0) viewModel::dismissKillDialog else viewModel::confirmKillProcesses,
                ) { Text(stringResource(if (ui.processCount == 0) R.string.done else R.string.confirm)) }
            },
            dismissButton = if (ui.processCount > 0) {
                { TextButton(onClick = viewModel::dismissKillDialog) { Text(stringResource(R.string.cancel)) } }
            } else null,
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
