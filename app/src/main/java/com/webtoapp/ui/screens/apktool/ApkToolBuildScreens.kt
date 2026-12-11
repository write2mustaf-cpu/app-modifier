package com.webtoapp.ui.screens.apktool

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.webtoapp.core.apkeditor.DiffKind
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaCardTone
import com.webtoapp.ui.design.WtaScreen
import com.webtoapp.ui.design.WtaSpacing

@Composable
internal fun ApkToolBuildScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val build = state.build
    WtaScreen(
        title = StringsF.apkToolBuild,
        subtitle = state.project?.name,
        onBack = viewModel::back
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = WtaSpacing.RowHorizontal,
                end = WtaSpacing.RowHorizontal,
                top = padding.calculateTopPadding() + WtaSpacing.ContentGap,
                bottom = padding.calculateBottomPadding() + WtaSpacing.ContentGap
            ),
            verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
        ) {
            if (build.running) {
                item {
                    WtaCard {
                        Text(StringsF.apkToolBuilding, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(WtaSpacing.Small))
                        LinearProgressIndicator(
                            progress = { build.progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "${build.progress}% · ${build.stage}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            when (build.success) {
                true -> item {
                    WtaCard(tone = WtaCardTone.Highlighted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(WtaSpacing.Small))
                            Text(StringsF.apkToolBuildSuccess, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            StringsF.apkToolVerified,
                            style = MaterialTheme.typography.bodySmall
                        )
                        build.apkPath?.let { path ->
                            Text(
                                path.substringAfterLast('/') + " · " + formatBytes(java.io.File(path).length()),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
                false -> item {
                    WtaCard(tone = WtaCardTone.Critical) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
                            Spacer(Modifier.width(WtaSpacing.Small))
                            Text(StringsF.apkToolBuildFailed, style = MaterialTheme.typography.titleSmall)
                        }
                        build.message?.let { message ->
                            Text(message, style = MaterialTheme.typography.bodySmall, maxLines = 6)
                        }
                        if (build.errorPath != null) {
                            Spacer(Modifier.height(WtaSpacing.Small))
                            WtaButton(
                                onClick = viewModel::openErrorLocation,
                                text = StringsF.apkToolOpenError +
                                    (build.errorLine?.let { " · ${StringsF.apkToolLine} $it" } ?: ""),
                                size = WtaButtonSize.Small,
                                variant = WtaButtonVariant.Outlined,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                null -> Unit
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                    WtaButton(
                        onClick = viewModel::startBuild,
                        text = StringsF.apkToolStartBuild,
                        leadingIcon = Icons.Outlined.Build,
                        enabled = !build.running,
                        modifier = Modifier.weight(1f)
                    )
                    if (build.running) {
                        WtaButton(
                            onClick = viewModel::cancelBuild,
                            text = StringsF.apkToolCancel,
                            variant = WtaButtonVariant.Outlined,
                            modifier = Modifier.weight(1f)
                        )
                    } else if (build.apkPath != null) {
                        WtaButton(
                            onClick = viewModel::installBuilt,
                            text = com.webtoapp.core.i18n.Strings.install,
                            leadingIcon = Icons.Outlined.InstallMobile,
                            variant = WtaButtonVariant.Outlined,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            if (build.log.isNotBlank()) {
                item {
                    WtaCard {
                        Text(StringsF.apkToolLog, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(WtaSpacing.Small))
                        Text(
                            build.log.takeLast(6000),
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 14.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ApkToolChangesScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    WtaScreen(
        title = StringsF.apkToolChanges,
        subtitle = "${state.changes.size}",
        onBack = viewModel::back
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            if (state.changes.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(
                        StringsF.apkToolNoChanges,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.changes, key = { it.path }) { change ->
                        Column(modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal, vertical = 8.dp)) {
                            Text(
                                change.path,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                                WtaButton(
                                    onClick = { viewModel.showDiff(change.path) },
                                    text = StringsF.apkToolDiff,
                                    size = WtaButtonSize.Small,
                                    variant = WtaButtonVariant.Text
                                )
                                WtaButton(
                                    onClick = { viewModel.restoreFile(change.path) },
                                    text = StringsF.apkToolRestore,
                                    size = WtaButtonSize.Small,
                                    variant = WtaButtonVariant.Text,
                                    leadingIcon = Icons.Outlined.Restore
                                )
                                WtaButton(
                                    onClick = { viewModel.exportFile(change.path) },
                                    text = StringsF.apkToolExport,
                                    size = WtaButtonSize.Small,
                                    variant = WtaButtonVariant.Text,
                                    leadingIcon = Icons.Outlined.Share
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }
            if (state.diff.isNotEmpty()) {
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = WtaSpacing.RowHorizontal, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.diffPath ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = { viewModel.showDiff(state.diffPath ?: "") }) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                    items(state.diff) { line ->
                        val color = when (line.kind) {
                            DiffKind.ADDED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            DiffKind.REMOVED -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                            DiffKind.SAME -> MaterialTheme.colorScheme.surface
                        }
                        Text(
                            when (line.kind) {
                                DiffKind.ADDED -> "+ ${line.text}"
                                DiffKind.REMOVED -> "- ${line.text}"
                                DiffKind.SAME -> "  ${line.text}"
                            },
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 14.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(color)
                                .padding(horizontal = 8.dp, vertical = 1.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (state.error != null) {
                ApkToolErrorCard(state.error)
            }
        }
    }
}
