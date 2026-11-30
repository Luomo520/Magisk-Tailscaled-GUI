package top.cenmin.tailcontrol.ui.screen.netcheck

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.cenmin.tailcontrol.R
import top.cenmin.tailcontrol.ui.component.CompactPageHeader
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun NetcheckScreen(viewModel: NetcheckViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val expanded = remember { mutableStateMapOf<Long, Boolean>() }
    val locale = LocalLocale.current.platformLocale

    MiuixScaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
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
                            Icon(
                                Icons.Filled.DeleteSweep,
                                contentDescription = stringResource(R.string.netcheck_clear_history),
                            )
                        }
                    }
                },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp, vertical = 2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    MiuixButton(
                        onClick = viewModel::run,
                        enabled = !ui.running,
                        modifier = Modifier.height(40.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        MiuixText(
                            stringResource(if (ui.running) R.string.loading else R.string.netcheck_run),
                            maxLines = 1,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                when {
                    ui.current.isNotBlank() -> {
                        MiuixCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                            ) {
                                SelectionContainer {
                                    MiuixText(
                                        ui.current,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                    )
                                }
                            }
                        }
                    }
                    history.isNotEmpty() -> {
                        MiuixText(
                            stringResource(R.string.netcheck_history),
                            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
                            fontSize = 15.sp,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(history, key = { it.timestampMillis }) { report ->
                                val isOpen = expanded[report.timestampMillis] == true
                                val time = SimpleDateFormat("yyyy-MM-dd HH:mm", locale)
                                    .format(Date(report.timestampMillis))
                                MiuixCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expanded[report.timestampMillis] = !isOpen }
                                        .animateContentSize(),
                                ) {
                                    Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                        MiuixText(
                                            time,
                                            fontSize = 14.sp,
                                            color = MiuixTheme.colorScheme.onSurface,
                                        )
                                        if (isOpen) {
                                            Spacer(Modifier.height(6.dp))
                                            SelectionContainer {
                                                MiuixText(
                                                    report.raw,
                                                    fontSize = 13.sp,
                                                    lineHeight = 19.sp,
                                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                                )
                                            }
                                        } else {
                                            MiuixText(
                                                report.raw.lineSequence().firstOrNull().orEmpty(),
                                                modifier = Modifier.padding(top = 3.dp),
                                                fontSize = 13.sp,
                                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        MiuixCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                MiuixText(
                                    stringResource(R.string.netcheck_history_empty),
                                    fontSize = 14.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
