package com.webtoapp.ui.screens.apktool

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webtoapp.core.apkeditor.UnpackMode
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaCardTone
import com.webtoapp.ui.design.WtaScreen
import com.webtoapp.ui.design.WtaSection
import com.webtoapp.ui.design.WtaSettingRow
import com.webtoapp.ui.design.WtaSpacing

@Composable
fun ApkToolScreen(viewModel: ApkToolViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state.route) {
        ApkToolRoute.HOME -> ApkToolHomeScreen(state, viewModel, onExit)
        ApkToolRoute.INFO -> ApkToolInfoScreen(state, viewModel)
        ApkToolRoute.UNPACKING -> ApkToolUnpackingScreen(state, viewModel)
        ApkToolRoute.PROJECTS -> ApkToolProjectsScreen(state, viewModel)
        ApkToolRoute.BROWSER -> ApkToolBrowserScreen(state, viewModel)
        ApkToolRoute.EDITOR -> ApkToolTextEditorScreen(state, viewModel)
        ApkToolRoute.STRINGS -> ApkToolStringsScreen(state, viewModel)
        ApkToolRoute.IMAGE -> ApkToolImageScreen(state, viewModel)
        ApkToolRoute.HEX -> ApkToolHexScreen(state, viewModel)
        ApkToolRoute.JAVA -> ApkToolJavaScreen(state, viewModel)
        ApkToolRoute.BUILD -> ApkToolBuildScreen(state, viewModel)
        ApkToolRoute.CHANGES -> ApkToolChangesScreen(state, viewModel)
    }
}

