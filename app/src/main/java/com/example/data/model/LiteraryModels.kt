package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DocumentCategory(val displayName: String) {
    POEMS("Poems"),
    SHORT_STORIES("Short Stories"),
    NOVELS("Novels"),
    ESSAYS("Essays"),
    QUOTES("Quotes"),
    JOURNALS("Journals"),
    PERSONAL_NOTES("Personal Notes"),
    RESEARCH("Research"),
    UNFINISHED_IDEAS("Unfinished Ideas");

    companion object {
        fun fromString(value: String): DocumentCategory =
            entries.find { it.displayName.equals(value, ignoreCase = true) || it.name == value }
                ?: PERSONAL_NOTES
    }
}

enum class SintraverseThemeMode(val title: String, val subtitle: String) {
    DARK_ACADEMIA("Dark Academia", "Deep espresso, charcoal & burnished gold"),
    CLASSIC_PARCHMENT("Classic Parchment", "Warm antique paper, sepia ink & burgundy"),
    CLEAN_MINIMALIST("Clean Minimalist", "Crisp alabaster & uncluttered quietude");

    companion object {
        fun fromString(value: String): SintraverseThemeMode =
            entries.find { it.name == value } ?: DARK_ACADEMIA
    }
}

enum class EditorFontChoice(val displayName: String, val description: String) {
    LORA("Lora", "Warm contemporary literary serif"),
    PLAYFAIR_DISPLAY("Playfair Display", "High-contrast neoclassical display serif"),
    CORMORANT_GARAMOND("Cormorant Garamond", "Expressive poetic & classical book serif"),
    LIBRE_BASKERVILLE("Libre Baskerville", "Timeless long-form manuscript serif"),
    INTER("Inter", "Crisp modern sans-serif for clean notes");

    companion object {
        fun fromString(value: String): EditorFontChoice =
            entries.find { it.displayName == value || it.name == value } ?: LORA
    }
}

enum class PageColorMode(val displayName: String) {
    THEME_DEFAULT("Match Theme"),
    ANTIQUE_PARCHMENT("Antique Parchment"),
    WARM_IVORY("Warm Ivory"),
    AGED_VELLUM("Aged Vellum"),
    OBSIDIAN_INK("Obsidian Ink"),
    CRISP_ALABASTER("Crisp Alabaster");

