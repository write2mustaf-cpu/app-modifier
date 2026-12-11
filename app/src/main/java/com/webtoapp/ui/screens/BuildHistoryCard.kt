package com.webtoapp.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.webtoapp.core.appmodifier.BuildRecord
import com.webtoapp.core.apkbuilder.ApkInstaller
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaChoiceRow
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.rememberWtaSettingExpansion
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
fun BuildHistoryCard(
    records: List<BuildRecord>,
    onInstall: (BuildRecord) -> Unit,
    onRemove: (BuildRecord) -> Unit
) {
    if (records.isEmpty()) return
    val context = LocalContext.current
    var expanded by rememberWtaSettingExpansion(Strings.appModifierHistory)

    WtaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column {
            WtaChoiceRow(
                title = Strings.appModifierHistory,
                value = records.size.toString(),
                isExpanded = expanded,
                onClick = { expanded = !expanded }
            )
            if (expanded) {
                records.forEach { record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = WtaSpacing.RowHorizontal,
                                end = 4.dp,
                                top = 6.dp,
                                bottom = 6.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.appName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1
                            )
                            Text(
                                text = "${record.packageName} · ${formatSize(record.sizeBytes)} · " +
                                    DateFormat.getDateTimeInstance(
                                        DateFormat.SHORT,
                                        DateFormat.SHORT
                                    ).format(Date(record.createdAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        IconButton(onClick = { onInstall(record) }) {
                            Icon(
                                Icons.Outlined.InstallMobile,
                                contentDescription = Strings.install,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { shareApk(context, record) }) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = Strings.appModifierHistoryShare,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onRemove(record) }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = Strings.appModifierHistoryDelete,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(WtaSpacing.ContentGap))
            }
        }
    }
}

private fun shareApk(context: Context, record: BuildRecord) {
    val file = File(record.apkPath)
    if (!file.exists()) return
    runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, record.appName))
    }
}

private fun formatSize(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1) String.format("%.1f MB", mb) else "${bytes / 1024} KB"
}

fun installFromHistory(context: Context, record: BuildRecord): ApkInstaller.Result {
    return ApkInstaller.install(context, File(record.apkPath))
}
