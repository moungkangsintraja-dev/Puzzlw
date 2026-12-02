package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.unwrapFirestoreException
import com.example.data.model.DocumentCategory
import com.example.data.model.EditorFontChoice
import com.example.data.model.HeadingLevel
import com.example.data.model.ListStyleType
import com.example.data.model.LiteraryDocument
import com.example.data.model.Notebook
import com.example.data.model.PageColorMode
import com.example.data.model.ParagraphStyleMeta
import com.example.data.model.RichDocumentData
import com.example.data.model.RichTextCodec
import com.example.data.model.SintraverseThemeMode
import com.example.data.model.StoryElement
import com.example.data.model.TextAlignMode
import com.example.data.model.TextSpanStyle
import com.example.data.model.UserPreferences
import com.example.data.model.UserProfile
import com.example.data.repository.LiteraryRepository
import com.example.data.repository.PreferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

enum class SaveStatus { IDLE, UNSAVED, SAVING, SAVED, ERROR }

enum class CompanionPanelMode { NONE, DICTIONARY, RHYMES, POEM_ANALYZER }

data class EditorSnapshot(
    val text: String,
    val selection: TextRange,
    val richData: RichDocumentData
)

data class EditorUiState(
    val documentId: String? = null,
    val title: String = "",
    val textFieldValue: TextFieldValue = TextFieldValue(""),
    val category: DocumentCategory = DocumentCategory.PERSONAL_NOTES,
    val notebookId: String? = null,
    val tags: List<String> = emptyList(),
    val isFavourite: Boolean = false,
    val isPinned: Boolean = false,
    val fontOverride: EditorFontChoice? = null,
    val richData: RichDocumentData = RichDocumentData(),
    val activeBold: Boolean = false,
    val activeItalic: Boolean = false,
    val activeUnderline: Boolean = false,
    val activeTextColorHex: String? = null,
    val activeHighlightColorHex: String? = null,
    val saveStatus: SaveStatus = SaveStatus.IDLE,
    val saveError: String? = null,
    val isDistractionFree: Boolean = false,
    val showFindReplace: Boolean = false,
    val findQuery: String = "",
    val replaceQuery: String = "",
    val companionPanel: CompanionPanelMode = CompanionPanelMode.NONE,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
) {
    val wordCount: Long get() = RichTextCodec.countWords(textFieldValue.text)
    val characterCount: Long get() = textFieldValue.text.length.toLong()
    val currentParagraphIndex: Int
        get() {
            val pos = textFieldValue.selection.start.coerceIn(0, textFieldValue.text.length)
            return textFieldValue.text.substring(0, pos).count { it == '\n' }
        }
    val currentParagraphMeta: ParagraphStyleMeta
        get() = richData.paragraphs.find { it.paragraphIndex == currentParagraphIndex }
            ?: ParagraphStyleMeta(paragraphIndex = currentParagraphIndex)
}

