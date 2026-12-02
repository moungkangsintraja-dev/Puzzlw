package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BeatDecision
import com.example.data.model.CharacterProfile
import com.example.data.model.DictionaryEntry
import com.example.data.model.EditingMode
import com.example.data.model.GrammarAnalysisResult
import com.example.data.model.PlotBeat
import com.example.data.model.PlotOutline
import com.example.data.model.PoemAnalysisResult
import com.example.data.model.RhymeCategory
import com.example.data.model.RhymeSearchResult
import com.example.data.model.StoryElement
import com.example.data.model.StoryElementType
import com.example.data.model.SuggestionDecision
import com.example.data.model.WorldLore
import com.example.data.repository.AiLiteraryRepository
import com.example.data.repository.WordCompanionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed interface ToolState<out T> {
    data object Idle : ToolState<Nothing>
    data object Loading : ToolState<Nothing>
    data class Success<T>(val data: T) : ToolState<T>
    data class Error(val message: String) : ToolState<Nothing>
}

class ToolsViewModel(
    private val wordRepository: WordCompanionRepository,
    private val aiRepository: AiLiteraryRepository
) : ViewModel() {

    // --- Dictionary ---
    private val _dictionaryQuery = MutableStateFlow("")
    val dictionaryQuery: StateFlow<String> = _dictionaryQuery.asStateFlow()

    private val _dictionaryState = MutableStateFlow<ToolState<DictionaryEntry>>(ToolState.Idle)
    val dictionaryState: StateFlow<ToolState<DictionaryEntry>> = _dictionaryState.asStateFlow()

    private val _recentWords = MutableStateFlow<List<String>>(emptyList())
    val recentWords: StateFlow<List<String>> = _recentWords.asStateFlow()

    fun updateDictionaryQuery(q: String) {
        _dictionaryQuery.value = q
    }

    fun lookupWord(word: String = _dictionaryQuery.value) {
        val trimmed = word.trim()
        if (trimmed.isEmpty()) return
        _dictionaryQuery.value = trimmed
        _dictionaryState.value = ToolState.Loading
        viewModelScope.launch {
            wordRepository.lookupDictionary(trimmed, enrichWithAi = true)
                .onSuccess { entry ->
                    _dictionaryState.value = ToolState.Success(entry)
                    _recentWords.update { list ->
                        (listOf(entry.word) + list.filterNot { it.equals(entry.word, ignoreCase = true) }).take(10)
                    }
                }
                .onFailure { err ->
                    _dictionaryState.value = ToolState.Error(err.message ?: "Lookup failed.")
                }
        }
    }

    // --- Poet's Corner & Rhymes ---
    private val _rhymeQuery = MutableStateFlow("")
    val rhymeQuery: StateFlow<String> = _rhymeQuery.asStateFlow()

    private val _rhymeState = MutableStateFlow<ToolState<RhymeSearchResult>>(ToolState.Idle)
    val rhymeState: StateFlow<ToolState<RhymeSearchResult>> = _rhymeState.asStateFlow()

    private val _selectedRhymeCategory = MutableStateFlow<RhymeCategory?>(null)
    val selectedRhymeCategory: StateFlow<RhymeCategory?> = _selectedRhymeCategory.asStateFlow()

    private val _syllableFilter = MutableStateFlow<Int?>(null)
    val syllableFilter: StateFlow<Int?> = _syllableFilter.asStateFlow()

    private val _poemAnalysisState = MutableStateFlow<ToolState<PoemAnalysisResult>>(ToolState.Idle)
    val poemAnalysisState: StateFlow<ToolState<PoemAnalysisResult>> = _poemAnalysisState.asStateFlow()

    fun updateRhymeQuery(q: String) {
        _rhymeQuery.value = q
    }

    fun selectRhymeCategory(cat: RhymeCategory?) {
        _selectedRhymeCategory.value = cat
    }

    fun selectSyllableFilter(syllables: Int?) {
        _syllableFilter.value = if (_syllableFilter.value == syllables) null else syllables
    }

    fun searchRhymes(word: String = _rhymeQuery.value) {
        val trimmed = word.trim()
        if (trimmed.isEmpty()) return
        _rhymeQuery.value = trimmed
        _rhymeState.value = ToolState.Loading
        viewModelScope.launch {
            wordRepository.findRhymes(trimmed, includeAiEnrichment = true)
                .onSuccess { _rhymeState.value = ToolState.Success(it) }
                .onFailure { err -> _rhymeState.value = ToolState.Error(err.message ?: "Rhyme search failed.") }
        }
    }

    fun analyzePoem(poemText: String) {
        if (poemText.isBlank()) {
            _poemAnalysisState.value = ToolState.Error("Write or paste a poem to analyze its meter and structure.")
            return
        }
        _poemAnalysisState.value = ToolState.Loading
        viewModelScope.launch {
            aiRepository.analyzePoemStructure(poemText)
                .onSuccess { _poemAnalysisState.value = ToolState.Success(it) }
                .onFailure { err -> _poemAnalysisState.value = ToolState.Error(err.message ?: "Analysis failed.") }
        }
    }

    // --- Intelligent Grammar Assistant ---
    private val _grammarText = MutableStateFlow("")
    val grammarText: StateFlow<String> = _grammarText.asStateFlow()

    private val _editingMode = MutableStateFlow(EditingMode.CREATIVE)
    val editingMode: StateFlow<EditingMode> = _editingMode.asStateFlow()

    private val _grammarState = MutableStateFlow<ToolState<GrammarAnalysisResult>>(ToolState.Idle)
    val grammarState: StateFlow<ToolState<GrammarAnalysisResult>> = _grammarState.asStateFlow()

    fun updateGrammarText(text: String) {
        _grammarText.value = text
    }

    fun selectEditingMode(mode: EditingMode) {
        _editingMode.value = mode
    }

    fun analyzeGrammar() {
        val text = _grammarText.value
        if (text.isBlank()) {
            _grammarState.value = ToolState.Error("Paste or import a passage first.")
            return
        }
        _grammarState.value = ToolState.Loading
        viewModelScope.launch {
            aiRepository.analyzeGrammar(text, _editingMode.value)
                .onSuccess { _grammarState.value = ToolState.Success(it) }
                .onFailure { err -> _grammarState.value = ToolState.Error(err.message ?: "Grammar analysis failed.") }
        }
    }

    fun setSuggestionDecision(suggestionId: String, decision: SuggestionDecision) {
        val current = (_grammarState.value as? ToolState.Success)?.data ?: return
        val updated = current.suggestions.map {
            if (it.id == suggestionId) it.copy(decision = decision) else it
        }
        _grammarState.value = ToolState.Success(current.copy(suggestions = updated))
    }

    fun buildNonDestructivePreview(): String {
        val original = _grammarText.value
        val result = (_grammarState.value as? ToolState.Success)?.data ?: return original
        var preview = original
        result.suggestions
            .filter { it.decision == SuggestionDecision.ACCEPTED }
            .forEach { s ->
                if (preview.contains(s.originalSnippet)) {
                    preview = preview.replaceFirst(s.originalSnippet, s.suggestedReplacement)
                }
            }
        return preview
    }

    // --- Storytelling Studio: Plot Generator, Character Creator, World Builder ---

    private val _plotGenre = MutableStateFlow("Gothic Mystery")
    val plotGenre: StateFlow<String> = _plotGenre.asStateFlow()

    private val _plotThemes = MutableStateFlow(listOf("Memory", "Obsession"))
    val plotThemes: StateFlow<List<String>> = _plotThemes.asStateFlow()

    private val _plotPremise = MutableStateFlow("")
    val plotPremise: StateFlow<String> = _plotPremise.asStateFlow()

    private val _plotFormat = MutableStateFlow("Novel")
    val plotFormat: StateFlow<String> = _plotFormat.asStateFlow()

    private val _plotState = MutableStateFlow<ToolState<PlotOutline>>(ToolState.Idle)
    val plotState: StateFlow<ToolState<PlotOutline>> = _plotState.asStateFlow()

    fun updatePlotGenre(genre: String) { _plotGenre.value = genre }
    fun updatePlotPremise(premise: String) { _plotPremise.value = premise }
    fun updatePlotFormat(format: String) { _plotFormat.value = format }

    fun togglePlotTheme(theme: String) {
        val cleaned = theme.trim()
        if (cleaned.isEmpty()) return
        _plotThemes.update { current ->
            if (current.any { it.equals(cleaned, ignoreCase = true) }) {
                current.filterNot { it.equals(cleaned, ignoreCase = true) }
            } else {
                (current + cleaned).take(10)
            }
        }
    }

    fun generatePlotOutline() {
        _plotState.value = ToolState.Loading
        viewModelScope.launch {
            aiRepository.generatePlotOutline(
                genre = _plotGenre.value,
                themes = _plotThemes.value,
                premise = _plotPremise.value,
                formatLabel = _plotFormat.value
            )
                .onSuccess { _plotState.value = ToolState.Success(it) }
                .onFailure { err -> _plotState.value = ToolState.Error(err.message ?: "Plot generation failed.") }
        }
    }

    fun setBeatDecision(beatId: String, decision: BeatDecision) {
        val current = (_plotState.value as? ToolState.Success)?.data ?: return
        val updated = current.beats.map {
            if (it.id == beatId) it.copy(decision = decision) else it
        }
        _plotState.value = ToolState.Success(current.copy(beats = updated))
    }

    fun updateBeat(beatId: String, newTitle: String, newDescription: String, newThemeTie: String) {
        val current = (_plotState.value as? ToolState.Success)?.data ?: return
        val updated = current.beats.map {
            if (it.id == beatId) {
                it.copy(
                    title = newTitle,
                    description = newDescription,
                    thematicTie = newThemeTie,
                    decision = BeatDecision.ACCEPTED
                )
            } else it
        }
        _plotState.value = ToolState.Success(current.copy(beats = updated))
    }

    fun addCustomBeat(actLabel: String, title: String, description: String) {
        val existing = (_plotState.value as? ToolState.Success)?.data ?: PlotOutline(
            title = "Custom Outline",
            genre = _plotGenre.value,
            themes = _plotThemes.value,
            logline = _plotPremise.value.ifBlank { "Author-crafted narrative outline" },
            voiceNote = "Author-authored beat",
            beats = emptyList()
        )
        val beat = PlotBeat(
            id = UUID.randomUUID().toString(),
            actLabel = actLabel.ifBlank { "Custom Beat" },
            title = title.ifBlank { "Untitled Scene" },
            description = description,
            thematicTie = _plotThemes.value.joinToString(", "),
            decision = BeatDecision.ACCEPTED
        )
        _plotState.value = ToolState.Success(existing.copy(beats = existing.beats + beat))
    }

    fun moveBeat(beatId: String, delta: Int) {
        val current = (_plotState.value as? ToolState.Success)?.data ?: return
        val list = current.beats.toMutableList()
        val idx = list.indexOfFirst { it.id == beatId }
        val target = idx + delta
        if (idx < 0 || target !in list.indices) return
        val item = list.removeAt(idx)
        list.add(target, item)
        _plotState.value = ToolState.Success(current.copy(beats = list))
    }

    fun buildPlotManuscriptText(outline: PlotOutline): String {
        val activeBeats = outline.beats.filter { it.decision != BeatDecision.REJECTED }
        return buildString {
            appendLine(outline.title)
            appendLine("Genre: ${outline.genre} | Themes: ${outline.themes.joinToString(", ")}")
            appendLine()
            appendLine("Premise: ${outline.logline}")
            appendLine()
            activeBeats.forEachIndexed { i, b ->
                appendLine("${i + 1}. [${b.actLabel}] ${b.title}")
                appendLine(b.description)
                if (b.thematicTie.isNotBlank()) appendLine("Theme Resonance: ${b.thematicTie}")
                appendLine()
            }
        }
    }

    fun plotToStoryElement(outline: PlotOutline): StoryElement {
        val arr = JSONArray()
        outline.beats.filter { it.decision != BeatDecision.REJECTED }.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("actLabel", b.actLabel)
                    put("title", b.title)
                    put("description", b.description)
                    put("thematicTie", b.thematicTie)
                    put("decision", b.decision.name)
                }
            )
        }
        return StoryElement(
            elementType = StoryElementType.PLOT_OUTLINE.name,
            title = outline.title,
            genre = outline.genre,
            themes = outline.themes,
            summary = outline.logline,
            detailsJson = arr.toString()
        )
    }

    // --- Character Creator ---
    private val _characterState = MutableStateFlow<ToolState<CharacterProfile>>(ToolState.Idle)
    val characterState: StateFlow<ToolState<CharacterProfile>> = _characterState.asStateFlow()

    fun generateCharacter(genre: String, role: String, themes: List<String>, notes: String) {
        _characterState.value = ToolState.Loading
        viewModelScope.launch {
            aiRepository.generateCharacterProfile(genre, role, themes, notes)
                .onSuccess { _characterState.value = ToolState.Success(it) }
                .onFailure { err -> _characterState.value = ToolState.Error(err.message ?: "Character generation failed.") }
        }
    }

    fun updateCharacterProfile(profile: CharacterProfile) {
        _characterState.value = ToolState.Success(profile)
    }

    fun characterToStoryElement(profile: CharacterProfile, genre: String): StoryElement {
        val obj = JSONObject().apply {
            put("role", profile.role)
            put("archetype", profile.archetype)
            put("coreMotivation", profile.coreMotivation)
            put("internalConflict", profile.internalConflict)
            put("backstory", profile.backstory)
            put("voiceAndMannerisms", profile.voiceAndMannerisms)
            put("keyRelationships", JSONArray(profile.keyRelationships))
        }
        return StoryElement(
            elementType = StoryElementType.CHARACTER.name,
            title = profile.name,
            genre = genre.ifBlank { "Literary" },
            themes = listOf(profile.role, profile.archetype).filter { it.isNotBlank() },
            summary = profile.coreMotivation,
            detailsJson = obj.toString()
        )
    }

    // --- World Builder ---
    private val _worldState = MutableStateFlow<ToolState<WorldLore>>(ToolState.Idle)
    val worldState: StateFlow<ToolState<WorldLore>> = _worldState.asStateFlow()

    fun generateWorld(genre: String, settingSeed: String, themes: List<String>) {
        _worldState.value = ToolState.Loading
        viewModelScope.launch {
            aiRepository.generateWorldBuilding(genre, settingSeed, themes)
                .onSuccess { _worldState.value = ToolState.Success(it) }
                .onFailure { err -> _worldState.value = ToolState.Error(err.message ?: "World generation failed.") }
        }
    }

    fun updateWorldLore(world: WorldLore) {
        _worldState.value = ToolState.Success(world)
    }

    fun worldToStoryElement(world: WorldLore, genre: String): StoryElement {
        val obj = JSONObject().apply {
            put("eraAndAtmosphere", world.eraAndAtmosphere)
            put("sensoryPalette", world.sensoryPalette)
            put("culturalAndSocialRules", JSONArray(world.culturalAndSocialRules))
            put("magicOrSystemNotes", world.magicOrSystemNotes)
            put("loreHooks", JSONArray(world.loreHooks))
        }
        return StoryElement(
            elementType = StoryElementType.WORLD_LORE.name,
            title = world.realmName,
            genre = genre.ifBlank { "Speculative" },
            themes = emptyList(),
            summary = world.eraAndAtmosphere,
            detailsJson = obj.toString()
        )
    }
}
