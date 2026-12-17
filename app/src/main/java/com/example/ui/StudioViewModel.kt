package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothUiState
import com.example.bluetooth.CutterBluetoothManager
import com.example.data.local.AppDatabase
import com.example.data.local.CutHistoryEntity
import com.example.data.local.DesignEntity
import com.example.data.local.StudioPreferences
import com.example.data.local.TutorialProgressEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.ConnectionState
import com.example.data.model.CutOperation
import com.example.data.model.DiscoveredMachine
import com.example.data.model.MatSize
import com.example.data.model.MaterialPreset
import com.example.data.model.StudioItem
import com.example.data.model.Tutorial
import com.example.data.repository.CraftRepository
import com.example.data.repository.MaterialPresets
import com.example.svg.BitmapVectorizer
import com.example.svg.BuiltInSvgLibrary
import com.example.svg.CompiledCutJob
import com.example.svg.CutCommandGenerator
import com.example.svg.SvgParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class TraceDraft(
    val uri: Uri,
    val title: String,
    val threshold: Int = 128,
    val invert: Boolean = false,
    val traceResult: BitmapVectorizer.TraceResult? = null,
    val isTracing: Boolean = false,
    val error: String? = null
)

data class StudioUiState(
    val items: List<StudioItem> = emptyList(),
    val selectedItemId: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val selectedMaterial: MaterialPreset = MaterialPresets.all.first(),
    val matSize: MatSize = MatSize.MAT_12X12,
    val fastMode: Boolean = false,
    val mirrorForHtv: Boolean = false,
    val copiesCount: Int = 1,
    val compiledCutJob: CompiledCutJob? = null,
    val showMakeItSheet: Boolean = false
) {
    val selectedItem: StudioItem?
        get() = items.firstOrNull { it.instanceId == selectedItemId }
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val prefsDataStore = UserPreferencesDataStore(application)
    private val repository = CraftRepository(application, database.craftDao(), prefsDataStore)
    val bluetoothManager = CutterBluetoothManager(application)

    val bluetoothState: StateFlow<BluetoothUiState> = bluetoothManager.uiState

    val preferences: StateFlow<StudioPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioPreferences())

    val allDesigns: StateFlow<List<DesignEntity>> = repository.allDesigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BuiltInSvgLibrary.all)

    val cutHistory: StateFlow<List<CutHistoryEntity>> = repository.cutHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tutorialProgress: StateFlow<Map<String, TutorialProgressEntity>> = repository.tutorialProgressMap
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val tutorials: List<Tutorial> = repository.tutorials

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()

    private val _sortOrder = MutableStateFlow("Featured")
    val sortOrder: StateFlow<String> = _sortOrder.asStateFlow()

    val filteredDesigns: StateFlow<List<DesignEntity>> = combine(
        allDesigns,
        _searchQuery,
        _selectedCategory,
        _favoritesOnly,
        _sortOrder
    ) { designs, query, cat, favOnly, sort ->
        val q = query.trim().lowercase()
        val matched = designs.filter { d ->
            val matchesCat = cat == "All" ||
                (cat == "Imported" && !d.isBuiltIn) ||
                d.category.equals(cat, ignoreCase = true)
            val matchesFav = !favOnly || d.isFavorite
            val matchesQuery = q.isEmpty() ||
                d.title.lowercase().contains(q) ||
                d.tags.lowercase().contains(q) ||
                d.description.lowercase().contains(q) ||
                d.recommendedMaterial.lowercase().contains(q) ||
                d.category.lowercase().contains(q)
            matchesCat && matchesFav && matchesQuery
        }
        when (sort) {
            "A–Z" -> matched.sortedBy { it.title.lowercase() }
            "Newest" -> matched.sortedByDescending { it.createdAt }
            else -> matched
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BuiltInSvgLibrary.all)

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _traceDraft = MutableStateFlow<TraceDraft?>(null)
    val traceDraft: StateFlow<TraceDraft?> = _traceDraft.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val undoStack = ArrayDeque<List<StudioItem>>()
    private val redoStack = ArrayDeque<List<StudioItem>>()

    init {
        viewModelScope.launch {
            repository.ensureBuiltInLibrarySeeded()
            val starter = BuiltInSvgLibrary.all.first()
            openDesignInStudio(starter, clearExisting = true, announce = false)
        }
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun setSortOrder(order: String) {
        _sortOrder.value = order
    }

    fun clearLibraryFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _favoritesOnly.value = false
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun toggleDesignFavorite(design: DesignEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(design.id, design.isFavorite)
        }
    }

    fun deleteImportedDesign(design: DesignEntity) {
        viewModelScope.launch {
            repository.deleteImportedDesign(design.id)
            _snackbarMessage.value = "Removed \"${design.title}\" from imports"
        }
    }

    fun openDesignByIdInStudio(designId: String) {
        viewModelScope.launch {
            val found = repository.getDesignById(designId)
                ?: BuiltInSvgLibrary.all.firstOrNull { it.id == designId }
            if (found != null) {
                openDesignInStudio(found, clearExisting = false, announce = true)
            }
        }
    }

    fun openDesignInStudio(
        design: DesignEntity,
        clearExisting: Boolean = false,
        announce: Boolean = true
    ) {
        val parsed = SvgParser.parse(design.svgContent).getOrElse {
            _snackbarMessage.value = "Unable to parse SVG: ${it.message}"
            return
        }
        val currentItems = if (clearExisting) emptyList() else _studioState.value.items
        if (!clearExisting && currentItems.isNotEmpty()) {
            pushUndo(currentItems)
        }
        val offsetStep = (currentItems.size % 4) * 0.65f
        val newItem = StudioItem(
            instanceId = UUID.randomUUID().toString().take(8),
            designId = design.id,
            title = design.title,
            svgContent = design.svgContent,
            parsedSvg = parsed,
            xInches = (1.5f + offsetStep).coerceIn(0.5f, 7.0f),
            yInches = (1.5f + offsetStep).coerceIn(0.5f, 7.0f),
            widthInches = design.defaultWidthIn.coerceIn(1f, 10f),
            heightInches = design.defaultHeightIn.coerceIn(1f, 10f)
        )
        val recommended = MaterialPresets.findByName(design.recommendedMaterial)
        _studioState.update {
            it.copy(
                items = currentItems + newItem,
                selectedItemId = newItem.instanceId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedMaterial = recommended,
                mirrorForHtv = recommended.recommendMirror
            )
        }
        if (announce) {
            _snackbarMessage.value = "Added \"${design.title}\" to Studio mat"
        }
    }

    fun selectItem(instanceId: String?) {
        _studioState.update { it.copy(selectedItemId = instanceId) }
    }

    fun moveSelectedItemBy(dxInches: Float, dyInches: Float, commitSnap: Boolean = false) {
        val curr = _studioState.value
        val target = curr.selectedItem ?: return
        val snap = preferences.value.snapToGrid
        val rawX = (target.xInches + dxInches).coerceIn(0.15f, (11.85f - target.widthInches).coerceAtLeast(0.2f))
        val rawY = (target.yInches + dyInches).coerceIn(0.15f, (11.85f - target.heightInches).coerceAtLeast(0.2f))
        val finalX = if (commitSnap && snap) snapQuarter(rawX) else rawX
        val finalY = if (commitSnap && snap) snapQuarter(rawY) else rawY
        updateSelectedItemNoHistory { it.copy(xInches = finalX, yInches = finalY) }
    }

    fun beginDragSnapshot() {
        pushUndo(_studioState.value.items)
    }

    fun updateSize(newWidth: Float? = null, newHeight: Float? = null) {
        val target = _studioState.value.selectedItem ?: return
        pushUndo(_studioState.value.items)
        val aspect = (target.widthInches / target.heightInches.coerceAtLeast(0.2f)).coerceIn(0.1f, 10f)
        val w: Float
        val h: Float
        if (newWidth != null) {
            w = newWidth.coerceIn(0.5f, 11.5f)
            h = if (target.lockAspectRatio) (w / aspect).coerceIn(0.5f, 11.5f) else target.heightInches
        } else if (newHeight != null) {
            h = newHeight.coerceIn(0.5f, 11.5f)
            w = if (target.lockAspectRatio) (h * aspect).coerceIn(0.5f, 11.5f) else target.widthInches
        } else {
            return
        }
        updateSelectedItemNoHistory {
            it.copy(
                widthInches = w,
                heightInches = h,
                xInches = it.xInches.coerceIn(0.15f, (11.85f - w).coerceAtLeast(0.2f)),
                yInches = it.yInches.coerceIn(0.15f, (11.85f - h).coerceAtLeast(0.2f))
            )
        }
    }

    fun setRotation(degrees: Float) {
        updateSelectedItemNoHistory { it.copy(rotationDegrees = ((degrees % 360f) + 360f) % 360f) }
    }

    fun rotateBy90() {
        val target = _studioState.value.selectedItem ?: return
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { it.copy(rotationDegrees = (target.rotationDegrees + 90f) % 360f) }
    }

    fun toggleFlipHorizontal() {
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { it.copy(flipHorizontal = !it.flipHorizontal) }
    }

    fun toggleFlipVertical() {
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { it.copy(flipVertical = !it.flipVertical) }
    }

    fun toggleAspectLock() {
        updateSelectedItemNoHistory { it.copy(lockAspectRatio = !it.lockAspectRatio) }
    }

    fun setOperation(operation: CutOperation) {
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { it.copy(operation = operation) }
    }

    fun setTintOverride(color: Color?) {
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { it.copy(tintOverride = color) }
    }

    fun toggleLayerVisibility(layerIndex: Int) {
        pushUndo(_studioState.value.items)
        updateSelectedItemNoHistory { item ->
            val updated = item.hiddenLayerIndices.toMutableSet()
            if (!updated.add(layerIndex)) updated.remove(layerIndex)
            item.copy(hiddenLayerIndices = updated)
        }
    }

    fun duplicateSelectedItem() {
        val curr = _studioState.value
        val target = curr.selectedItem ?: return
        pushUndo(curr.items)
        val clone = target.copy(
            instanceId = UUID.randomUUID().toString().take(8),
            xInches = (target.xInches + 0.5f).coerceIn(0.2f, (11.5f - target.widthInches).coerceAtLeast(0.2f)),
            yInches = (target.yInches + 0.5f).coerceIn(0.2f, (11.5f - target.heightInches).coerceAtLeast(0.2f))
        )
        _studioState.update {
            it.copy(
                items = it.items + clone,
                selectedItemId = clone.instanceId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun removeSelectedItem() {
        val curr = _studioState.value
        val target = curr.selectedItem ?: return
        pushUndo(curr.items)
        val remaining = curr.items.filterNot { it.instanceId == target.instanceId }
        _studioState.update {
            it.copy(
                items = remaining,
                selectedItemId = remaining.lastOrNull()?.instanceId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun clearMat() {
        val curr = _studioState.value
        if (curr.items.isEmpty()) return
        pushUndo(curr.items)
        _studioState.update {
            it.copy(
                items = emptyList(),
                selectedItemId = null,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _studioState.value.items
        redoStack.addLast(current)
        val prev = undoStack.removeLast()
        _studioState.update {
            it.copy(
                items = prev,
                selectedItemId = prev.lastOrNull()?.instanceId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _studioState.value.items
        undoStack.addLast(current)
        val next = redoStack.removeLast()
        _studioState.update {
            it.copy(
                items = next,
                selectedItemId = next.lastOrNull()?.instanceId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun openMakeItSheet() {
        val state = _studioState.value
        if (state.items.isEmpty()) {
            _snackbarMessage.value = "Add at least one SVG design to the mat before cutting."
            return
        }
        val compiled = CutCommandGenerator.compile(
            items = state.items,
            material = state.selectedMaterial,
            mirrorAllForHtv = state.mirrorForHtv,
            copies = state.copiesCount,
            matSize = state.matSize,
            fastMode = state.fastMode
        )
        bluetoothManager.resetCutState()
        _studioState.update { it.copy(compiledCutJob = compiled, showMakeItSheet = true) }
    }

    fun closeMakeItSheet() {
        bluetoothManager.abortCut()
        _studioState.update { it.copy(showMakeItSheet = false) }
    }

    fun setMatSize(matSize: MatSize) {
        _studioState.update { state ->
            val compiled = CutCommandGenerator.compile(
                items = state.items,
                material = state.selectedMaterial,
                mirrorAllForHtv = state.mirrorForHtv,
                copies = state.copiesCount,
                matSize = matSize,
                fastMode = state.fastMode
            )
            state.copy(matSize = matSize, compiledCutJob = compiled)
        }
    }

    fun setFastMode(enabled: Boolean) {
        _studioState.update { state ->
            val compiled = CutCommandGenerator.compile(
                items = state.items,
                material = state.selectedMaterial,
                mirrorAllForHtv = state.mirrorForHtv,
                copies = state.copiesCount,
                matSize = state.matSize,
                fastMode = enabled
            )
            state.copy(fastMode = enabled, compiledCutJob = compiled)
        }
    }

    fun selectMaterial(preset: MaterialPreset) {
        _studioState.update { state ->
            val nextFast = state.fastMode && preset.supportsFastMode
            val compiled = CutCommandGenerator.compile(
                items = state.items,
                material = preset,
                mirrorAllForHtv = preset.recommendMirror,
                copies = state.copiesCount,
                matSize = state.matSize,
                fastMode = nextFast
            )
            state.copy(
                selectedMaterial = preset,
                mirrorForHtv = preset.recommendMirror,
                fastMode = nextFast,
                compiledCutJob = compiled
            )
        }
    }

    fun setMirrorForHtv(mirror: Boolean) {
        _studioState.update { state ->
            val compiled = CutCommandGenerator.compile(
                items = state.items,
                material = state.selectedMaterial,
                mirrorAllForHtv = mirror,
                copies = state.copiesCount,
                matSize = state.matSize,
                fastMode = state.fastMode
            )
            state.copy(mirrorForHtv = mirror, compiledCutJob = compiled)
        }
    }

    fun setCopiesCount(copies: Int) {
        val clamped = copies.coerceIn(1, 12)
        _studioState.update { state ->
            val compiled = CutCommandGenerator.compile(
                items = state.items,
                material = state.selectedMaterial,
                mirrorAllForHtv = state.mirrorForHtv,
                copies = clamped,
                matSize = state.matSize,
                fastMode = state.fastMode
            )
            state.copy(copiesCount = clamped, compiledCutJob = compiled)
        }
    }

    fun startCut(virtualPreview: Boolean) {
        val state = _studioState.value
        val job = state.compiledCutJob ?: return
        val titles = state.items.joinToString(", ") { it.title }.take(60)
        bluetoothManager.sendCutJob(
            job = job,
            virtualPreviewIfDisconnected = virtualPreview,
            onComplete = { completed ->
                viewModelScope.launch {
                    repository.recordCutHistory(
                        CutHistoryEntity(
                            designTitle = titles,
                            materialName = state.selectedMaterial.name,
                            pressureGrams = state.selectedMaterial.pressureGrams,
                            bladeType = state.selectedMaterial.bladeType.displayName,
                            mirrored = state.mirrorForHtv,
                            copies = state.copiesCount,
                            machineName = completed.machineName,
                            status = if (completed.isVirtualPreview) "Virtual Preview" else "Cut Complete",
                            pathLengthInches = completed.totalLengthInches
                        )
                    )
                }
            }
        )
    }

    fun importCustomFile(uri: Uri, onSvgImported: (DesignEntity) -> Unit = {}) {
        viewModelScope.launch {
            when (repository.detectFileKind(uri)) {
                CraftRepository.ImportFileKind.SVG -> {
                    repository.importSvgFromUri(uri)
                        .onSuccess { entity ->
                            _snackbarMessage.value = "Imported SVG \"${entity.title}\""
                            onSvgImported(entity)
                        }
                        .onFailure { err ->
                            _snackbarMessage.value = err.message ?: "Failed to parse SVG file."
                        }
                }
                CraftRepository.ImportFileKind.PNG_IMAGE -> {
                    val cleanTitle = repository.resolveCleanTitle(uri)
                    startTracingPhoto(uri, title = cleanTitle)
                    _snackbarMessage.value = "PNG loaded—adjust threshold to trace cut paths."
                }
                CraftRepository.ImportFileKind.UNSUPPORTED -> {
                    _snackbarMessage.value = "Unsupported file format. Please choose an .SVG or .PNG file."
                }
            }
        }
    }

    fun importSvgFile(uri: Uri, onImported: (DesignEntity) -> Unit = {}) {
        importCustomFile(uri, onImported)
    }

    fun importRawSvgText(title: String, svgCode: String, onImported: (DesignEntity) -> Unit = {}) {
        viewModelScope.launch {
            repository.importSvgMarkup(svgCode, title)
                .onSuccess { entity ->
                    _snackbarMessage.value = "Saved \"${entity.title}\" to My Imports"
                    onImported(entity)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Invalid SVG markup."
                }
        }
    }

    fun startTracingPhoto(uri: Uri, title: String? = null) {
        viewModelScope.launch {
            val resolved = title ?: repository.resolveCleanTitle(uri)
            _traceDraft.value = TraceDraft(uri = uri, title = resolved, isTracing = true)
            runTraceWithCurrentDraft()
        }
    }

    fun updateTraceSettings(threshold: Int? = null, invert: Boolean? = null, title: String? = null) {
        val current = _traceDraft.value ?: return
        _traceDraft.value = current.copy(
            threshold = threshold ?: current.threshold,
            invert = invert ?: current.invert,
            title = title ?: current.title,
            isTracing = threshold != null || invert != null
        )
        if (threshold != null || invert != null) {
            runTraceWithCurrentDraft()
        }
    }

    private fun runTraceWithCurrentDraft() {
        val draft = _traceDraft.value ?: return
        viewModelScope.launch {
            repository.traceImageToSvg(draft.uri, draft.threshold, draft.invert)
                .onSuccess { result ->
                    _traceDraft.update { it?.copy(traceResult = result, isTracing = false, error = null) }
                }
                .onFailure { err ->
                    _traceDraft.update { it?.copy(isTracing = false, error = err.message) }
                }
        }
    }

    fun saveTracedDesign(openInStudioImmediately: Boolean, onDone: () -> Unit = {}) {
        val draft = _traceDraft.value ?: return
        val svg = draft.traceResult?.svgContent ?: return
        viewModelScope.launch {
            repository.importSvgMarkup(
                rawSvg = svg,
                title = draft.title,
                category = "Traced",
                description = "Vectorized cut silhouette traced on-device from photo."
            ).onSuccess { entity ->
                _traceDraft.value = null
                if (openInStudioImmediately) {
                    openDesignInStudio(entity, clearExisting = false, announce = true)
                    onDone()
                } else {
                    _snackbarMessage.value = "Saved traced SVG \"${entity.title}\""
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Unable to save traced SVG."
            }
        }
    }

    fun dismissTraceDraft() {
        _traceDraft.value = null
    }

    fun toggleTutorialStep(tutorialId: String, stepNumber: Int) {
        viewModelScope.launch {
            repository.toggleTutorialStep(tutorialId, stepNumber)
        }
    }

    fun toggleTutorialBookmark(tutorialId: String) {
        viewModelScope.launch {
            repository.toggleTutorialBookmark(tutorialId)
        }
    }

    fun toggleUnits() {
        viewModelScope.launch {
            repository.setUseMetricUnits(!preferences.value.useMetricUnits)
        }
    }

    fun toggleSnapToGrid() {
        viewModelScope.launch {
            repository.setSnapToGrid(!preferences.value.snapToGrid)
        }
    }

    fun connectToMachine(machine: DiscoveredMachine) {
        bluetoothManager.connect(machine) { connected ->
            viewModelScope.launch {
                repository.saveLastMachine(connected.name, connected.address)
            }
        }
    }

    private fun pushUndo(snapshot: List<StudioItem>) {
        undoStack.addLast(snapshot)
        if (undoStack.size > 25) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun updateSelectedItemNoHistory(transform: (StudioItem) -> StudioItem) {
        val curr = _studioState.value
        val targetId = curr.selectedItemId ?: return
        val updated = curr.items.map { if (it.instanceId == targetId) transform(it) else it }
        _studioState.update {
            it.copy(
                items = updated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    private fun snapQuarter(v: Float): Float = ((v * 4f).roundToInt() / 4f)

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.release()
    }
}
