package com.webtoapp.ui.screens.apktool

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.webtoapp.core.apkeditor.FileNode
import com.webtoapp.core.apkeditor.SpanType
import com.webtoapp.core.apkeditor.StringsTable
import com.webtoapp.core.apkeditor.TextTools
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaScreen
import com.webtoapp.ui.design.WtaSection
import com.webtoapp.ui.design.WtaSettingRow
import com.webtoapp.ui.design.WtaSpacing

@Composable
private fun TabStrip(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    if (state.tabs.isEmpty()) return
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small),
        contentPadding = PaddingValues(horizontal = WtaSpacing.RowHorizontal)
    ) {
        items(state.tabs, key = { it.path }) { tab ->
            val active = tab.path == state.activeTab
            Row(
                modifier = Modifier
                    .background(
                        if (active) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { viewModel.selectTab(tab.path) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tab.path.substringAfterLast('/'),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = null,
                    modifier = Modifier
                        .size(14.dp)
                        .clickable { viewModel.closeTab(tab.path) }
                )
            }
        }
    }
}

@Composable
internal fun ApkToolBrowserScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    var query by remember { mutableStateOf(state.searchQuery) }
    var showSearch by remember { mutableStateOf(false) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { viewModel.importFile(it, "") }
    }
    WtaScreen(
        title = state.project?.name ?: StringsF.apkToolFiles,
        subtitle = state.project?.packageName,
        onBack = viewModel::closeProject,
        actions = {
            IconButton(onClick = { showSearch = !showSearch }) {
                Icon(Icons.Outlined.Search, contentDescription = StringsF.apkToolSearch)
            }
            IconButton(onClick = viewModel::openBuild) {
                Icon(Icons.Outlined.Build, contentDescription = StringsF.apkToolBuild)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            TabStrip(state, viewModel)
            if (showSearch) {
                Column(modifier = Modifier.padding(WtaSpacing.RowHorizontal)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                viewModel.setSearchQuery(it)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        )
                        Spacer(Modifier.width(WtaSpacing.Small))
                        WtaButton(
                            onClick = { viewModel.search(useRegex = false, caseSensitive = false) },
                            text = StringsF.apkToolSearch,
                            size = WtaButtonSize.Small
                        )
                    }
                    if (state.searchHits.isNotEmpty()) {
                        Text(
                            "${state.searchHits.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.searchHits.take(40).forEach { hit ->
                            Text(
                                "${hit.path}:${hit.line}  ${hit.preview}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.openFile(hit.path) }
                                    .padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small),
                contentPadding = PaddingValues(horizontal = WtaSpacing.RowHorizontal, vertical = 6.dp)
            ) {
                item {
                    WtaButton(
                        onClick = viewModel::openStringsTable,
                        text = StringsF.apkToolStrings,
                        size = WtaButtonSize.Small,
                        variant = WtaButtonVariant.Outlined
                    )
                }
                item {
                    WtaButton(
                        onClick = viewModel::loadJavaClasses,
                        text = StringsF.apkToolJava,
                        size = WtaButtonSize.Small,
                        variant = WtaButtonVariant.Outlined
                    )
                }
                item {
                    WtaButton(
                        onClick = viewModel::openChanges,
                        text = StringsF.apkToolChanges,
                        size = WtaButtonSize.Small,
                        variant = WtaButtonVariant.Outlined
                    )
                }
                item {
                    WtaButton(
                        onClick = { importer.launch(arrayOf("*/*")) },
                        text = StringsF.apkToolImport,
                        size = WtaButtonSize.Small,
                        variant = WtaButtonVariant.Outlined
                    )
                }
            }
            HorizontalDivider()
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                val root = state.tree
                if (root == null) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(WtaSpacing.ContentGap), Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    items(flattenTree(root, state.expanded), key = { it.node.path }) { entry ->
                        TreeRow(entry, state, viewModel)
                    }
                }
            }
        }
    }
}

private data class TreeEntry(
    val node: FileNode,
    val depth: Int
)

private fun flattenTree(root: FileNode, expanded: Set<String>): List<TreeEntry> {
    val result = mutableListOf<TreeEntry>()
    fun walk(node: FileNode, depth: Int) {
        node.children.forEach { child ->
            result += TreeEntry(child, depth)
            if (child.isDirectory && expanded.contains(child.path)) walk(child, depth + 1)
        }
    }
    walk(root, 0)
    return result
}