@Composable
private fun ApkToolHomeScreen(state: ApkToolUiState, viewModel: ApkToolViewModel, onExit: () -> Unit) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let(viewModel::pickFile)
    }
    val crash = remember(state.error) { viewModel.lastCrashReport() }
    WtaScreen(
        title = StringsF.apkToolTitle,
        subtitle = StringsF.apkToolSubtitle,
        onBack = onExit,
        actions = {
            IconButton(onClick = { viewModel.openProjects() }) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = StringsF.apkToolProjects)
            }
        }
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
            item {
                WtaButton(
                    onClick = { picker.launch(arrayOf("*/*")) },
                    text = StringsF.apkToolPickFile,
                    leadingIcon = Icons.Outlined.Upload,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.error != null) {
                item { ApkToolErrorCard(state.error) }
            }
            if (crash != null) {
                item {
                    WtaCard(tone = WtaCardTone.Critical) {
                        Text("آخر خطأ مسجّل", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(WtaSpacing.Small))
                        Text(
                            crash.take(1400),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 16,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(WtaSpacing.Small))
                        WtaButton(
                            onClick = viewModel::shareCrashReport,
                            text = StringsF.apkToolShare,
                            size = WtaButtonSize.Small,
                            variant = WtaButtonVariant.Outlined,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                WtaSection(title = StringsF.apkToolPickInstalled) {
                    Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                        if (state.loadingApps) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        state.installedApps.take(80).forEach { app ->
                            WtaSettingRow(
                                title = app.label,
                                subtitle = app.packageName +
                                    if (app.splitCount > 0) " · ${StringsF.apkToolSplits}: ${app.splitCount}" else "",
                                iconContent = app.icon?.let { drawable ->
                                    {
                                        Icon(
                                            painter = BitmapPainter(drawable.toBitmap().asImageBitmap()),
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                },
                                showIconPlate = false,
                                onClick = { viewModel.pickInstalled(app.packageName) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ApkToolErrorCard(message: String) {
    WtaCard(tone = WtaCardTone.Critical) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(WtaSpacing.Small))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ApkToolInfoScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val details = state.details
    WtaScreen(title = StringsF.apkToolInfo, onBack = viewModel::back) { padding ->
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
            if (details == null) {
                item {
                    Text(
                        state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                item {
                    WtaCard {
                        Text(
                            details.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(WtaSpacing.Small))
                        ApkToolInfoRow(StringsF.apkToolPackage, details.packageName)
                        ApkToolInfoRow(StringsF.apkToolVersion, "${details.versionName} (${details.versionCode})")
                        ApkToolInfoRow(StringsF.apkToolSdk, "min ${details.minSdk} · target ${details.targetSdk}")
                        ApkToolInfoRow(StringsF.apkToolSize, formatBytes(details.sizeBytes))
                        ApkToolInfoRow(StringsF.apkToolEntries, details.entryCount.toString())
                        if (details.splits.isNotEmpty()) {
                            ApkToolInfoRow(StringsF.apkToolSplits, details.splits.joinToString(", "))
                        }
                    }
                }
                item {
                    WtaCard {
                        Text(StringsF.apkToolSignature, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(WtaSpacing.Small))
                        Text(
                            if (details.verified) StringsF.apkToolVerified else StringsF.apkToolUnverified,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (details.verified) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                        if (details.signatureSchemes.isNotEmpty()) {
                            Text(
                                details.signatureSchemes.joinToString(" "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        details.signerFingerprints.forEach { fingerprint ->
                            Text(
                                fingerprint,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                item {
                    WtaCard {
                        Text(StringsF.apkToolPermissions, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(WtaSpacing.Small))
                        if (details.permissions.isEmpty()) {
                            Text("—", style = MaterialTheme.typography.bodySmall)
                        } else {
                            details.permissions.forEach { permission ->
                                Text(permission, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    WtaSection(title = StringsF.apkToolStartUnpack) {
                        Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                            WtaSettingRow(
                                title = StringsF.apkToolUnpackFull,
                                icon = Icons.Outlined.Code,
                                active = state.mode == UnpackMode.FULL,
                                onClick = { viewModel.setMode(UnpackMode.FULL) }
                            )
                            WtaSettingRow(
                                title = StringsF.apkToolUnpackResources,
                                icon = Icons.Outlined.Description,
                                active = state.mode == UnpackMode.RESOURCES_ONLY,
                                onClick = { viewModel.setMode(UnpackMode.RESOURCES_ONLY) }
                            )
                        }
                    }
                }
                item {
                    WtaButton(
                        onClick = viewModel::startUnpack,
                        text = StringsF.apkToolStartUnpack,
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (state.error != null) {
                item { ApkToolErrorCard(state.error) }
            }
        }
    }
}

@Composable
private fun ApkToolInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(110.dp)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ApkToolUnpackingScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    WtaScreen(title = StringsF.apkToolUnpacking) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(WtaSpacing.RowHorizontal),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            Text("${state.unpackProgress}%", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(WtaSpacing.Small))
            Text(
                "${state.unpackStage} · ${state.unpackFiles}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            WtaButton(
                onClick = viewModel::cancelUnpack,
                text = StringsF.apkToolCancel,
                variant = WtaButtonVariant.Outlined,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ApkToolProjectsScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    WtaScreen(title = StringsF.apkToolProjects, onBack = viewModel::back) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = WtaSpacing.RowHorizontal,
                end = WtaSpacing.RowHorizontal,
                top = padding.calculateTopPadding() + WtaSpacing.ContentGap,
                bottom = padding.calculateBottomPadding() + WtaSpacing.ContentGap
            ),
            verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
        ) {
            if (state.projects.isEmpty()) {
                item {
                    Text(
                        StringsF.apkToolNoChanges,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(state.projects, key = { it.id }) { project ->
                WtaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(project.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${project.packageName} · ${project.versionName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.toggleProjectFavorite(project) }) {
                            Icon(
                                if (project.favorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                contentDescription = StringsF.apkToolFavorites
                            )
                        }
                        IconButton(onClick = { viewModel.deleteProject(project) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = StringsF.apkToolDeleteProject)
                        }
                    }
                    Spacer(Modifier.height(WtaSpacing.Small))
                    WtaButton(
                        onClick = { viewModel.openProject(project) },
                        text = StringsF.apkToolOpen,
                        size = WtaButtonSize.Small,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

internal fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1 -> String.format(java.util.Locale.US, "%.1f MB", mb)
        kb >= 1 -> String.format(java.util.Locale.US, "%.1f KB", kb)
        else -> "$bytes B"
    }
}