class SintraverseViewModel(
    private val repository: LiteraryRepository,
    private val localPrefs: PreferencesDataStore,
    private val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?,
    initialPhotoUrl: String?
) : ViewModel() {

    val documentsState: StateFlow<DataState<List<LiteraryDocument>>> =
        repository.observeDocuments(currentUserId)
            .map<List<LiteraryDocument>, DataState<List<LiteraryDocument>>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = error.unwrapFirestoreException()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing documents", rootError)
                emit(DataState.Error(rootError.message ?: "Failed to load your library."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DataState.Loading)

    val notebooksState: StateFlow<DataState<List<Notebook>>> =
        repository.observeNotebooks(currentUserId)
            .map<List<Notebook>, DataState<List<Notebook>>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = error.unwrapFirestoreException()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing notebooks", rootError)
                emit(DataState.Error(rootError.message ?: "Failed to load notebooks."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DataState.Loading)

    val storyElementsState: StateFlow<DataState<List<StoryElement>>> =
        repository.observeStoryElements(currentUserId)
            .map<List<StoryElement>, DataState<List<StoryElement>>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = error.unwrapFirestoreException()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing story elements", rootError)
                emit(DataState.Error(rootError.message ?: "Failed to load Story Bible."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DataState.Loading)

    val userProfile: StateFlow<UserProfile?> =
        repository.observeUserProfile(currentUserId)
            .catch { error ->
                val firestoreError = error.unwrapFirestoreException()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing user profile", firestoreError ?: error)
                emit(null)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _preferences = MutableStateFlow(UserPreferences(userId = currentUserId))
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()
    private var autosaveJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                photoUrl = initialPhotoUrl
            )
        }
        viewModelScope.launch {
            localPrefs.localPreferences.collect { local ->
                _preferences.value = local.copy(userId = currentUserId)
            }
        }
        viewModelScope.launch {
            repository.observePreferences(currentUserId)
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing cloud preferences", firestoreError ?: error)
                }
                .collect { cloudPrefs ->
                    if (cloudPrefs != null) {
                        _preferences.value = cloudPrefs
                        localPrefs.saveLocal(cloudPrefs)
                    }
                }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- Preferences ---

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val updated = transform(_preferences.value).copy(userId = currentUserId)
        _preferences.value = updated
        viewModelScope.launch {
            localPrefs.saveLocal(updated)
            repository.savePreferences(updated)
        }
    }

    fun setThemeMode(mode: SintraverseThemeMode) = updatePreferences {
        it.copy(themeMode = mode.name)
    }

    fun setEditorFont(font: EditorFontChoice) {
        updatePreferences { it.copy(editorFont = font.displayName) }
        _editorState.update { it.copy(fontOverride = font) }
        scheduleAutosave()
    }

    fun setFontSize(sizeSp: Int) = updatePreferences {
        it.copy(fontSizeSp = sizeSp.coerceIn(12, 36).toLong())
    }

    fun setLineSpacing(multiplier: Double) = updatePreferences {
        it.copy(lineSpacingMultiplier = multiplier.coerceIn(1.0, 2.5))
    }

    fun setParagraphSpacing(dp: Int) = updatePreferences {
        it.copy(paragraphSpacingDp = dp.coerceIn(0, 32).toLong())
    }

    fun setPageColorMode(mode: PageColorMode) = updatePreferences {
        it.copy(pageColorMode = mode.name)
    }

    fun togglePageView() = updatePreferences {
        it.copy(pageViewEnabled = !it.pageViewEnabled)
    }

    fun toggleSidebarOnWide() = updatePreferences {
        it.copy(showSidebarOnWide = !it.showSidebarOnWide)
    }

    fun updateDailyGoal(goal: Long) {
        viewModelScope.launch {
            repository.updateDailyGoal(goal)
                .onSuccess { showMessage("Daily writing goal updated to $goal words.") }
                .onFailure { showMessage(it.message ?: "Could not update writing goal.") }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
                .onSuccess { showMessage("Author pen name updated.") }
                .onFailure { showMessage(it.message ?: "Could not update pen name.") }
        }
    }

    // --- Editor Document Lifecycle ---

    fun startNewDocument(
        category: DocumentCategory = DocumentCategory.PERSONAL_NOTES,
        initialTitle: String = "",
        initialBody: String = "",
        notebookId: String? = null
    ) {
        autosaveJob?.cancel()
        undoStack.clear()
        redoStack.clear()
        _editorState.value = EditorUiState(
            documentId = null,
            title = initialTitle,
            textFieldValue = TextFieldValue(initialBody, TextRange(initialBody.length)),
            category = category,
            notebookId = notebookId,
            fontOverride = EditorFontChoice.fromString(_preferences.value.editorFont),
            saveStatus = if (initialTitle.isNotBlank() || initialBody.isNotBlank()) SaveStatus.UNSAVED else SaveStatus.IDLE
        )
        if (initialTitle.isNotBlank() || initialBody.isNotBlank()) {
            scheduleAutosave()
        }
    }

    fun openDocument(doc: LiteraryDocument) {
        autosaveJob?.cancel()
        undoStack.clear()
        redoStack.clear()
        val rich = RichTextCodec.decode(doc.richDataJson)
        val font = doc.fontPreference?.let { EditorFontChoice.fromString(it) }
            ?: EditorFontChoice.fromString(_preferences.value.editorFont)
        _editorState.value = EditorUiState(
            documentId = doc.id,
            title = doc.title,
            textFieldValue = TextFieldValue(doc.content, TextRange(doc.content.length)),
            category = DocumentCategory.fromString(doc.category),
            notebookId = doc.notebookId,
            tags = doc.tags,
            isFavourite = doc.isFavourite,
            isPinned = doc.isPinned,
            fontOverride = font,
            richData = rich,
            saveStatus = SaveStatus.SAVED
        )
    }

    fun updateTitle(newTitle: String) {
        _editorState.update { it.copy(title = newTitle.take(200), saveStatus = SaveStatus.UNSAVED) }
        scheduleAutosave()
    }

    fun updateCategory(cat: DocumentCategory) {
        _editorState.update { it.copy(category = cat, saveStatus = SaveStatus.UNSAVED) }
        scheduleAutosave()
    }

    fun updateNotebook(notebookId: String?) {
        _editorState.update { it.copy(notebookId = notebookId, saveStatus = SaveStatus.UNSAVED) }
        scheduleAutosave()
    }

    fun addTag(tag: String) {
        val cleaned = tag.trim().take(30)
        if (cleaned.isEmpty()) return
        _editorState.update { state ->
            if (state.tags.contains(cleaned) || state.tags.size >= 15) state
            else state.copy(tags = state.tags + cleaned, saveStatus = SaveStatus.UNSAVED)
        }
        scheduleAutosave()
    }

    fun removeTag(tag: String) {
        _editorState.update { state ->
            state.copy(tags = state.tags - tag, saveStatus = SaveStatus.UNSAVED)
        }
        scheduleAutosave()
    }

    fun toggleEditorFavourite() {
        _editorState.update { it.copy(isFavourite = !it.isFavourite, saveStatus = SaveStatus.UNSAVED) }
        saveNow()
    }

    fun toggleDistractionFree() {
        _editorState.update { it.copy(isDistractionFree = !it.isDistractionFree) }
    }

    fun toggleFindReplace() {
        _editorState.update { it.copy(showFindReplace = !it.showFindReplace) }
    }

    fun updateFindQuery(q: String) = _editorState.update { it.copy(findQuery = q) }
    fun updateReplaceQuery(q: String) = _editorState.update { it.copy(replaceQuery = q) }

    fun setCompanionPanel(mode: CompanionPanelMode) {
        _editorState.update {
            it.copy(companionPanel = if (it.companionPanel == mode) CompanionPanelMode.NONE else mode)
        }
    }

    // --- Rich Text Editing & Formatting ---

    private fun pushUndoSnapshot(state: EditorUiState) {
        if (undoStack.size >= 40) undoStack.removeFirst()
        undoStack.addLast(
            EditorSnapshot(
                text = state.textFieldValue.text,
                selection = state.textFieldValue.selection,
                richData = state.richData
            )
        )
        redoStack.clear()
    }

    fun onEditorValueChange(newValue: TextFieldValue) {
        val prev = _editorState.value
        val oldText = prev.textFieldValue.text
        val newText = newValue.text

        if (oldText == newText) {
            _editorState.update { state ->
                val pos = newValue.selection.start
                val activeAtPos = if (newValue.selection.collapsed && pos > 0) {
                    state.richData.spans.filter { it.start < pos && it.end >= pos }
                } else if (!newValue.selection.collapsed) {
                    state.richData.spans.filter {
                        it.start < newValue.selection.max && it.end > newValue.selection.min
                    }
                } else emptyList()

                if (newValue.selection.collapsed && activeAtPos.isEmpty()) {
                    state.copy(textFieldValue = newValue)
                } else {
                    state.copy(
                        textFieldValue = newValue,
                        activeBold = activeAtPos.any { it.bold } || state.activeBold && newValue.selection.collapsed,
                        activeItalic = activeAtPos.any { it.italic } || state.activeItalic && newValue.selection.collapsed,
                        activeUnderline = activeAtPos.any { it.underline } || state.activeUnderline && newValue.selection.collapsed
                    )
                }
            }
            return
        }

        pushUndoSnapshot(prev)
        var updatedSpans = RichTextCodec.adjustSpansForTextEdit(prev.richData.spans, oldText, newText)

        if (newText.length > oldText.length &&
            (prev.activeBold || prev.activeItalic || prev.activeUnderline ||
                prev.activeTextColorHex != null || prev.activeHighlightColorHex != null)
        ) {
            val insertedCount = newText.length - oldText.length
            val endPos = newValue.selection.start.coerceIn(0, newText.length)
            val startPos = (endPos - insertedCount).coerceIn(0, endPos)
            if (endPos > startPos) {
                updatedSpans = updatedSpans + TextSpanStyle(
                    start = startPos,
                    end = endPos,
                    bold = prev.activeBold,
                    italic = prev.activeItalic,
                    underline = prev.activeUnderline,
                    textColorHex = prev.activeTextColorHex,
                    highlightColorHex = prev.activeHighlightColorHex
                )
            }
        }

        _editorState.update {
            it.copy(
                textFieldValue = newValue,
                richData = prev.richData.copy(spans = updatedSpans),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun toggleBold() = applyInlineStyleToggle { span -> span.copy(bold = !span.bold) }
    fun toggleItalic() = applyInlineStyleToggle { span -> span.copy(italic = !span.italic) }
    fun toggleUnderline() = applyInlineStyleToggle { span -> span.copy(underline = !span.underline) }

    fun applyTextColor(hex: String?) {
        val state = _editorState.value
        val sel = state.textFieldValue.selection
        if (sel.collapsed) {
            _editorState.update { it.copy(activeTextColorHex = hex) }
            return
        }
        pushUndoSnapshot(state)
        val newSpan = TextSpanStyle(start = sel.min, end = sel.max, textColorHex = hex)
        val updatedSpans = if (hex == null) {
            state.richData.spans.map { sp ->
                if (sp.start < sel.max && sp.end > sel.min) sp.copy(textColorHex = null) else sp
            }
        } else {
            state.richData.spans + newSpan
        }
        _editorState.update {
            it.copy(
                richData = state.richData.copy(spans = updatedSpans),
                activeTextColorHex = hex,
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun applyHighlightColor(hex: String?) {
        val state = _editorState.value
        val sel = state.textFieldValue.selection
        if (sel.collapsed) {
            _editorState.update { it.copy(activeHighlightColorHex = hex) }
            return
        }
        pushUndoSnapshot(state)
        val newSpan = TextSpanStyle(start = sel.min, end = sel.max, highlightColorHex = hex)
        val updatedSpans = if (hex == null) {
            state.richData.spans.map { sp ->
                if (sp.start < sel.max && sp.end > sel.min) sp.copy(highlightColorHex = null) else sp
            }
        } else {
            state.richData.spans + newSpan
        }
        _editorState.update {
            it.copy(
                richData = state.richData.copy(spans = updatedSpans),
                activeHighlightColorHex = hex,
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    private fun applyInlineStyleToggle(transform: (TextSpanStyle) -> TextSpanStyle) {
        val state = _editorState.value
        val sel = state.textFieldValue.selection
        if (sel.collapsed) {
            val probe = transform(
                TextSpanStyle(
                    0,
                    0,
                    bold = state.activeBold,
                    italic = state.activeItalic,
                    underline = state.activeUnderline
                )
            )
            _editorState.update {
                it.copy(
                    activeBold = probe.bold,
                    activeItalic = probe.italic,
                    activeUnderline = probe.underline
                )
            }
            return
        }
        pushUndoSnapshot(state)
        val s = sel.min
        val e = sel.max
        val probe = transform(TextSpanStyle(s, e))
        val covering = state.richData.spans.filter { it.start <= s && it.end >= e }

        val updatedSpans = if (probe.bold && covering.any { it.bold }) {
            state.richData.spans.map { if (it.start < e && it.end > s) it.copy(bold = false) else it }
        } else if (probe.italic && covering.any { it.italic }) {
            state.richData.spans.map { if (it.start < e && it.end > s) it.copy(italic = false) else it }
        } else if (probe.underline && covering.any { it.underline }) {
            state.richData.spans.map { if (it.start < e && it.end > s) it.copy(underline = false) else it }
        } else {
            state.richData.spans + probe
        }

        _editorState.update {
            it.copy(
                richData = state.richData.copy(spans = updatedSpans),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun setHeading(heading: HeadingLevel) {
        updateCurrentParagraphMeta { it.copy(heading = heading) }
    }

    fun setAlignment(alignment: TextAlignMode) {
        updateCurrentParagraphMeta { it.copy(alignment = alignment) }
    }

    fun toggleListStyle(listType: ListStyleType) {
        val state = _editorState.value
        val paraIdx = state.currentParagraphIndex
        val currentMeta = state.currentParagraphMeta
        val targetType = if (currentMeta.listType == listType) ListStyleType.NONE else listType

        pushUndoSnapshot(state)
        val lines = state.textFieldValue.text.split("\n").toMutableList()
        if (paraIdx in lines.indices) {
            val line = lines[paraIdx]
                .removePrefix("• ")
                .replace(Regex("^\\d+\\.\\s+"), "")
            lines[paraIdx] = when (targetType) {
                ListStyleType.BULLET -> "• $line"
                ListStyleType.NUMBERED -> "${paraIdx + 1}. $line"
                ListStyleType.NONE -> line
            }
        }
        val newText = lines.joinToString("\n")
        val updatedMeta = currentMeta.copy(listType = targetType)
        val newParagraphs = state.richData.paragraphs.filterNot { it.paragraphIndex == paraIdx } + updatedMeta
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(newText, TextRange(newText.length.coerceAtMost(state.textFieldValue.selection.start + 2))),
                richData = state.richData.copy(paragraphs = newParagraphs),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun changeIndent(delta: Int) {
        updateCurrentParagraphMeta { meta ->
            meta.copy(indentLevel = (meta.indentLevel + delta).coerceIn(0, 4))
        }
    }

    private fun updateCurrentParagraphMeta(transform: (ParagraphStyleMeta) -> ParagraphStyleMeta) {
        val state = _editorState.value
        pushUndoSnapshot(state)
        val idx = state.currentParagraphIndex
        val existing = state.richData.paragraphs.find { it.paragraphIndex == idx }
            ?: ParagraphStyleMeta(paragraphIndex = idx)
        val updated = transform(existing)
        val newList = state.richData.paragraphs.filterNot { it.paragraphIndex == idx } + updated
        _editorState.update {
            it.copy(
                richData = state.richData.copy(paragraphs = newList),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun undo() {
        val snapshot = undoStack.removeLastOrNull() ?: return
        val current = _editorState.value
        if (redoStack.size >= 40) redoStack.removeFirst()
        redoStack.addLast(
            EditorSnapshot(current.textFieldValue.text, current.textFieldValue.selection, current.richData)
        )
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(snapshot.text, snapshot.selection),
                richData = snapshot.richData,
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun redo() {
        val snapshot = redoStack.removeLastOrNull() ?: return
        val current = _editorState.value
        undoStack.addLast(
            EditorSnapshot(current.textFieldValue.text, current.textFieldValue.selection, current.richData)
        )
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(snapshot.text, snapshot.selection),
                richData = snapshot.richData,
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun replaceNextMatch() {
        val state = _editorState.value
        val find = state.findQuery
        if (find.isEmpty()) return
        val text = state.textFieldValue.text
        val startFrom = state.textFieldValue.selection.max.coerceIn(0, text.length)
        var idx = text.indexOf(find, startFrom, ignoreCase = true)
        if (idx < 0) idx = text.indexOf(find, 0, ignoreCase = true)
        if (idx < 0) {
            showMessage("No matches found for \"$find\".")
            return
        }
        pushUndoSnapshot(state)
        val newText = text.replaceRange(idx, idx + find.length, state.replaceQuery)
        val updatedSpans = RichTextCodec.adjustSpansForTextEdit(state.richData.spans, text, newText)
        val newCursor = idx + state.replaceQuery.length
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(newText, TextRange(newCursor)),
                richData = state.richData.copy(spans = updatedSpans),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun replaceAllMatches() {
        val state = _editorState.value
        val find = state.findQuery
        if (find.isEmpty()) return
        val text = state.textFieldValue.text
        val count = Regex(Regex.escape(find), RegexOption.IGNORE_CASE).findAll(text).count()
        if (count == 0) {
            showMessage("No matches found for \"$find\".")
            return
        }
        pushUndoSnapshot(state)
        val newText = text.replace(find, state.replaceQuery, ignoreCase = true)
        val updatedSpans = RichTextCodec.adjustSpansForTextEdit(state.richData.spans, text, newText)
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(newText, TextRange(newText.length.coerceAtMost(state.textFieldValue.selection.start))),
                richData = state.richData.copy(spans = updatedSpans),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty()
            )
        }
        showMessage("Replaced $count occurrence(s).")
        scheduleAutosave()
    }

    fun insertTextAtCursor(word: String) {
        val state = _editorState.value
        val text = state.textFieldValue.text
        val sel = state.textFieldValue.selection
        val start = sel.min.coerceIn(0, text.length)
        val end = sel.max.coerceIn(start, text.length)
        val needsLeadingSpace = start > 0 && !text[start - 1].isWhitespace() && sel.collapsed
        val insertion = if (needsLeadingSpace) " $word" else word
        val newText = text.substring(0, start) + insertion + text.substring(end)
        val newCursor = start + insertion.length

        pushUndoSnapshot(state)
        val updatedSpans = RichTextCodec.adjustSpansForTextEdit(state.richData.spans, text, newText)
        _editorState.update {
            it.copy(
                textFieldValue = TextFieldValue(newText, TextRange(newCursor)),
                richData = state.richData.copy(spans = updatedSpans),
                saveStatus = SaveStatus.UNSAVED,
                canUndo = undoStack.isNotEmpty()
            )
        }
        scheduleAutosave()
    }

    fun extractSelectedOrCursorWord(): String {
        val text = _editorState.value.textFieldValue.text
        val sel = _editorState.value.textFieldValue.selection
        if (!sel.collapsed) {
            return text.substring(sel.min, sel.max).trim()
                .split(Regex("\\s+")).firstOrNull().orEmpty()
                .replace(Regex("[^a-zA-Z'-]"), "")
        }
        if (text.isBlank()) return ""
        val pos = sel.start.coerceIn(0, text.length)
        var left = pos
        while (left > 0 && (text[left - 1].isLetter() || text[left - 1] == '-' || text[left - 1] == '\'')) {
            left--
        }
        var right = pos
        while (right < text.length && (text[right].isLetter() || text[right] == '-' || text[right] == '\'')) {
            right++
        }
        return text.substring(left, right).trim()
    }

    // --- Save / Autosave ---

    private fun scheduleAutosave() {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(2200L)
            persistCurrentEditor(silent = true)
        }
    }

    fun saveNow() {
        autosaveJob?.cancel()
        viewModelScope.launch {
            persistCurrentEditor(silent = false)
        }
    }

    private suspend fun persistCurrentEditor(silent: Boolean) {
        val state = _editorState.value
        if (state.title.isBlank() && state.textFieldValue.text.isBlank() && state.documentId == null) {
            return
        }
        _editorState.update { it.copy(saveStatus = SaveStatus.SAVING, saveError = null) }
        val richJson = RichTextCodec.encode(state.richData)
        val doc = LiteraryDocument(
            id = state.documentId.orEmpty(),
            userId = currentUserId,
            title = state.title.ifBlank { "Untitled Manuscript" },
            content = state.textFieldValue.text,
            richDataJson = richJson,
            category = state.category.displayName,
            notebookId = state.notebookId,
            tags = state.tags,
            isFavourite = state.isFavourite,
            isPinned = state.isPinned,
            isTrashed = false,
            wordCount = state.wordCount,
            characterCount = state.characterCount,
            fontPreference = (state.fontOverride ?: EditorFontChoice.fromString(_preferences.value.editorFont)).displayName
        )

        if (state.documentId == null) {
            repository.createDocument(doc)
                .onSuccess { newId ->
                    _editorState.update {
                        it.copy(
                            documentId = newId,
                            title = doc.title,
                            saveStatus = SaveStatus.SAVED
                        )
                    }
                    if (!silent) showMessage("Manuscript saved to cloud.")
                }
                .onFailure { err ->
                    _editorState.update {
                        it.copy(saveStatus = SaveStatus.ERROR, saveError = err.message)
                    }
                    if (!silent) showMessage(err.message ?: "Failed to save document.")
                }
        } else {
            repository.updateDocument(doc)
                .onSuccess {
                    _editorState.update { it.copy(saveStatus = SaveStatus.SAVED, saveError = null) }
                    if (!silent) showMessage("Changes saved to cloud.")
                }
                .onFailure { err ->
                    _editorState.update {
                        it.copy(saveStatus = SaveStatus.ERROR, saveError = err.message)
                    }
                    if (!silent) showMessage(err.message ?: "Failed to update document.")
                }
        }
    }

    fun toCurrentExportDocument(): LiteraryDocument {
        val state = _editorState.value
        return LiteraryDocument(
            id = state.documentId.orEmpty(),
            userId = currentUserId,
            title = state.title.ifBlank { "Untitled Manuscript" },
            content = state.textFieldValue.text,
            richDataJson = RichTextCodec.encode(state.richData),
            category = state.category.displayName,
            tags = state.tags,
            wordCount = state.wordCount,
            characterCount = state.characterCount
        )
    }

    // --- Library Management ---

    fun toggleFavourite(doc: LiteraryDocument) {
        viewModelScope.launch {
            repository.toggleDocumentFlags(doc.id, isFavourite = !doc.isFavourite)
        }
    }

    fun togglePinned(doc: LiteraryDocument) {
        viewModelScope.launch {
            repository.toggleDocumentFlags(doc.id, isPinned = !doc.isPinned)
        }
    }

    fun moveToTrash(doc: LiteraryDocument) {
        viewModelScope.launch {
            repository.toggleDocumentFlags(doc.id, isTrashed = true, isPinned = false)
                .onSuccess { showMessage("\"${doc.title}\" moved to Trash.") }
        }
    }

    fun restoreFromTrash(doc: LiteraryDocument) {
        viewModelScope.launch {
            repository.toggleDocumentFlags(doc.id, isTrashed = false)
                .onSuccess { showMessage("\"${doc.title}\" restored to library.") }
        }
    }

    fun deletePermanently(doc: LiteraryDocument) {
        viewModelScope.launch {
            repository.deleteDocumentPermanently(doc.id)
                .onSuccess { showMessage("\"${doc.title}\" deleted permanently.") }
        }
    }

    fun createNotebook(name: String, description: String?, accentColor: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createNotebook(name, description, accentColor)
                .onSuccess { showMessage("Notebook \"$name\" created.") }
                .onFailure { showMessage(it.message ?: "Could not create notebook.") }
        }
    }

    fun deleteNotebook(notebook: Notebook) {
        viewModelScope.launch {
            repository.deleteNotebook(notebook.id)
                .onSuccess { showMessage("Notebook removed.") }
        }
    }

    fun saveStoryElementToCloud(element: StoryElement) {
        viewModelScope.launch {
            repository.saveStoryElement(element)
                .onSuccess { showMessage("\"${element.title}\" saved to your Story Bible.") }
                .onFailure { showMessage(it.message ?: "Failed to save story element.") }
        }
    }

    fun deleteStoryElement(elementId: String) {
        viewModelScope.launch {
            repository.deleteStoryElement(elementId)
                .onSuccess { showMessage("Removed from Story Bible.") }
        }
    }

    fun saveQuickNote(category: DocumentCategory, title: String, body: String) {
        viewModelScope.launch {
            val doc = LiteraryDocument(
                userId = currentUserId,
                title = title.ifBlank { "Literary Note" },
                content = body,
                category = category.displayName,
                wordCount = RichTextCodec.countWords(body),
                characterCount = body.length.toLong(),
                fontPreference = EditorFontChoice.fromString(_preferences.value.editorFont).displayName
            )
            repository.createDocument(doc)
                .onSuccess { showMessage("\"${doc.title}\" saved to ${category.displayName}.") }
                .onFailure { err -> showMessage(err.message ?: "Failed to save note to library.") }
        }
    }

    private companion object {
        const val TAG = "SintraverseVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
