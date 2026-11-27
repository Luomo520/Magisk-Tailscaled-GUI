package top.cenmin.tailcontrol.ui.screen.netcheck

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.ui.component.CompactActionButton
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.cenmin.tailcontrol.ui.component.SectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetcheckScreen(viewModel: NetcheckViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val expanded = remember { mutableStateMapOf<Long, Boolean>() }
    val locale = LocalLocale.current.platformLocale

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            CompactPageHeader(
                title = stringResource(R.string.netcheck_report_title),
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearHistory) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = stringResource(R.string.netcheck_clear_history))
                        }
                    }
                },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
            ) {
                CompactActionButton(
                    onClick = viewModel::run,
                    enabled = !ui.running,
                    modifier = Modifier.width(164.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (ui.running) R.string.loading else R.string.netcheck_run), maxLines = 1)
                }

                Spacer(Modifier.height(10.dp))

                when {
                    ui.current.isNotBlank() -> {
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                            ) {
                                SelectionContainer {
                                    Text(ui.current, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    history.isNotEmpty() -> {
                        SectionHeader(stringResource(R.string.netcheck_history))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(history, key = { it.timestampMillis }) { report ->
                                val isOpen = expanded[report.timestampMillis] == true
                                val time = SimpleDateFormat("yyyy-MM-dd HH:mm", locale)
                                    .format(Date(report.timestampMillis))
                                ElevatedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expanded[report.timestampMillis] = !isOpen }
                                        .animateContentSize(),
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(time, style = MaterialTheme.typography.titleMedium)
                                        if (isOpen) {
                                            Spacer(Modifier.height(6.dp))
                                            SelectionContainer {
                                                Text(report.raw, style = MaterialTheme.typography.bodySmall)
                                            }
                                        } else {
                                            Text(
                                                report.raw.lineSequence().firstOrNull().orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.netcheck_history_empty),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