@Composable
private fun TreeRow(entry: TreeEntry, state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val node = entry.node
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (node.isDirectory) viewModel.toggleExpanded(node.path) else viewModel.openFile(node.path)
            }
            .padding(
                start = WtaSpacing.RowHorizontal + (entry.depth * 14).dp,
                end = WtaSpacing.RowHorizontal,
                top = 10.dp,
                bottom = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            when {
                node.isDirectory -> Icons.Outlined.Folder
                node.name.endsWith(".png") || node.name.endsWith(".webp") ||
                    node.name.endsWith(".jpg") -> Icons.Outlined.Image
                node.name.endsWith(".dex") || node.name.endsWith(".so") -> Icons.Outlined.Memory
                else -> Icons.Outlined.Description
            },
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(10.dp))
        Text(
            node.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!node.isDirectory) {
            Text(
                formatBytes(node.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { viewModel.toggleFavorite(node.path) }) {
            Icon(
                if (state.favorites.contains(node.path)) Icons.Outlined.CheckCircle else Icons.Outlined.Add,
                contentDescription = StringsF.apkToolFavorites,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
}

@Composable
internal fun ApkToolTextEditorScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val kind = TextTools.kindOf(state.activeTab?.substringAfterLast('/') ?: "")
    val dirty = state.editorText != state.editorSavedText
    WtaScreen(
        title = state.activeTab?.substringAfterLast('/') ?: "",
        onBack = viewModel::back,
        actions = {
            IconButton(onClick = viewModel::undo, enabled = state.undoStack.isNotEmpty()) {
                Icon(Icons.Outlined.Restore, contentDescription = StringsF.apkToolUndo)
            }
            IconButton(onClick = viewModel::redo, enabled = state.redoStack.isNotEmpty()) {
                Icon(Icons.Outlined.Refresh, contentDescription = StringsF.apkToolRedo)
            }
            IconButton(onClick = viewModel::saveEditor, enabled = dirty) {
                Icon(Icons.Outlined.Save, contentDescription = StringsF.apkToolSave)
            }
            IconButton(onClick = { viewModel.exportFile(state.activeTab ?: return@IconButton) }) {
                Icon(Icons.Outlined.Share, contentDescription = StringsF.apkToolShare)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            TabStrip(state, viewModel)
            state.validation?.let { validation ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (validation.ok) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                        .padding(horizontal = WtaSpacing.RowHorizontal, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (validation.ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (validation.ok) StringsF.apkToolValid else
                            "${StringsF.apkToolInvalid} · ${StringsF.apkToolLine} ${validation.line}: ${validation.message}",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            CodeEditor(
                text = state.editorText,
                kind = kind,
                onTextChange = viewModel::updateEditorText,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CodeEditor(
    text: String,
    kind: com.webtoapp.core.apkeditor.HighlightKind,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    val lineCount = remember(text) { text.count { it == '\n' } + 1 }
    Row(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 6.dp)
    ) {
        Column(modifier = Modifier.width(44.dp)) {
            repeat(lineCount) { index ->
                Text(
                    (index + 1).toString(),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
            }
        }
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            visualTransformation = HighlightTransformation(kind),
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp)
        )
    }
}

private class HighlightTransformation(private val kind: com.webtoapp.core.apkeditor.HighlightKind) :
    VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val spans = TextTools.highlight(text.text, kind)
        val annotated = buildAnnotatedString {
            append(text.text)
            spans.forEach { span ->
                val color = when (span.type) {
                    SpanType.COMMENT -> 0xFF6A9955
                    SpanType.STRING -> 0xFFCE9178
                    SpanType.NUMBER -> 0xFFB5CEA8
                    SpanType.TAG -> 0xFF569CD6
                    SpanType.ATTRIBUTE -> 0xFF9CDCFE
                    SpanType.KEYWORD -> 0xFFC586C0
                }
                val start = span.start.coerceIn(0, text.length)
                val end = span.end.coerceIn(start, text.length)
                if (end > start) addStyle(SpanStyle(color = androidx.compose.ui.graphics.Color(color)), start, end)
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }
}

@Composable
internal fun ApkToolStringsScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    var showLocales by remember { mutableStateOf(false) }
    WtaScreen(
        title = StringsF.apkToolStrings,
        subtitle = state.stringsFile,
        onBack = viewModel::back,
        actions = {
            IconButton(onClick = { showLocales = !showLocales }) {
                Icon(Icons.Outlined.Add, contentDescription = StringsF.apkToolAddTranslation)
            }
            IconButton(onClick = viewModel::saveStrings) {
                Icon(Icons.Outlined.Save, contentDescription = StringsF.apkToolSave)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small),
                contentPadding = PaddingValues(horizontal = WtaSpacing.RowHorizontal, vertical = 6.dp)
            ) {
                items(state.stringsFiles, key = { it.relativePath }) { file ->
                    val active = file.relativePath == state.stringsFile
                    WtaButton(
                        onClick = { viewModel.selectStringsFile(file.relativePath) },
                        text = file.locale,
                        size = WtaButtonSize.Small,
                        variant = if (active) WtaButtonVariant.Primary else WtaButtonVariant.Outlined
                    )
                }
            }
            if (showLocales) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small),
                    contentPadding = PaddingValues(horizontal = WtaSpacing.RowHorizontal)
                ) {
                    items(
                        listOf("ar", "en", "de", "es", "fr", "ja", "ko", "pt", "ru", "zh")
                    ) { locale ->
                        WtaButton(
                            onClick = {
                                viewModel.addTranslation(locale)
                                showLocales = false
                            },
                            text = locale,
                            size = WtaButtonSize.Small,
                            variant = WtaButtonVariant.Text
                        )
                    }
                }
            }
            HorizontalDivider()
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.stringsEntries, key = { it.name }) { entry ->
                    Column(modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal, vertical = 6.dp)) {
                        Text(
                            entry.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        BasicTextField(
                            value = entry.value,
                            onValueChange = { viewModel.updateStringEntry(entry.name, it) },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}

@Composable
internal fun ApkToolImageScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { selected ->
            scope.launch {
                val bytes = runCatching { viewModel.importImageBytes(selected) }.getOrNull()
                bytes?.let(viewModel::replaceImage)
            }
        }
    }
    val bitmap = remember(state.imageBytes) {
        state.imageBytes?.let { bytes -> BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
    }
    WtaScreen(
        title = state.activeTab?.substringAfterLast('/') ?: "",
        onBack = viewModel::back,
        actions = {
            IconButton(onClick = { picker.launch(arrayOf("image/*")) }) {
                Icon(Icons.Outlined.Image, contentDescription = StringsF.apkToolReplaceImage)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(WtaSpacing.RowHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "${StringsF.apkToolImageSize}: ${state.imageInfo?.let { "${it.width}×${it.height}" } ?: "—"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            Text(
                StringsF.apkToolSameSize,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            WtaButton(
                onClick = { picker.launch(arrayOf("image/*")) },
                text = StringsF.apkToolReplaceImage,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.error != null) {
                Spacer(Modifier.height(WtaSpacing.ContentGap))
                ApkToolErrorCard(state.error)
            }
        }
    }
}

@Composable
internal fun ApkToolHexScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    WtaScreen(
        title = state.activeTab?.substringAfterLast('/') ?: "",
        subtitle = "${StringsF.apkToolReadOnly} · ${formatBytes(state.hexFileSize)}",
        onBack = viewModel::back,
        actions = {
            IconButton(onClick = { viewModel.exportFile(state.activeTab ?: return@IconButton) }) {
                Icon(Icons.Outlined.Share, contentDescription = StringsF.apkToolShare)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                itemsIndexed(state.hexRows) { _, row ->
                    Row {
                        Text(
                            String.format("%08X", row.offset),
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            row.hex,
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            row.ascii,
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(WtaSpacing.RowHorizontal),
                horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
            ) {
                WtaButton(
                    onClick = viewModel::hexPrevious,
                    text = StringsF.apkToolUndo,
                    size = WtaButtonSize.Small,
                    variant = WtaButtonVariant.Outlined,
                    modifier = Modifier.weight(1f)
                )
                WtaButton(
                    onClick = viewModel::hexNext,
                    text = StringsF.apkToolRedo,
                    size = WtaButtonSize.Small,
                    variant = WtaButtonVariant.Outlined,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun ApkToolJavaScreen(state: ApkToolUiState, viewModel: ApkToolViewModel) {
    val source = state.javaSource
    WtaScreen(
        title = StringsF.apkToolJava,
        subtitle = if (source == null) "${state.javaClasses.size}" else null,
        onBack = { if (source != null) viewModel.closeJavaSource() else viewModel.back() }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            if (state.javaLoading) {
                Box(Modifier.fillMaxWidth().padding(WtaSpacing.ContentGap), Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            if (source != null) {
                Text(
                    source,
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 16.sp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.javaClasses.take(2000), key = { it }) { name ->
                        Text(
                            name,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.openJavaClass(name) }
                                .padding(horizontal = WtaSpacing.RowHorizontal, vertical = 8.dp)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    }
                }
            }
            if (state.error != null) {
                ApkToolErrorCard(state.error)
            }
        }
    }
}
