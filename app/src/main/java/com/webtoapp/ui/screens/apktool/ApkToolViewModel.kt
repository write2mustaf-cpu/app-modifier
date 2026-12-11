package com.webtoapp.ui.screens.apktool

import android.app.Application
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.webtoapp.core.apkeditor.ApkDetails
import com.webtoapp.core.apkeditor.ApkInspector
import com.webtoapp.core.apkeditor.ApkSource
import com.webtoapp.core.apkeditor.ApkSourceException
import com.webtoapp.core.apkeditor.ApkToolNotifications
import com.webtoapp.core.apkeditor.ApkSourceResolver
import com.webtoapp.core.apkeditor.BuildEngine
import com.webtoapp.core.apkeditor.BuildResult
import com.webtoapp.core.apkeditor.DiffLine
import com.webtoapp.core.apkeditor.EditorProject
import com.webtoapp.core.apkeditor.FileChange
import com.webtoapp.core.apkeditor.FileNode
import com.webtoapp.core.apkeditor.HexRow
import com.webtoapp.core.apkeditor.ImageInfo
import com.webtoapp.core.apkeditor.JavaDecompiler
import com.webtoapp.core.apkeditor.MediaTools
import com.webtoapp.core.apkeditor.ProjectFs
import com.webtoapp.core.apkeditor.ProjectStore
import com.webtoapp.core.apkeditor.SafePaths
import com.webtoapp.core.apkeditor.SearchHit
import com.webtoapp.core.apkeditor.StringEntry
import com.webtoapp.core.apkeditor.StringsFileInfo
import com.webtoapp.core.apkeditor.StringsTable
import com.webtoapp.core.apkeditor.TextTools
import com.webtoapp.core.apkeditor.UnpackEngine
import com.webtoapp.core.apkeditor.UnpackMode
import com.webtoapp.core.apkeditor.ValidationResult
import com.webtoapp.core.apkbuilder.ApkInstaller
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.core.apkbuilder.JarSigner
import com.webtoapp.core.logging.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class ApkToolRoute {
    HOME, INFO, UNPACKING, PROJECTS, BROWSER, EDITOR, STRINGS, IMAGE, HEX, JAVA, BUILD, CHANGES
}

data class InstalledAppEntry(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val splitCount: Int,
    val sizeBytes: Long
)

data class EditorTab(val path: String)

data class BuildUiState(
    val running: Boolean = false,
    val progress: Int = 0,
    val stage: String = "",
    val log: String = "",
    val success: Boolean? = null,
    val apkPath: String? = null,
    val message: String? = null,
    val errorPath: String? = null,
    val errorLine: Int? = null,
    val installed: Boolean = false
)

