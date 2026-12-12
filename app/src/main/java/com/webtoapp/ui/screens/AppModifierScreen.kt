package com.webtoapp.ui.screens

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.webtoapp.core.apkbuilder.ApkInstaller
import android.widget.Toast
import com.webtoapp.core.appmodifier.AppCloner
import com.webtoapp.core.appmodifier.GestureEvent
import com.webtoapp.core.appmodifier.BuildHistoryStore
import com.webtoapp.core.appmodifier.BuildRecord
import com.webtoapp.core.appmodifier.ModifierDraftStore
import com.webtoapp.core.appmodifier.ModifierPresetCodec
import com.webtoapp.core.appmodifier.ModifyPreflight
import com.webtoapp.core.appmodifier.PreflightCode
import com.webtoapp.core.appmodifier.PreflightIssue
import com.webtoapp.core.appmodifier.PreflightSeverity
import com.webtoapp.core.appmodifier.AppFilterType
import com.webtoapp.core.appmodifier.AppListProvider
import com.webtoapp.core.appmodifier.AppModifyResult
import com.webtoapp.core.appmodifier.ClonePackageNames
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashType
import com.webtoapp.ui.components.ActivationCodeCard
import com.webtoapp.ui.components.FloatingButtonCard
import com.webtoapp.core.appmodifier.ButtonIconStorage
import com.webtoapp.core.appmodifier.inject.ActivityCatalog
import com.webtoapp.core.appmodifier.inject.InjectionInspector
import com.webtoapp.core.appmodifier.inject.InjectionPlanEntry
import com.webtoapp.core.appmodifier.inject.TargetActivity
import com.webtoapp.ui.components.AppNameTextFieldSimple
import com.webtoapp.ui.components.IconPickerWithLibrary
import com.webtoapp.ui.design.WtaAlertDialog
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaCardTone
import com.webtoapp.ui.design.WtaChip
import com.webtoapp.ui.design.WtaColors
import com.webtoapp.ui.design.WtaEmptyState
import com.webtoapp.ui.design.WtaExpandIn
import com.webtoapp.ui.design.WtaFullEmptyState
import com.webtoapp.ui.design.WtaLoadingIndicator
import com.webtoapp.ui.design.WtaRadius
import com.webtoapp.ui.design.WtaScreen
import com.webtoapp.ui.design.WtaShrinkOut
import com.webtoapp.ui.design.WtaStatusBanner
import com.webtoapp.ui.design.WtaStatusTone
import com.webtoapp.ui.design.WtaTextField
import com.webtoapp.ui.screens.create.WtaCreateFlowScaffold
import com.webtoapp.ui.screens.create.WtaCreateFlowSection
import com.webtoapp.ui.theme.LocalShowDescriptions
import com.webtoapp.util.SplashStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class AppSortMode {
    NAME,
    SIZE,
    RECENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModifierScreen(
    onBack: () -> Unit,
    onSelectApp: (String) -> Unit
) {
    val context = LocalContext.current
    val appListProvider = remember { AppListProvider(context) }
    val scope = rememberCoroutineScope()

    var allApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf(AppFilterType.USER.name) }
    var sortName by rememberSaveable { mutableStateOf(AppSortMode.NAME.name) }
    val historyStore = remember { BuildHistoryStore(context) }
    val historySnackbar = remember { SnackbarHostState() }
    var buildHistory by remember { mutableStateOf<List<BuildRecord>>(emptyList()) }

    val filterType = runCatching { AppFilterType.valueOf(filterName) }.getOrDefault(AppFilterType.USER)
    val sortMode = runCatching { AppSortMode.valueOf(sortName) }.getOrDefault(AppSortMode.NAME)

    suspend fun reload() {
        isLoading = true
        loadError = null
        runCatching {
            withContext(Dispatchers.IO) {
                appListProvider.getInstalledApps(AppFilterType.ALL, "")
            }
        }.onSuccess {
            allApps = it
        }.onFailure {
            loadError = it.message ?: Strings.unknownError
            allApps = emptyList()
        }
        isLoading = false
    }

    LaunchedEffect(Unit) {
        buildHistory = withContext(Dispatchers.IO) { historyStore.load() }
        reload()
    }

    val userCount = remember(allApps) { allApps.count { !it.isSystemApp } }
    val systemCount = remember(allApps) { allApps.count { it.isSystemApp } }
    val totalCount = allApps.size

    val filteredApps = remember(allApps, filterType, searchQuery, sortMode) {
        val q = searchQuery.trim()
        allApps
            .asSequence()
            .filter { app ->
                when (filterType) {
                    AppFilterType.ALL -> true
                    AppFilterType.USER -> !app.isSystemApp
                    AppFilterType.SYSTEM -> app.isSystemApp
                }
            }
            .filter { app ->
                q.isEmpty() ||
                    app.appName.contains(q, ignoreCase = true) ||
                    app.packageName.contains(q, ignoreCase = true)
            }
            .sortedWith(
                when (sortMode) {
                    AppSortMode.NAME -> compareBy { it.appName.lowercase() }
                    AppSortMode.SIZE -> compareByDescending { it.apkSize }
                    AppSortMode.RECENT -> compareByDescending { it.updatedTime }
                }
            )
            .toList()
    }

    WtaScreen(
        title = Strings.appIconModifier,
        subtitle = Strings.appModifierSubtitle,
        snackbarHostState = historySnackbar,
        onBack = onBack,
        actions = {
            IconButton(
                onClick = { scope.launch { reload() } },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    WtaLoadingIndicator(size = 18.dp)
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = Strings.refresh)
                }
            }
        }
    ) {
        when {
            isLoading && allApps.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        WtaLoadingIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            Strings.appModifierLoading,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            loadError != null && allApps.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WtaFullEmptyState(
                        title = Strings.appModifierLoadFailed,
                        message = loadError,
                        icon = Icons.Outlined.Warning,
                        fillMaxSize = false,
                        action = {
                            WtaButton(
                                onClick = { scope.launch { reload() } },
                                text = Strings.btnRetry,
                                variant = WtaButtonVariant.Tonal,
                                leadingIcon = Icons.Outlined.Refresh
                            )
                        }
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (buildHistory.isNotEmpty()) {
                        item {
                            BuildHistoryCard(
                                records = buildHistory,
                                onInstall = { record ->
                                    val result = ApkInstaller.install(context, File(record.apkPath))
                                    if (result == ApkInstaller.Result.PermissionDenied) {
                                        ApkInstaller.openUnknownSourcesSettings(context)
                                    } else if (result != ApkInstaller.Result.Launched) {
                                        scope.launch {
                                            historySnackbar.showSnackbar(Strings.installFailedDetail)
                                        }
                                    }
                                },
                                onRemove = { record ->
                                    scope.launch {
                                        buildHistory = withContext(Dispatchers.IO) {
                                            historyStore.remove(record.id)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    item {
                        WtaTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = Strings.searchApps,
                            leadingIcon = Icons.Outlined.Search,
                            singleLine = true,
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Clear, contentDescription = Strings.clear)
                                    }
                                }
                            } else null
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WtaChip(
                                selected = filterType == AppFilterType.USER,
                                onClick = { filterName = AppFilterType.USER.name },
                                label = "${Strings.userApps} · $userCount"
                            )
                            WtaChip(
                                selected = filterType == AppFilterType.SYSTEM,
                                onClick = { filterName = AppFilterType.SYSTEM.name },
                                label = "${Strings.systemApps} · $systemCount"
                            )
                            WtaChip(
                                selected = filterType == AppFilterType.ALL,
                                onClick = { filterName = AppFilterType.ALL.name },
                                label = "${Strings.all} · $totalCount"
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SortChip(
                                selected = sortMode == AppSortMode.NAME,
                                label = Strings.appModifierSortName,
                                icon = Icons.Outlined.SortByAlpha,
                                onClick = { sortName = AppSortMode.NAME.name }
                            )
                            SortChip(
                                selected = sortMode == AppSortMode.SIZE,
                                label = Strings.appModifierSortSize,
                                icon = Icons.Outlined.Storage,
                                onClick = { sortName = AppSortMode.SIZE.name }
                            )
                            SortChip(
                                selected = sortMode == AppSortMode.RECENT,
                                label = Strings.appModifierSortRecent,
                                icon = Icons.Outlined.Schedule,
                                onClick = { sortName = AppSortMode.RECENT.name }
                            )
                        }
                    }

                    item {
                        Text(
                            text = Strings.appModifierResultCount(filteredApps.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (filteredApps.isEmpty()) {
                        item {
                            WtaFullEmptyState(
                                title = if (searchQuery.isNotBlank()) Strings.appNotFound else Strings.msgNoApps,
                                message = Strings.appModifierEmptyMessage,
                                icon = Icons.Outlined.SearchOff,
                                fillMaxSize = false
                            )
                        }
                    } else {
                        items(filteredApps, key = { it.packageName }) { app ->
                            AppLibraryCard(
                                app = app,
                                onClick = { onSelectApp(app.packageName) }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SortChip(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    WtaChip(
        selected = selected,
        onClick = onClick,
        label = label,
        leadingIcon = icon,
        showSelectedCheck = false
    )
}

@Composable
private fun AppLibraryCard(
    app: InstalledAppInfo,
    onClick: () -> Unit
) {
    WtaCard(
        onClick = onClick,
        tone = WtaCardTone.Surface,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconBox(app = app, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    TypeBadge(isSystem = app.isSystemApp)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "v${app.versionName} · ${app.formattedSize}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TypeBadge(isSystem: Boolean) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isSystem) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        }
    ) {
        Text(
            text = if (isSystem) Strings.appModifierBadgeSystem else Strings.appModifierBadgeUser,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            color = if (isSystem) {
                MaterialTheme.colorScheme.onTertiaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
        )
    }
}

@Composable
private fun AppIconBox(
    app: InstalledAppInfo,
    size: Dp = 48.dp
) {
    val bitmap = remember(app.packageName, app.icon) {
        app.icon?.toSafeBitmap()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = app.appName,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(WtaRadius.IconPlate))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(WtaRadius.IconPlate))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Android,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun Drawable.toSafeBitmap(): ImageBitmap? {
    return runCatching {
        toBitmap(96, 96).asImageBitmap()
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModifyFullScreen(
    packageName: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val appListProvider = remember { AppListProvider(context) }
    val appCloner = remember { AppCloner(context) }

    var app by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var loadingApp by remember { mutableStateOf(true) }
    var pendingInstallPath by rememberSaveable(packageName) { mutableStateOf<String?>(null) }

    LaunchedEffect(packageName) {
        loadingApp = true
        app = appListProvider.getAppInfo(packageName)
        loadingApp = false
    }

    if (loadingApp) {
        WtaScreen(
            title = Strings.modifyApp,
            onBack = onBack,
            snackbarHostState = snackbarHostState
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                WtaLoadingIndicator()
            }
        }
        return
    }

    val resolvedApp = app
    if (resolvedApp == null) {
        WtaScreen(
            title = Strings.modifyApp,
            onBack = onBack,
            snackbarHostState = snackbarHostState
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                WtaEmptyState(
                    title = Strings.appNotFound,
                    message = packageName,
                    icon = Icons.Outlined.SearchOff
                )
            }
        }
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var installFailure by remember(packageName) { mutableStateOf<ApkInstaller.Result?>(null) }

    fun runInstall(path: String) {
        val result = ApkInstaller.install(context, File(path))
        if (result == ApkInstaller.Result.Launched) {
            pendingInstallPath = null
            installFailure = null
            onBack()
            return
        }
        pendingInstallPath = path
        installFailure = result
        if (result == ApkInstaller.Result.PermissionDenied) {
            ApkInstaller.openUnknownSourcesSettings(context)
        }
    }

    DisposableEffect(lifecycleOwner, pendingInstallPath) {
        val observer = LifecycleEventObserver { _, event ->
            val path = pendingInstallPath
            if (event == Lifecycle.Event.ON_RESUME && path != null &&
                installFailure == ApkInstaller.Result.PermissionDenied &&
                ApkInstaller.canInstallFromThisApp(context)
            ) {
                runInstall(path)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val failedReason = installFailure
    if (pendingInstallPath != null && failedReason != null) {
        val permissionBlocked = failedReason == ApkInstaller.Result.PermissionDenied
        WtaAlertDialog(
            onDismissRequest = {
                pendingInstallPath = null
                installFailure = null
            },
            title = Strings.install,
            text = buildString {
                append(installFailureMessage(failedReason))
                if (permissionBlocked) {
                    append("\n\n")
                    append(Strings.installEnableHint)
                }
            },
            icon = Icons.Outlined.Warning,
            confirmButton = {
                TextButton(onClick = {
                    val path = pendingInstallPath
                    if (path == null) {
                        pendingInstallPath = null
                        installFailure = null
                    } else if (permissionBlocked) {
                        ApkInstaller.openUnknownSourcesSettings(context)
                    } else {
                        runInstall(path)
                    }
                }) {
                    Text(if (permissionBlocked) Strings.installOpenSettings else Strings.installRetry)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val path = pendingInstallPath
                        val shared = path != null && ApkInstaller.shareApk(context, File(path))
                        if (shared) {
                            pendingInstallPath = null
                            installFailure = null
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar(Strings.installNoInstaller)
                            }
                        }
                    }) { Text(Strings.appModifierActionShare) }
                    TextButton(onClick = {
                        pendingInstallPath = null
                        installFailure = null
                    }) { Text(Strings.close) }
                }
            }
        )
    }

    AppModifyContent(
        app = resolvedApp,
        appCloner = appCloner,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onResult = { result ->
            scope.launch {
                when (result) {
                    is AppModifyResult.CloneSuccess -> {
                        withContext(Dispatchers.IO) {
                            runCatching {
                                BuildHistoryStore(context).add(
                                    appName = resolvedApp.appName,
                                    packageName = resolvedApp.packageName,
                                    apkPath = result.apkPath
                                )
                            }
                        }
                        val install = result.install
                        when {
                            install == null -> runInstall(result.apkPath)
                            install == ApkInstaller.Result.Launched -> {
                                snackbarHostState.showSnackbar(Strings.cloneSuccess)
                                onBack()
                            }
                            else -> {
                                pendingInstallPath = result.apkPath
                                installFailure = install
                                if (install == ApkInstaller.Result.PermissionDenied) {
                                    ApkInstaller.openUnknownSourcesSettings(context)
                                }
                            }
                        }
                    }
                    is AppModifyResult.Error -> {
                        snackbarHostState.showSnackbar("${Strings.failed}: ${result.message}")
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppModifyContent(
    app: InstalledAppInfo,
    appCloner: AppCloner,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onResult: (AppModifyResult) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val defaultClonePackage = remember(app.packageName) {
        ClonePackageNames.generate(app.packageName)
    }
    var editState by remember(app.packageName) {
        mutableStateOf(
            AppModifierEditState(
                newAppName = app.appName,
                newPackageName = defaultClonePackage
            )
        )
    }
    var previewGesture by remember(app.packageName) { mutableStateOf<GestureEvent?>(null) }
    LaunchedEffect(previewGesture) {
        val gesture = previewGesture ?: return@LaunchedEffect
        val actions = editState.modder.actionsFor(gesture)
        val detail = if (actions.isEmpty()) {
            Strings.appModderNoAction
        } else {
            actions.joinToString(" → ") { actionLabel(it.type) }
        }
        Toast.makeText(context, "${eventLabel(gesture)}: $detail", Toast.LENGTH_SHORT).show()
        previewGesture = null
    }
    val draftStore = remember(app.packageName) { ModifierDraftStore(context, app.packageName) }
    var draftRestored by remember(app.packageName) { mutableStateOf(false) }

    LaunchedEffect(app.packageName) {
        if (draftRestored) return@LaunchedEffect
        draftRestored = true
        val raw = withContext(Dispatchers.IO) { draftStore.load() } ?: return@LaunchedEffect
        val draft = ModifierPresetCodec.decodeDraft(raw) ?: return@LaunchedEffect
        if (draft.sourcePackage != app.packageName) return@LaunchedEffect

        fun existing(path: String?): String? = path?.takeIf { File(it).exists() }

        val mediaPath = existing(draft.splashMediaPath)
        val base = AppModifierEditState(
            newAppName = draft.newAppName.ifBlank { app.appName },
            newPackageName = draft.newPackageName ?: defaultClonePackage,
            newIconPath = existing(draft.newIconPath),
            splashConfig = SplashConfig(
                type = draft.preset.splash.type,
                mediaPath = mediaPath,
                logoPath = existing(draft.splashLogoPath)
            ),
            splashMediaUri = mediaPath?.let { Uri.fromFile(File(it)) },
            announcement = Announcement(
                customIconPath = existing(draft.announcementIconPath),
                window = AnnouncementWindow(iconPath = existing(draft.windowIconPath)),
                secondWindow = draft.secondWindowIconPath?.let {
                    AnnouncementWindow(iconPath = existing(it))
                }
            )
        )
        editState = base.applyPreset(draft.preset)
    }

    LaunchedEffect(editState, app.packageName) {
        val payload = ModifierPresetCodec.encodeDraft(editState.toConfig(app))
        delay(500)
        withContext(Dispatchers.IO) { draftStore.save(payload) }
    }

    val activityCatalog = remember { ActivityCatalog(context) }
    var activities by remember(app.packageName) { mutableStateOf<List<TargetActivity>>(emptyList()) }
    var showActivityPicker by remember(app.packageName) { mutableStateOf(false) }
    var injectionPlan by remember(app.packageName) { mutableStateOf<List<InjectionPlanEntry>>(emptyList()) }

    LaunchedEffect(app.packageName) {
        val loaded = withContext(Dispatchers.IO) { activityCatalog.load(app.packageName) }
        activities = loaded
        if (editState.targetActivities.isEmpty()) {
            loaded.firstOrNull { it.launcher }?.let { launcher ->
                editState = editState.copy(targetActivities = listOf(launcher.className))
            }
        }
    }

    LaunchedEffect(editState.targetActivities, editState.injectAllActivities, app.apkPath) {
        val targets = editState.targetActivities
        if (targets.isEmpty()) {
            injectionPlan = emptyList()
            return@LaunchedEffect
        }
        injectionPlan = withContext(Dispatchers.IO) {
            InjectionInspector.inspect(File(app.apkPath), targets)
        }
    }

    if (showActivityPicker) {
        ActivityPickerDialog(
            activities = activities,
            selected = editState.targetActivities,
            plan = injectionPlan,
            onDismiss = { showActivityPicker = false },
            onConfirm = { picked ->
                editState = editState.copy(targetActivities = picked)
                showActivityPicker = false
            }
        )
    }

    var isProcessing by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var progressText by remember { mutableStateOf("") }
    var packageNameInstalled by remember { mutableStateOf(false) }

    val trimmedPackageName = editState.newPackageName.trim()
    val packageFormatInvalid = trimmedPackageName.isNotBlank() &&
        !ClonePackageNames.isValid(trimmedPackageName)
    val packageNameError = when {
        packageFormatInvalid -> Strings.packageNameInvalidFormat
        packageNameInstalled -> Strings.appModifierPackageInUse
        else -> null
    }

    LaunchedEffect(trimmedPackageName, packageFormatInvalid) {
        packageNameInstalled = false
        if (trimmedPackageName.isBlank() || packageFormatInvalid) return@LaunchedEffect
        delay(250)
        packageNameInstalled = withContext(Dispatchers.IO) {
            runCatching {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(
                        trimmedPackageName,
                        android.content.pm.PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(trimmedPackageName, 0)
                }
            }.isSuccess
        }
    }

    fun update(transform: AppModifierEditState.() -> AppModifierEditState) {
        editState = editState.transform()
    }

    val splashImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                val savedPath = SplashStorage.saveMediaFromUri(context, it, isVideo = false)
                if (savedPath != null) {
                    update {
                        copy(
                            splashEnabled = true,
                            splashConfig = splashConfig.copy(
                                type = SplashType.IMAGE,
                                mediaPath = savedPath
                            ),
                            splashMediaUri = Uri.fromFile(File(savedPath))
                        )
                    }
                }
            }
        }
    }
    var presetStatus by remember { mutableStateOf<String?>(null) }

    val presetExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            scope.launch {
                presetStatus = try {
                    val text = ModifierPresetCodec.encode(editState.toConfig(app))
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(it)?.use { stream ->
                            stream.write(text.toByteArray(Charsets.UTF_8))
                        } ?: error("stream")
                    }
                    StringsF.presetExported
                } catch (error: Exception) {
                    StringsF.presetExportFailed
                }
            }
        }
    }

    val presetImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            scope.launch {
                presetStatus = try {
                    val text = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(it)?.use { stream ->
                            stream.readBytes().toString(Charsets.UTF_8)
                        }
                    }
                    val preset = text?.let { payload -> ModifierPresetCodec.decode(payload) }
                    if (preset == null) {
                        StringsF.presetInvalid
                    } else {
                        update { applyPreset(preset) }
                        StringsF.presetImported
                    }
                } catch (error: Exception) {
                    StringsF.presetInvalid
                }
            }
        }
    }

    val splashLogoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                val savedPath = SplashStorage.saveMediaFromUri(context, it, isVideo = false)
                if (savedPath != null) {
                    update {
                        copy(
                            splashConfig = splashConfig.copy(logoPath = savedPath)
                        )
                    }
                }
            }
        }
    }
    val buttonIconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    ButtonIconStorage.saveFromUri(context, it)
                }
                if (saved != null) {
                    update { copy(buttonDesign = buttonDesign.copy(iconPath = saved)) }
                }
            }
        }
    }

    val splashVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                val savedPath = SplashStorage.saveMediaFromUri(context, it, isVideo = true)
                if (savedPath != null) {
                    update {
                        copy(
                            splashEnabled = true,
                            splashConfig = splashConfig.copy(
                                type = SplashType.VIDEO,
                                mediaPath = savedPath,
                                videoStartMs = 0L,
                                videoEndMs = 5000L,
                                videoDurationMs = 0L
                            ),
                            splashMediaUri = Uri.fromFile(File(savedPath))
                        )
                    }
                }
            }
        }
    }

    fun runClone() {
        if (editState.newAppName.isBlank() || isProcessing || packageNameError != null) return
        val chosenPackage = trimmedPackageName.ifBlank { defaultClonePackage }
        isProcessing = true
        scope.launch {
            try {
                val result = appCloner.cloneAndInstall(
                    editState.copy(newPackageName = chosenPackage).toConfig(app)
                ) { p, t ->
                    progress = p
                    progressText = t
                }
                isProcessing = false
                onResult(result)
            } catch (e: Exception) {
                isProcessing = false
                onResult(AppModifyResult.Error(e.message ?: Strings.failed))
            }
        }
    }

    val preflightIssues = ModifyPreflight.check(
        appName = editState.newAppName,
        packageName = trimmedPackageName,
        packageInstalled = packageNameInstalled,
        activationEnabled = editState.activationEnabled,
        activationRequireEveryTime = editState.activationRequireEveryTime,
        codes = editState.activationCodes,
        remoteEnabled = editState.activationRemoteConfig.enabled,
        splashEnabled = editState.splashEnabled,
        splashMediaPath = editState.splashConfig.mediaPath,
        announcementEnabled = editState.announcementEnabled,
        announcementTitle = editState.announcement.title,
        announcementShowOnLaunch = editState.announcement.schedule.showOnLaunch,
        announcementShowOnNoNetwork = editState.announcement.schedule.showOnNoNetwork
    )
    val preflightBlocked = ModifyPreflight.hasErrors(preflightIssues)

    val hasCustomIcon = editState.newIconPath != null
    val cloneBlockedReason = if (app.hasSplitApks) {
        Strings.appModifierSplitApkUnsupported
    } else {
        null
    }
    val canClone = cloneBlockedReason == null
    val nameReady = editState.newAppName.isNotBlank()

    WtaCreateFlowScaffold(
        title = Strings.modifyApp,
        onBack = if (isProcessing) {
            { }
        } else {
            onBack
        },
        bottomBar = {
            AppModifyBottomBar(
                isProcessing = isProcessing,
                progress = progress,
                progressText = progressText,
                canClone = canClone,
                cloneBlockedReason = cloneBlockedReason,
                actionEnabled = nameReady && !isProcessing && canClone && packageNameError == null && !preflightBlocked,
                onPrimary = { runClone() }
            )
        }
    ) {
        WtaCreateFlowSection(title = Strings.appModifierIdentitySection) {
            IdentityPreviewCard(
                original = app,
                newName = editState.newAppName.ifBlank { app.appName },
                newPackageName = trimmedPackageName.ifBlank { defaultClonePackage },
                hasCustomIcon = hasCustomIcon
            )

            BasicInfoCard(
                editState = editState,
                packageNameError = packageNameError,
                onNameChange = { update { copy(newAppName = it) } },
                onPackageNameChange = { update { copy(newPackageName = it) } },
                onPickFromLibrary = { path ->
                    update { copy(newIconPath = path) }
                },
                onResetIcon = {
                    update { copy(newIconPath = null) }
                }
            )
        }

        WtaCreateFlowSection(title = Strings.appConfig) {
            ActivationCodeCard(
                enabled = editState.activationEnabled,
                activationCodes = editState.activationCodes,
                requireEveryTime = editState.activationRequireEveryTime,
                trialDays = editState.activationTrialDays,
                validDays = editState.activationValidDays,
                dialogConfig = editState.activationDialogConfig,
                remoteConfig = editState.activationRemoteConfig,
                onEnabledChange = { update { copy(activationEnabled = it) } },
                onCodesChange = { update { copy(activationCodes = it) } },
                onRequireEveryTimeChange = { update { copy(activationRequireEveryTime = it) } },
                onTrialDaysChange = { update { copy(activationTrialDays = it) } },
                onValidDaysChange = { update { copy(activationValidDays = it) } },
                onDialogConfigChange = { update { copy(activationDialogConfig = it) } },
                onRemoteConfigChange = { update { copy(activationRemoteConfig = it) } }
            )

            AnnouncementCard(
                enabled = editState.announcementEnabled,
                announcement = editState.announcement,
                onEnabledChange = { update { copy(announcementEnabled = it) } },
                onAnnouncementChange = { update { copy(announcement = it) } }
            )

            FloatingButtonCard(
                enabled = editState.floatingButtonEnabled,
                sizeDp = editState.floatingButtonSizeDp,
                opacity = editState.floatingButtonOpacity,
                onEnabledChange = { update { copy(floatingButtonEnabled = it) } },
                onSizeChange = { update { copy(floatingButtonSizeDp = it) } },
                onOpacityChange = { update { copy(floatingButtonOpacity = it) } }
            )

            ButtonLockCard(
                spec = editState.modder,
                enabled = editState.floatingButtonEnabled,
                onChange = { update { copy(modder = it) } }
            )

            ButtonScheduleCard(
                spec = editState.modder,
                enabled = editState.floatingButtonEnabled,
                onChange = { update { copy(modder = it) } }
            )

            SplashScreenCard(
                enabled = editState.splashEnabled,
                splashConfig = editState.splashConfig,
                splashMediaUri = editState.splashMediaUri,
                savedSplashPath = editState.splashConfig.mediaPath,
                onEnabledChange = { update { copy(splashEnabled = it) } },
                onSelectImage = { splashImagePickerLauncher.launch("image/*") },
                onSelectVideo = { splashVideoPickerLauncher.launch("video/*") },
                onDurationChange = { duration ->
                    update { copy(splashConfig = splashConfig.copy(duration = duration)) }
                },
                onClickToSkipChange = { skip ->
                    update { copy(splashConfig = splashConfig.copy(clickToSkip = skip)) }
                },
                onShowCountdownChange = { show ->
                    update { copy(splashConfig = splashConfig.copy(showCountdown = show)) }
                },
                onOrientationChange = { orientation ->
                    update { copy(splashConfig = splashConfig.copy(orientation = orientation)) }
                },
                onFillScreenChange = { fill ->
                    update { copy(splashConfig = splashConfig.copy(fillScreen = fill)) }
                },
                onEnableAudioChange = { audio ->
                    update { copy(splashConfig = splashConfig.copy(enableAudio = audio)) }
                },
                onVideoTrimChange = { start, end, total ->
                    update {
                        copy(
                            splashConfig = splashConfig.copy(
                                videoStartMs = start,
                                videoEndMs = end,
                                videoDurationMs = total
                            )
                        )
                    }
                },
                onBackgroundColorChange = { color ->
                    update { copy(splashConfig = splashConfig.copy(backgroundColor = color)) }
                },
                onGradientEndColorChange = { color ->
                    update { copy(splashConfig = splashConfig.copy(gradientEndColor = color)) }
                },
                onCaptionChange = { text ->
                    update { copy(splashConfig = splashConfig.copy(captionText = text)) }
                },
                onSkipTextChange = { text ->
                    update { copy(splashConfig = splashConfig.copy(skipText = text)) }
                },
                onSelectLogo = { splashLogoPickerLauncher.launch("image/*") },
                onClearLogo = {
                    update { copy(splashConfig = splashConfig.copy(logoPath = null)) }
                },
                onLogoSizeChange = { percent ->
                    update { copy(splashConfig = splashConfig.copy(logoSizePercent = percent)) }
                },
                onLogoPositionChange = { position ->
                    update { copy(splashConfig = splashConfig.copy(logoPosition = position)) }
                },
                onClearMedia = {
                    update {
                        copy(
                            splashEnabled = false,
                            splashConfig = splashConfig.copy(
                                mediaPath = null,
                                videoStartMs = 0L,
                                videoEndMs = 5000L,
                                videoDurationMs = 0L
                            ),
                            splashMediaUri = null
                        )
                    }
                }
            )

            ModifierPresetCard(
                onExport = { presetExportLauncher.launch("app-modifier-preset.json") },
                onImport = { presetImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                status = presetStatus
            )

            ModifyReviewCard(issues = preflightIssues)

            WtaStatusBanner(
                message = Strings.cloneInstallWarning,
                tone = WtaStatusTone.Warning
            )
        }

        WtaCreateFlowSection(title = Strings.appModifierInjectSection) {
            InjectionScopeCard(
                activities = activities,
                selected = editState.targetActivities,
                allActivities = editState.injectAllActivities,
                plan = injectionPlan,
                buttonEnabled = editState.floatingButtonEnabled,
                onPick = { showActivityPicker = true },
                onAllChange = { update { copy(injectAllActivities = it) } }
            )

            ButtonDesignCard(
                design = editState.buttonDesign,
                enabled = editState.floatingButtonEnabled,
                onDesignChange = { update { copy(buttonDesign = it) } },
                onPickIcon = { buttonIconPickerLauncher.launch("image/*") },
                onClearIcon = { update { copy(buttonDesign = buttonDesign.copy(iconPath = null)) } }
            )

            ButtonBehaviorCard(
                behavior = editState.modder.behavior,
                enabled = editState.floatingButtonEnabled,
                onChange = { behavior ->
                    update { copy(modder = modder.copy(behavior = behavior)) }
                }
            )

            ButtonActionsCard(
                spec = editState.modder,
                enabled = editState.floatingButtonEnabled,
                onChange = { spec -> update { copy(modder = spec) } }
            )

            ModderPreviewCard(
                design = editState.buttonDesign,
                behavior = editState.modder.behavior,
                spec = editState.modder,
                onGesture = { event -> previewGesture = event }
            )

            InjectionReviewCard(injectionPlan)
        }
    }
}

@Composable
private fun ModifierPresetCard(
    onExport: () -> Unit,
    onImport: () -> Unit,
    status: String?
) {
    WtaCard(tone = WtaCardTone.Surface, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                StringsF.presetTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (LocalShowDescriptions.current) {
                Text(
                    StringsF.presetHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExport, modifier = Modifier.weight(1f)) {
                    Text(StringsF.presetExport)
                }
                OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f)) {
                    Text(StringsF.presetImport)
                }
            }
            if (status != null) {
                Text(
                    status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ModifyReviewCard(issues: List<PreflightIssue>) {
    val errors = issues.count { it.severity == PreflightSeverity.ERROR }
    WtaCard(tone = WtaCardTone.Surface, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                StringsF.reviewTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (issues.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(StringsF.reviewOk, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                issues.forEach { issue ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (issue.severity == PreflightSeverity.ERROR) {
                                Icons.Outlined.Warning
                            } else {
                                Icons.Outlined.Info
                            },
                            contentDescription = null,
                            tint = if (issue.severity == PreflightSeverity.ERROR) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            preflightMessage(issue),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (errors > 0) {
                    Text(
                        StringsF.reviewBlockedByErrors,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

private fun preflightMessage(issue: PreflightIssue): String = when (issue.code) {
    PreflightCode.NAME_MISSING -> StringsF.reviewIssueNameMissing
    PreflightCode.PACKAGE_INVALID -> StringsF.reviewIssuePackageInvalid
    PreflightCode.PACKAGE_IN_USE -> StringsF.reviewIssuePackageInUse
    PreflightCode.ACTIVATION_NO_CODES -> StringsF.reviewIssueActivationNoCodes
    PreflightCode.ACTIVATION_DUPLICATE_CODES -> StringsF.reviewIssueDuplicateCodes(issue.count)
    PreflightCode.ACTIVATION_EXPIRED_CODES -> StringsF.reviewIssueExpiredCodes(issue.count)
    PreflightCode.ACTIVATION_INVALID_WINDOW -> StringsF.reviewIssueInvalidWindow(issue.count)
    PreflightCode.ACTIVATION_TIME_LIMIT_MISSING -> StringsF.reviewIssueTimeLimitMissing(issue.count)
    PreflightCode.ACTIVATION_USAGE_LIMIT_MISSING -> StringsF.reviewIssueUsageLimitMissing(issue.count)
    PreflightCode.ACTIVATION_USAGE_LIMIT_WITH_EVERY_TIME -> StringsF.reviewIssueUsageLimitEveryTime(issue.count)
    PreflightCode.SPLASH_NO_MEDIA -> StringsF.reviewIssueSplashNoMedia
    PreflightCode.ANNOUNCEMENT_NO_TITLE -> StringsF.reviewIssueAnnouncementNoTitle
    PreflightCode.ANNOUNCEMENT_NEVER_SHOWN -> StringsF.reviewIssueAnnouncementNeverShown
}

@Composable
private fun IdentityPreviewCard(
    original: InstalledAppInfo,
    newName: String,
    newPackageName: String,
    hasCustomIcon: Boolean
) {
    WtaCard(tone = WtaCardTone.Highlighted, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = Strings.appModifierPreviewTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IdentitySide(
                    label = Strings.originalApp,
                    name = original.appName,
                    packageName = original.packageName,
                    icon = { AppIconBox(app = original, size = 52.dp) },
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IdentitySide(
                    label = Strings.appModifierNewIdentity,
                    name = newName,
                    packageName = newPackageName,
                    icon = {
                        if (hasCustomIcon) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(WtaRadius.IconPlate))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        } else {
                            AppIconBox(app = original, size = 52.dp)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun IdentitySide(
    label: String,
    name: String,
    packageName: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = packageName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BasicInfoCard(
    editState: AppModifierEditState,
    packageNameError: String?,
    onNameChange: (String) -> Unit,
    onPackageNameChange: (String) -> Unit,
    onPickFromLibrary: (String) -> Unit,
    onResetIcon: () -> Unit
) {
    WtaCard(tone = WtaCardTone.Surface, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            IconPickerWithLibrary(
                iconPath = editState.newIconPath,
                onSelectFromLibrary = onPickFromLibrary
            )

            if (editState.newIconPath != null) {
                TextButton(
                    onClick = onResetIcon,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Outlined.Refresh, null, Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(Strings.useOriginalIcon, style = MaterialTheme.typography.labelMedium)
                }
            }

            AppNameTextFieldSimple(
                value = editState.newAppName,
                onValueChange = onNameChange
            )

            WtaTextField(
                    value = editState.newPackageName,
                    onValueChange = onPackageNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = Strings.customPackageName,
                    placeholder = Strings.apkPackageNamePlaceholder,
                    supportingText = packageNameError
                        ?: Strings.packageNameHint.takeIf { LocalShowDescriptions.current },
                    isError = packageNameError != null,
                    singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    autoCorrectEnabled = false
                )
            )
        }
    }
}

@Composable
private fun AppModifyBottomBar(
    isProcessing: Boolean,
    progress: Int,
    progressText: String,
    canClone: Boolean,
    cloneBlockedReason: String?,
    actionEnabled: Boolean,
    onPrimary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedVisibility(
                visible = isProcessing,
                enter = WtaExpandIn,
                exit = WtaShrinkOut
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        gapSize = ProgressIndicatorDefaults.LinearIndicatorTrackGapSize
                    )
                    if (progressText.isNotBlank()) {
                        Text(
                            progressText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }

            val primaryText = if (isProcessing) Strings.appModifierWorking else Strings.cloneInstall

            WtaButton(
                onClick = onPrimary,
                text = primaryText,
                variant = WtaButtonVariant.Primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                enabled = actionEnabled,
                leadingIcon = if (isProcessing) null else Icons.Outlined.InstallMobile
            )

            if (!canClone) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        cloneBlockedReason ?: Strings.appModifierSplitApkUnsupported,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

internal fun installFailureMessage(result: ApkInstaller.Result): String = when (result) {
    ApkInstaller.Result.FileMissing -> Strings.installFileMissing
    ApkInstaller.Result.FileEmpty -> Strings.installFileEmpty
    ApkInstaller.Result.FileUnreadable -> Strings.installFileUnreadable
    ApkInstaller.Result.CorruptApk -> Strings.installApkCorrupt
    ApkInstaller.Result.PermissionDenied -> Strings.installPermissionDenied
    ApkInstaller.Result.NoInstaller -> Strings.installNoInstaller
    is ApkInstaller.Result.Failed -> "${Strings.installFailedDetail}: ${result.detail}"
    ApkInstaller.Result.Launched -> ""
}