    companion object {
        fun fromString(value: String): PageColorMode =
            entries.find { it.name == value || it.displayName == value } ?: THEME_DEFAULT
    }
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Literary Author",
    val email: String? = null,
    val photoUrl: String? = null,
    val dailyWordGoal: Long = 500L,
    val totalWordsWritten: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class LiteraryDocument(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val richDataJson: String? = null,
    val category: String = DocumentCategory.PERSONAL_NOTES.displayName,
    val notebookId: String? = null,
    val tags: List<String> = emptyList(),
    @field:JvmField val isFavourite: Boolean = false,
    @field:JvmField val isPinned: Boolean = false,
    @field:JvmField val isTrashed: Boolean = false,
    val wordCount: Long = 0L,
    val characterCount: Long = 0L,
    val fontPreference: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Notebook(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String? = null,
    val accentColor: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class StoryElementType {
    PLOT_OUTLINE,
    CHARACTER,
    WORLD_LORE
}

@IgnoreExtraProperties
data class StoryElement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val elementType: String = StoryElementType.PLOT_OUTLINE.name,
    val title: String = "",
    val genre: String? = null,
    val themes: List<String> = emptyList(),
    val summary: String = "",
    val detailsJson: String = "{}",
    val linkedDocumentId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeMode: String = SintraverseThemeMode.DARK_ACADEMIA.name,
    val editorFont: String = EditorFontChoice.LORA.displayName,
    val fontSizeSp: Long = 18L,
    val lineSpacingMultiplier: Double = 1.6,
    val paragraphSpacingDp: Long = 12L,
    val pageColorMode: String = PageColorMode.THEME_DEFAULT.name,
    @field:JvmField val showSidebarOnWide: Boolean = true,
    @field:JvmField val pageViewEnabled: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Rich Text Formatting Models ---

enum class HeadingLevel { BODY, H1, H2, H3 }
enum class TextAlignMode { LEFT, CENTER, RIGHT, JUSTIFY }
enum class ListStyleType { NONE, BULLET, NUMBERED }

data class TextSpanStyle(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val textColorHex: String? = null,
    val highlightColorHex: String? = null
)

data class ParagraphStyleMeta(
    val paragraphIndex: Int,
    val heading: HeadingLevel = HeadingLevel.BODY,
    val alignment: TextAlignMode = TextAlignMode.LEFT,
    val listType: ListStyleType = ListStyleType.NONE,
    val indentLevel: Int = 0
)

data class RichDocumentData(
    val spans: List<TextSpanStyle> = emptyList(),
    val paragraphs: List<ParagraphStyleMeta> = emptyList()
)

// --- Dictionary & Rhyming Models ---

data class DictionaryMeaning(
    val partOfSpeech: String,
    val definitions: List<String>,
    val examples: List<String>,
    val synonyms: List<String>,
    val antonyms: List<String>
)

data class DictionaryEntry(
    val word: String,
    val phonetic: String = "",
    val etymology: String = "",
    val meanings: List<DictionaryMeaning> = emptyList(),
    val formalUsage: String = "",
    val informalUsage: String = "",
    val literaryUsage: String = "",
    val sourceNote: String = ""
)

enum class RhymeCategory(val label: String, val subtitle: String) {
    PERFECT("Perfect Rhymes", "Exact stressed vowel and final consonant match"),
    NEAR("Near & Slant", "Imperfect or subtle harmonic echo"),
    END("End Rhymes", "Classic terminal line-ending rhymes"),
    MULTISYLLABIC("Multisyllabic", "Two or more rhyming syllables"),
    FEMININE("Feminine Rhymes", "Stressed + unstressed trailing syllable"),
    MASCULINE("Masculine Rhymes", "Final stressed syllable cadence"),
    EYE("Eye Rhymes", "Visual spelling match, distinct sound"),
    ASSONANCE("Assonance", "Echoing internal vowel resonance"),
    CONSONANCE("Consonance", "Echoing consonant spine"),
    RARE_ARCHAIC("Rare & Poetic", "Classical, archaic & elevated diction")
}

data class RhymeWord(
    val word: String,
    val syllables: Int,
    val category: RhymeCategory,
    val note: String = ""
)

data class RhymeSearchResult(
    val targetWord: String,
    val rhymes: List<RhymeWord> = emptyList(),
    val suggestedPhrases: List<String> = emptyList(),
    val similarSoundWords: List<String> = emptyList(),
    val isAiEnriched: Boolean = false
)

data class PoemAnalysisResult(
    val totalLines: Int,
    val totalStanzas: Int,
    val syllableCountsPerLine: List<Int>,
    val rhymeScheme: String,
    val meterAssessment: String,
    val detectedDevices: List<String>,
    val structuralNotes: String
)

// --- Grammar Assistant Models ---

enum class EditingMode(val title: String, val description: String) {
    BASIC_GRAMMAR("Basic Grammar", "Essential spelling, punctuation & syntax fixes"),
    ADVANCED_GRAMMAR("Advanced Grammar", "Clauses, agreement, cadence & precision"),
    ACADEMIC("Academic Writing", "Scholarly rigor, clarity & formal register"),
    CREATIVE("Creative Writing", "Narrative flow, vivid verbs & imagery"),
    POETIC("Poetic Enhancement", "Musicality, rhythm, metaphor & compression"),
    PROFESSIONAL("Professional Editing", "Polished, authoritative & concise prose")
}

enum class SuggestionDecision { PENDING, ACCEPTED, REJECTED }

data class GrammarSuggestion(
    val id: String,
    val category: String,
    val originalSnippet: String,
    val suggestedReplacement: String,
    val explanation: String,
    val decision: SuggestionDecision = SuggestionDecision.PENDING
)

data class RepetitiveWordHint(
    val word: String,
    val count: Int,
    val alternatives: List<String>
)

data class WeakExpressionHint(
    val original: String,
    val reason: String,
    val strongerOptions: List<String>
)

data class GrammarAnalysisResult(
    val editorialOverview: String,
    val readabilityNote: String,
    val voicePreservationNote: String,
    val suggestions: List<GrammarSuggestion>,
    val repetitiveWords: List<RepetitiveWordHint>,
    val weakExpressions: List<WeakExpressionHint>
)

// --- Storytelling Studio Models ---

enum class BeatDecision { SUGGESTED, ACCEPTED, REJECTED }

data class PlotBeat(
    val id: String,
    val actLabel: String,
    val title: String,
    val description: String,
    val thematicTie: String,
    val decision: BeatDecision = BeatDecision.SUGGESTED
)

data class PlotOutline(
    val title: String,
    val genre: String,
    val themes: List<String>,
    val logline: String,
    val voiceNote: String,
    val beats: List<PlotBeat>
)

data class CharacterProfile(
    val name: String,
    val role: String,
    val archetype: String,
    val coreMotivation: String,
    val internalConflict: String,
    val backstory: String,
    val voiceAndMannerisms: String,
    val keyRelationships: List<String>
)

data class WorldLore(
    val realmName: String,
    val eraAndAtmosphere: String,
    val sensoryPalette: String,
    val culturalAndSocialRules: List<String>,
    val magicOrSystemNotes: String,
    val loreHooks: List<String>
)

// --- Curated Inspiration & Literature Models ---

data class LiteraryDeviceInfo(
    val name: String,
    val definition: String,
    val effect: String,
    val example: String,
    val sourceWork: String,
    val writingPrompt: String
)

data class LiteraryMovementInfo(
    val name: String,
    val period: String,
    val hallmarks: List<String>,
    val overview: String,
    val keyAuthors: List<String>,
    val essentialReading: List<String>
)

data class LiteraryAuthorInfo(
    val name: String,
    val lifespan: String,
    val movement: String,
    val biographyNote: String,
    val notableWorks: List<String>,
    val signatureQuote: String
)

data class RareWordInfo(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val definition: String,
    val etymology: String,
    val literaryExample: String
)

data class LiteraryQuoteInfo(
    val quote: String,
    val author: String,
    val work: String
)

data class WritingPromptInfo(
    val title: String,
    val category: String,
    val prompt: String
)