data class ApkToolUiState(
    val route: ApkToolRoute = ApkToolRoute.HOME,
    val installedApps: List<InstalledAppEntry> = emptyList(),
    val loadingApps: Boolean = false,
    val projects: List<EditorProject> = emptyList(),
    val pendingSource: ApkSource? = null,
    val details: ApkDetails? = null,
    val mode: UnpackMode = UnpackMode.FULL,
    val unpackProgress: Int = 0,
    val unpackStage: String = "",
    val unpackFiles: Int = 0,
    val project: EditorProject? = null,
    val tree: FileNode? = null,
    val expanded: Set<String> = emptySet(),
    val tabs: List<EditorTab> = emptyList(),
    val activeTab: String? = null,
    val editorText: String = "",
    val editorSavedText: String = "",
    val validation: ValidationResult? = null,
    val undoStack: List<String> = emptyList(),
    val redoStack: List<String> = emptyList(),
    val imageBytes: ByteArray? = null,
    val imageInfo: ImageInfo? = null,
    val hexRows: List<HexRow> = emptyList(),
    val hexOffset: Long = 0,
    val hexFileSize: Long = 0,
    val javaClasses: List<String> = emptyList(),
    val javaSource: String? = null,
    val javaLoading: Boolean = false,
    val stringsFiles: List<StringsFileInfo> = emptyList(),
    val stringsFile: String? = null,
    val stringsEntries: List<StringEntry> = emptyList(),
    val changes: List<FileChange> = emptyList(),
    val diff: List<DiffLine> = emptyList(),
    val diffPath: String? = null,
    val build: BuildUiState = BuildUiState(),
    val searchQuery: String = "",
    val searchHits: List<SearchHit> = emptyList(),
    val searching: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val recents: List<String> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class ApkToolViewModel(application: Application) : AndroidViewModel(application) {

    private companion object {
        const val TAG = "ApkToolViewModel"
        const val PREFS = "apk_tool_prefs"
        const val KEY_FAVORITES = "favorites"
        const val KEY_RECENTS = "recents"
        const val MAX_UNDO = 60
    }

    private val context = application.applicationContext
    private val store = ProjectStore(context)
    private val inspector = ApkInspector(context)
    private val unpackEngine = UnpackEngine(context)
    private val signer = JarSigner(context)
    private val javaDecompiler = JavaDecompiler()
    private val prefs = context.getSharedPreferences(PREFS, 0)

    private val _state = MutableStateFlow(
        ApkToolUiState(
            favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet(),
            recents = prefs.getString(KEY_RECENTS, "")?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        )
    )
    val state: StateFlow<ApkToolUiState> = _state.asStateFlow()

    private var unpackJob: Job? = null
    private var buildJob: Job? = null

    init {
        refreshProjects()
        loadInstalledApps()
    }

    fun refreshProjects() {
        viewModelScope.launch {
            val projects = store.list()
            _state.update { it.copy(projects = projects) }
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _state.update { it.copy(loadingApps = true) }
            val apps = withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                @Suppress("DEPRECATION")
                val resolved = pm.queryIntentActivities(intent, 0)
                resolved.mapNotNull { info ->
                    val appInfo = info.activityInfo?.applicationInfo ?: return@mapNotNull null
                    InstalledAppEntry(
                        label = appInfo.loadLabel(pm).toString(),
                        packageName = appInfo.packageName,
                        icon = runCatching { appInfo.loadIcon(pm) }.getOrNull(),
                        splitCount = appInfo.splitSourceDirs?.size ?: 0,
                        sizeBytes = File(appInfo.sourceDir).length()
                    )
                }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
            }
            _state.update { it.copy(installedApps = apps, loadingApps = false) }
        }
    }

    fun pickFile(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                val source = ApkSourceResolver.fromUri(context, uri)
                val details = inspector.inspect(source.baseApk, source.apkFiles.drop(1))
                _state.update {
                    it.copy(pendingSource = source, details = details, route = ApkToolRoute.INFO, busy = false)
                }
            } catch (e: Exception) {
                AppLogger.e(TAG, "cannot read the selected apk", e)
                _state.update { it.copy(busy = false, error = e.message ?: "cannot read the selected apk") }
            }
        }
    }

    fun pickInstalled(packageName: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            try {
                val source = ApkSourceResolver.fromInstalled(context, packageName)
                val details = inspector.inspect(source.baseApk, source.apkFiles.drop(1))
                _state.update {
                    it.copy(pendingSource = source, details = details, route = ApkToolRoute.INFO, busy = false)
                }
            } catch (e: Exception) {
                AppLogger.e(TAG, "cannot read the installed app", e)
                _state.update { it.copy(busy = false, error = e.message ?: "cannot read the installed app") }
            }
        }
    }

    fun setMode(mode: UnpackMode) = _state.update { it.copy(mode = mode) }

    fun startUnpack() {
        val current = _state.value
        val source = current.pendingSource ?: return
        val details = current.details
        val mode = current.mode
        unpackJob = viewModelScope.launch {
            ApkToolNotifications.start(context, StringsF.apkToolUnpacking)
            _state.update {
                it.copy(
                    route = ApkToolRoute.UNPACKING,
                    unpackProgress = 0,
                    unpackStage = "prepare",
                    unpackFiles = 0,
                    error = null
                )
            }
            try {
                val project = store.create(
                    name = details?.label?.takeIf { label -> label.isNotBlank() } ?: source.label,
                    packageName = details?.packageName ?: "",
                    versionName = details?.versionName ?: "",
                    sourceLabel = source.label,
                    mode = mode,
                    splitCount = source.apkFiles.size - 1
                )
                store.duplicateSource(project, source.baseApk)
                val work = unpackEngine.unpack(source, store.projectDir(project), mode) { progress ->
                    _state.update {
                        it.copy(
                            unpackProgress = progress.percent,
                            unpackStage = progress.stage,
                            unpackFiles = progress.fileCount
                        )
                    }
                    ApkToolNotifications.update(context, "${progress.stage} · ${progress.fileCount}", progress.percent)
                }
                store.save(project)
                _state.update {
                    it.copy(
                        project = project,
                        route = ApkToolRoute.BROWSER,
                        tree = ProjectFs.tree(work),
                        changes = emptyList(),
                        pendingSource = null
                    )
                }
                refreshProjects()
            } catch (e: CancellationException) {
                _state.update { it.copy(route = ApkToolRoute.INFO, unpackStage = "cancelled") }
                throw e
            } catch (e: Throwable) {
                AppLogger.e(TAG, "unpack failed", e)
                val detail = "${e.javaClass.simpleName}: ${e.message ?: ""}" +
                    (e.cause?.let { " / ${it.javaClass.simpleName}: ${it.message ?: ""}" } ?: "")
                _state.update { it.copy(route = ApkToolRoute.INFO, error = detail) }
            } finally {
                ApkToolNotifications.finish(context)
            }
        }
    }

    fun cancelUnpack() {
        unpackJob?.cancel()
        _state.update { it.copy(route = ApkToolRoute.INFO, unpackProgress = 0) }
    }

    fun openProject(project: EditorProject) {
        viewModelScope.launch {
            val touched = store.touch(project)
            val work = store.workDir(touched)
            _state.update {
                it.copy(
                    project = touched,
                    route = ApkToolRoute.BROWSER,
                    tree = if (work.exists()) ProjectFs.tree(work) else null,
                    changes = store.changedFiles(touched),
                    tabs = emptyList(),
                    activeTab = null
                )
            }
        }
    }

    fun closeProject() = _state.update {
        it.copy(
            project = null,
            tree = null,
            route = ApkToolRoute.HOME,
            tabs = emptyList(),
            activeTab = null,
            changes = emptyList()
        )
    }

    fun deleteProject(project: EditorProject) {
        viewModelScope.launch {
            store.delete(project)
            refreshProjects()
            _state.update {
                if (it.project?.id == project.id) it.copy(project = null, route = ApkToolRoute.HOME) else it
            }
        }
    }

    fun toggleProjectFavorite(project: EditorProject) {
        viewModelScope.launch {
            store.setFavorite(project, !project.favorite)
            refreshProjects()
        }
    }

    fun toggleExpanded(path: String) = _state.update {
        val expanded = it.expanded.toMutableSet()
        if (!expanded.add(path)) expanded.remove(path)
        it.copy(expanded = expanded)
    }

    fun openFile(path: String) {
        val project = _state.value.project ?: return
        val work = store.workDir(project)
        val name = path.substringAfterLast('/')
        val tabs = _state.value.tabs.toMutableList()
        if (tabs.none { it.path == path }) tabs += EditorTab(path)
        pushRecent(path)
        when {
            ProjectFs.isTextFile(name) -> loadText(work, path, tabs)
            ProjectFs.isImageFile(name) -> loadImage(work, path, tabs)
            else -> loadHex(work, path, tabs, 0)
        }
    }

    private fun loadText(work: File, path: String, tabs: List<EditorTab>) {
        viewModelScope.launch {
            try {
                val text = ProjectFs.readText(work, path)
                val validation = TextTools.validate(path.substringAfterLast('/'), text)
                _state.update {
                    it.copy(
                        route = ApkToolRoute.EDITOR,
                        tabs = tabs,
                        activeTab = path,
                        editorText = text,
                        editorSavedText = text,
                        validation = validation,
                        undoStack = emptyList(),
                        redoStack = emptyList(),
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    private fun loadImage(work: File, path: String, tabs: List<EditorTab>) {
        viewModelScope.launch {
            try {
                val bytes = ProjectFs.readBytes(work, path, 24L * 1024 * 1024)
                _state.update {
                    it.copy(
                        route = ApkToolRoute.IMAGE,
                        tabs = tabs,
                        activeTab = path,
                        imageBytes = bytes,
                        imageInfo = MediaTools.imageInfo(bytes),
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    private fun loadHex(work: File, path: String, tabs: List<EditorTab>, offset: Long) {
        viewModelScope.launch {
            val file = File(work, path)
            val rows = withContext(Dispatchers.IO) { MediaTools.hexPage(file, offset) }
            _state.update {
                it.copy(
                    route = ApkToolRoute.HEX,
                    tabs = tabs,
                    activeTab = path,
                    hexRows = rows,
                    hexOffset = offset,
                    hexFileSize = file.length(),
                    error = null
                )
            }
        }
    }

    fun hexNext() {
        val current = _state.value
        val project = current.project ?: return
        val path = current.activeTab ?: return
        loadHex(store.workDir(project), path, current.tabs, current.hexOffset + 512)
    }

    fun hexPrevious() {
        val current = _state.value
        val project = current.project ?: return
        val path = current.activeTab ?: return
        loadHex(store.workDir(project), path, current.tabs, (current.hexOffset - 512).coerceAtLeast(0))
    }

    fun selectTab(path: String) {
        if (path == _state.value.activeTab) return
        openFile(path)
    }

    fun closeTab(path: String) {
        _state.update { state ->
            val tabs = state.tabs.filterNot { it.path == path }
            val active = if (state.activeTab == path) tabs.lastOrNull()?.path else state.activeTab
            state.copy(tabs = tabs, activeTab = active)
        }
    }

    fun updateEditorText(text: String) = _state.update { state ->
        val undo = (state.undoStack + state.editorText).takeLast(MAX_UNDO)
        val validation = TextTools.validate(state.activeTab?.substringAfterLast('/') ?: "", text)
        state.copy(editorText = text, undoStack = undo, redoStack = emptyList(), validation = validation)
    }

    fun undo() = _state.update { state ->
        val previous = state.undoStack.lastOrNull() ?: return@update state
        state.copy(
            editorText = previous,
            undoStack = state.undoStack.dropLast(1),
            redoStack = (state.redoStack + state.editorText).takeLast(MAX_UNDO)
        )
    }

    fun redo() = _state.update { state ->
        val next = state.redoStack.lastOrNull() ?: return@update state
        state.copy(
            editorText = next,
            redoStack = state.redoStack.dropLast(1),
            undoStack = (state.undoStack + state.editorText).takeLast(MAX_UNDO)
        )
    }

    fun saveEditor() {
        val current = _state.value
        val project = current.project ?: return
        val path = current.activeTab ?: return
        viewModelScope.launch {
            try {
                val validation = TextTools.validate(path.substringAfterLast('/'), current.editorText)
                if (validation != null && !validation.ok) {
                    _state.update { it.copy(validation = validation, error = validation.message) }
                    return@launch
                }
                store.backupBeforeWrite(project, path)
                ProjectFs.writeText(store.workDir(project), path, current.editorText)
                _state.update {
                    it.copy(
                        editorSavedText = current.editorText,
                        changes = store.changedFiles(project),
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun openStringsTable() {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            val work = store.workDir(project)
            val files = withContext(Dispatchers.IO) { StringsTable.listFiles(work) }
            val first = files.firstOrNull { it.locale == "default" } ?: files.firstOrNull()
            val entries = first?.let { withContext(Dispatchers.IO) { StringsTable.read(work, it.relativePath) } }
                ?: emptyList()
            _state.update {
                it.copy(
                    route = ApkToolRoute.STRINGS,
                    stringsFiles = files,
                    stringsFile = first?.relativePath,
                    stringsEntries = entries
                )
            }
        }
    }

    fun selectStringsFile(relativePath: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            val entries = withContext(Dispatchers.IO) { StringsTable.read(store.workDir(project), relativePath) }
            _state.update { it.copy(stringsFile = relativePath, stringsEntries = entries) }
        }
    }

    fun updateStringEntry(name: String, value: String) = _state.update { state ->
        state.copy(stringsEntries = state.stringsEntries.map { if (it.name == name) it.copy(value = value) else it })
    }

    fun saveStrings() {
        val current = _state.value
        val project = current.project ?: return
        val file = current.stringsFile ?: return
        viewModelScope.launch {
            try {
                store.backupBeforeWrite(project, file)
                withContext(Dispatchers.IO) { StringsTable.write(store.workDir(project), file, current.stringsEntries) }
                _state.update { it.copy(changes = store.changedFiles(project), error = null) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun addTranslation(locale: String) {
        val current = _state.value
        val project = current.project ?: return
        viewModelScope.launch {
            try {
                val work = store.workDir(project)
                val relative = "res/values-$locale/strings.xml"
                store.backupBeforeWrite(project, relative)
                withContext(Dispatchers.IO) {
                    StringsTable.addLocale(work, locale, current.stringsEntries.map { StringEntry(it.name, "") })
                }
                val files = withContext(Dispatchers.IO) { StringsTable.listFiles(work) }
                val entries = withContext(Dispatchers.IO) { StringsTable.read(work, relative) }
                _state.update {
                    it.copy(
                        stringsFiles = files,
                        stringsFile = relative,
                        stringsEntries = entries,
                        changes = store.changedFiles(project)
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun replaceImage(bytes: ByteArray) {
        val current = _state.value
        val project = current.project ?: return
        val path = current.activeTab ?: return
        viewModelScope.launch {
            try {
                store.backupBeforeWrite(project, path)
                MediaTools.replaceImageSameSize(store.workDir(project), path, bytes)
                val refreshed = ProjectFs.readBytes(store.workDir(project), path, 24L * 1024 * 1024)
                _state.update {
                    it.copy(
                        imageBytes = refreshed,
                        imageInfo = MediaTools.imageInfo(refreshed),
                        changes = store.changedFiles(project),
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun loadJavaClasses() {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            _state.update { it.copy(javaLoading = true, route = ApkToolRoute.JAVA) }
            try {
                val classes = javaDecompiler.classNames(sourceApkForDecompile(project))
                _state.update { it.copy(javaClasses = classes, javaLoading = false) }
            } catch (e: Throwable) {
                _state.update { it.copy(javaLoading = false, error = "${e.javaClass.simpleName}: ${e.message}") }
            }
        }
    }

    fun openJavaClass(className: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            _state.update { it.copy(javaLoading = true) }
            try {
                val source = javaDecompiler.decompile(sourceApkForDecompile(project), className)
                _state.update { it.copy(javaSource = source, javaLoading = false) }
            } catch (e: Throwable) {
                _state.update { it.copy(javaLoading = false, error = "${e.javaClass.simpleName}: ${e.message}") }
            }
        }
    }

    fun closeJavaSource() = _state.update { it.copy(javaSource = null) }

    private fun sourceApkForDecompile(project: EditorProject): File {
        val original = store.sourceApk(project)
        return if (original.exists()) original else File(store.workDir(project), "classes.dex")
    }

    fun setSearchQuery(query: String) = _state.update { it.copy(searchQuery = query) }

    fun search(useRegex: Boolean, caseSensitive: Boolean) {
        val current = _state.value
        val project = current.project ?: return
        if (current.searchQuery.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(searching = true) }
            val hits = ProjectFs.search(store.workDir(project), current.searchQuery, useRegex, caseSensitive)
            _state.update { it.copy(searchHits = hits, searching = false) }
        }
    }

    fun replaceAll(useRegex: Boolean, caseSensitive: Boolean, replacement: String) {
        val current = _state.value
        val project = current.project ?: return
        viewModelScope.launch {
            try {
                val count = ProjectFs.replaceAll(
                    store.workDir(project),
                    current.searchQuery,
                    replacement,
                    useRegex,
                    caseSensitive
                ) { path -> store.backupBeforeWrite(project, path) }
                val hits = ProjectFs.search(store.workDir(project), current.searchQuery, useRegex, caseSensitive)
                _state.update {
                    it.copy(
                        searchHits = hits,
                        tree = ProjectFs.tree(store.workDir(project)),
                        changes = store.changedFiles(project),
                        message = count.toString()
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun openBuild() {
        val project = _state.value.project ?: return
        val built = project.builtApk?.let { path -> File(path).takeIf { it.exists() }?.absolutePath }
        _state.update {
            it.copy(
                route = ApkToolRoute.BUILD,
                build = BuildUiState(success = project.buildSucceeded, apkPath = built)
            )
        }
    }

    fun startBuild() {
        val current = _state.value
        val project = current.project ?: return
        if (buildJob?.isActive == true) return
        buildJob = viewModelScope.launch {
            _state.update { it.copy(build = BuildUiState(running = true, progress = 0, stage = "build")) }
            val details = current.details
            val result: BuildResult = try {
                BuildEngine(context, signer).build(
                    workDir = store.workDir(project),
                    frameworkDir = File(store.projectDir(project), "framework"),
                    outDir = store.outDir(project),
                    baseName = project.name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifEmpty { "app" },
                    targetSdk = details?.targetSdk?.takeIf { it > 0 } ?: 33,
                    minSdk = details?.minSdk?.takeIf { it > 0 } ?: 26,
                    sign = true,
                    onProgress = { progress, stage ->
                        _state.update { it.copy(build = it.build.copy(progress = progress, stage = stage)) }
                    }
                )
            } catch (e: Throwable) {
                AppLogger.e(TAG, "build crashed", e)
                BuildResult(false, null, e.stackTraceToString(), message = e.message)
            }
            val updated = project.copy(builtApk = result.apk?.absolutePath, buildSucceeded = result.success)
            store.save(updated)
            _state.update {
                it.copy(
                    project = updated,
                    build = BuildUiState(
                        running = false,
                        progress = 100,
                        stage = if (result.success) "done" else "failed",
                        log = result.log,
                        success = result.success,
                        apkPath = result.apk?.absolutePath,
                        message = result.message,
                        errorPath = result.errorPath,
                        errorLine = result.errorLine
                    ),
                    changes = store.changedFiles(updated)
                )
            }
            refreshProjects()
        }
    }

    fun cancelBuild() {
        buildJob?.cancel()
        _state.update { it.copy(build = it.build.copy(running = false, stage = "cancelled")) }
    }

    fun installBuilt() {
        val apkPath = _state.value.build.apkPath ?: return
        viewModelScope.launch {
            val result = ApkInstaller.install(context, File(apkPath))
            val launched = result == ApkInstaller.Result.Launched
            _state.update {
                it.copy(
                    build = it.build.copy(installed = launched),
                    message = when (result) {
                        ApkInstaller.Result.Launched -> null
                        ApkInstaller.Result.PermissionDenied -> StringsF.apkToolInstallPermission
                        is ApkInstaller.Result.Failed -> result.detail
                        else -> result.toString()
                    }
                )
            }
        }
    }

    fun openErrorLocation() {
        val current = _state.value
        val errorPath = current.build.errorPath ?: return
        val project = current.project ?: return
        val work = store.workDir(project)
        val relative = runCatching { SafePaths.relative(work, File(errorPath)) }
            .getOrElse { errorPath.substringAfter(work.absolutePath).trimStart('/') }
        val tabs = current.tabs.toMutableList()
        if (tabs.none { it.path == relative }) tabs += EditorTab(relative)
        loadText(work, relative, tabs)
    }

    fun openChanges() {
        val project = _state.value.project ?: return
        _state.update { it.copy(route = ApkToolRoute.CHANGES, changes = store.changedFiles(project)) }
    }

    fun showDiff(path: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            val diff = store.diff(project, path)
            _state.update { it.copy(diff = diff, diffPath = path) }
        }
    }

    fun restoreFile(path: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            val restored = store.restoreFile(project, path)
            _state.update {
                it.copy(
                    changes = store.changedFiles(project),
                    diff = if (it.diffPath == path) emptyList() else it.diff,
                    diffPath = if (it.diffPath == path) null else it.diffPath,
                    message = if (restored) null else "restore failed"
                )
            }
        }
    }

    fun exportFile(path: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            try {
                val source = File(store.workDir(project), path)
                val target = File(context.cacheDir, "share/${source.name}")
                target.parentFile?.mkdirs()
                withContext(Dispatchers.IO) { source.copyTo(target, overwrite = true) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "*/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, source.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    fun importFile(uri: Uri, targetDirectory: String) {
        val project = _state.value.project ?: return
        viewModelScope.launch {
            try {
                val work = store.workDir(project)
                val name = queryName(uri) ?: "imported.bin"
                val relative = if (targetDirectory.isBlank()) name else "$targetDirectory/$name"
                val target = SafePaths.resolve(work, relative)
                store.backupBeforeWrite(project, relative)
                withContext(Dispatchers.IO) {
                    SafePaths.ensureParent(target)
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        target.outputStream().use { output -> input.copyTo(output) }
                    }
                }
                _state.update { it.copy(tree = ProjectFs.tree(work), changes = store.changedFiles(project)) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    suspend fun importImageBytes(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw ApkSourceException("cannot read the selected image")
    }

    private fun queryName(uri: Uri): String? = runCatching {
        context.contentResolver
            .query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
    }.getOrNull()

    fun toggleFavorite(path: String) {
        val favorites = _state.value.favorites.toMutableSet()
        if (!favorites.add(path)) favorites.remove(path)
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
        _state.update { it.copy(favorites = favorites) }
    }

    private fun pushRecent(path: String) {
        val recents = (listOf(path) + _state.value.recents).distinct().take(20)
        prefs.edit().putString(KEY_RECENTS, recents.joinToString("\n")).apply()
        _state.update { it.copy(recents = recents) }
    }

    fun back() = _state.update { state ->
        when (state.route) {
            ApkToolRoute.HOME, ApkToolRoute.UNPACKING -> state
            ApkToolRoute.INFO -> state.copy(route = ApkToolRoute.HOME, pendingSource = null, details = null)
            ApkToolRoute.PROJECTS -> state.copy(route = ApkToolRoute.HOME)
            ApkToolRoute.BROWSER -> state
            else -> state.copy(route = ApkToolRoute.BROWSER)
        }
    }

    fun openProjects() = _state.update { it.copy(route = ApkToolRoute.PROJECTS) }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }

    fun lastCrashReport(): String? {
        val file = File(context.filesDir, "last_crash.txt")
        if (!file.exists()) return null
        return runCatching { file.readText() }.getOrNull()
    }

    fun clearCrashReport() {
        runCatching { File(context.filesDir, "last_crash.txt").delete() }
    }

    fun shareCrashReport() {
        val report = lastCrashReport() ?: return
        runCatching {
            val target = File(context.cacheDir, "share/last_crash.txt")
            target.parentFile?.mkdirs()
            target.writeText(report)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "last_crash.txt").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openInstallSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        javaDecompiler.close()
    }
}
