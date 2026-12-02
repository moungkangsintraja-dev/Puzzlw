package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.DictionaryEntry
import com.example.data.model.PoemAnalysisResult
import com.example.data.model.RhymeCategory
import com.example.data.model.RhymeSearchResult
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.viewmodel.ToolState

enum class WordLengthFilter(val label: String) {
    ALL("Any Length"),
    SHORT("Short (≤4)"),
    MEDIUM("Medium (5-7)"),
    LONG("Long (8+)")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingDictionaryContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    state: ToolState<DictionaryEntry>,
    recentWords: List<String>,
    onInsertWord: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val gold = LocalManuscriptPalette.current.accentGold
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Search any English word") },
            placeholder = { Text("e.g. luminescence, elegy, petrichor") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
            trailingIcon = {
                IconButton(
                    onClick = { onSearch(query) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("dictionary_search_btn")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Look up word")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dictionary_query_input")
        )

        if (recentWords.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recentWords.forEach { recent ->
                    AssistChip(
                        onClick = { onSearch(recent) },
                        label = { Text(recent) }
                    )
                }
            }
        }

        when (state) {
            is ToolState.Idle -> {
                LiteraryCard {
                    Text("Word Companion", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Search any word—or select a word inside your manuscript—to view IPA pronunciation, etymology, synonyms, antonyms, and formal vs. literary meanings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Consulting lexicon & etymology...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is ToolState.Error -> {
                LiteraryCard {
                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is ToolState.Success -> {
                val entry = state.data
                LiteraryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.word, style = MaterialTheme.typography.headlineMedium)
                            if (entry.phonetic.isNotBlank()) {
                                Text(
                                    text = "Pronunciation: ${entry.phonetic}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = gold
                                )
                            }
                        }
                        if (onInsertWord != null) {
                            AssistChip(
                                onClick = { onInsertWord(entry.word) },
                                label = { Text("Insert") },
                                leadingIcon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    if (entry.sourceNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(entry.sourceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    if (entry.etymology.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text("WORD ORIGIN & ETYMOLOGY", style = MaterialTheme.typography.labelMedium, color = gold)
                        Spacer(Modifier.height(4.dp))
                        Text(entry.etymology, style = MaterialTheme.typography.bodySmall)
                    }

                    entry.meanings.forEach { meaning ->
                        Spacer(Modifier.height(12.dp))
                        GildedDivider()
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = meaning.partOfSpeech.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        meaning.definitions.forEachIndexed { idx, def ->
                            Text("${idx + 1}. $def", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                        }
                        if (meaning.examples.isNotEmpty()) {
                            meaning.examples.forEach { ex ->
                                Text(
                                    text = "“$ex”",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (meaning.synonyms.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Synonyms", style = MaterialTheme.typography.labelSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                meaning.synonyms.forEach { syn ->
                                    SuggestionChip(
                                        onClick = {
                                            if (onInsertWord != null) onInsertWord(syn) else onSearch(syn)
                                        },
                                        label = { Text(syn) }
                                    )
                                }
                            }
                        }
                        if (meaning.antonyms.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Antonyms", style = MaterialTheme.typography.labelSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                meaning.antonyms.forEach { ant ->
                                    SuggestionChip(
                                        onClick = { onSearch(ant) },
                                        label = { Text(ant) }
                                    )
                                }
                            }
                        }
                    }

                    if (entry.formalUsage.isNotBlank() || entry.informalUsage.isNotBlank() || entry.literaryUsage.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        GildedDivider()
                        Spacer(Modifier.height(8.dp))
                        Text("REGISTER & LITERARY USAGE", style = MaterialTheme.typography.labelMedium, color = gold)
                        if (entry.literaryUsage.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Literary: ${entry.literaryUsage}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (entry.formalUsage.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Formal: ${entry.formalUsage}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (entry.informalUsage.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Informal: ${entry.informalUsage}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoetRhymeContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    state: ToolState<RhymeSearchResult>,
    selectedCategory: RhymeCategory?,
    onSelectCategory: (RhymeCategory?) -> Unit,
    syllableFilter: Int?,
    onSelectSyllableFilter: (Int?) -> Unit,
    onWordClick: (String) -> Unit,
    insertModeLabel: String = "Tap word to insert",
    modifier: Modifier = Modifier
) {
    var lengthFilter by remember { mutableStateOf(WordLengthFilter.ALL) }
    val gold = LocalManuscriptPalette.current.accentGold

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Enter a word for rhymes & cadence") },
            placeholder = { Text("e.g. light, twilight, silence, autumn") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
            trailingIcon = {
                IconButton(
                    onClick = { onSearch(query) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("rhyme_search_btn")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search rhymes")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rhyme_query_input")
        )

        // Quick sample words for instant discovery
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Light", "Night", "Dream", "Sorrow", "Gold").forEach { seed ->
                AssistChip(
                    onClick = { onSearch(seed) },
                    label = { Text(seed) }
                )
            }
        }

        when (state) {
            is ToolState.Idle -> {
                LiteraryCard {
                    Text("Poet's Rhyming Companion", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Explore perfect, near, slant, end, multisyllabic, feminine, masculine, eye rhymes, assonance, consonance, and archaic poetic diction grouped by syllable count and length.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Gathering acoustic & poetic rhymes...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is ToolState.Error -> {
                LiteraryCard {
                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is ToolState.Success -> {
                val data = state.data
                Text(
                    text = "Rhymes for “${data.targetWord}” • $insertModeLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = gold
                )

                // Category Filter Chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All Types") }
                    )
                    RhymeCategory.entries.forEach { cat ->
                        val hasItems = data.rhymes.any { it.category == cat }
                        if (hasItems) {
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }

                // Syllable Filter & Word Length Filter
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1, 2, 3, 4).forEach { syl ->
                        FilterChip(
                            selected = syllableFilter == syl,
                            onClick = { onSelectSyllableFilter(syl) },
                            label = { Text(if (syl == 4) "4+ Syl" else "$syl Syl") }
                        )
                    }
                    WordLengthFilter.entries.forEach { lf ->
                        FilterChip(
                            selected = lengthFilter == lf,
                            onClick = { lengthFilter = lf },
                            label = { Text(lf.label) }
                        )
                    }
                }

                val filtered = data.rhymes.filter { rw ->
                    val catMatch = selectedCategory == null || rw.category == selectedCategory
                    val sylMatch = syllableFilter == null || (if (syllableFilter == 4) rw.syllables >= 4 else rw.syllables == syllableFilter)
                    val lenMatch = when (lengthFilter) {
                        WordLengthFilter.ALL -> true
                        WordLengthFilter.SHORT -> rw.word.length <= 4
                        WordLengthFilter.MEDIUM -> rw.word.length in 5..7
                        WordLengthFilter.LONG -> rw.word.length >= 8
                    }
                    catMatch && sylMatch && lenMatch
                }

                if (filtered.isEmpty()) {
                    LiteraryCard {
                        Text(
                            "No rhymes match the selected syllable/length filters. Clear a filter above to see all echoes.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    val groupedByCategory = filtered.groupBy { it.category }
                    groupedByCategory.forEach { (category, words) ->
                        LiteraryCard {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = category.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            val bySyllable = words.groupBy { it.syllables }.toSortedMap()
                            bySyllable.forEach { (sylCount, sylWords) ->
                                Text(
                                    text = "$sylCount ${if (sylCount == 1) "syllable" else "syllables"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                                ) {
                                    sylWords.distinctBy { it.word.lowercase() }.take(20).forEach { item ->
                                        Surface(
                                            onClick = { onWordClick(item.word) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Text(
                                                text = item.word,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (data.similarSoundWords.isNotEmpty()) {
                    LiteraryCard {
                        Text("Similar-Sounding Words", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            data.similarSoundWords.forEach { w ->
                                SuggestionChip(onClick = { onWordClick(w) }, label = { Text(w) })
                            }
                        }
                    }
                }

                if (data.suggestedPhrases.isNotEmpty()) {
                    LiteraryCard {
                        Text("Suggested Poetic Phrases & Expressions", style = MaterialTheme.typography.titleSmall, color = gold)
                        Spacer(Modifier.height(6.dp))
                        data.suggestedPhrases.forEach { phrase ->
                            Surface(
                                onClick = { onWordClick(phrase) },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "“$phrase”",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoemStructureContent(
    poemText: String,
    state: ToolState<PoemAnalysisResult>,
    onAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lines = remember(poemText) { poemText.lines().filter { it.isNotBlank() } }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiteraryCard {
            Text("Meter & Syllable Counter", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            if (lines.isEmpty()) {
                Text(
                    "Write verses in your poem to see live line-by-line syllable counts and AI scansion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                lines.take(16).forEachIndexed { idx, line ->
                    val syl = com.example.data.model.RichTextCodec.countSyllablesInLine(line)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${idx + 1}. $line",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            maxLines = 1
                        )
                        Text(
                            text = "$syl syl",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onAnalyze,
                enabled = lines.isNotEmpty() && state !is ToolState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Analyze Meter & Rhyme Scheme")
            }
        }

        when (state) {
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ToolState.Error -> {
                LiteraryCard {
                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            is ToolState.Success -> {
                val res = state.data
                LiteraryCard {
                    Text("Scansion & Structure", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("Lines: ${res.totalLines} • Stanzas: ${res.totalStanzas}", style = MaterialTheme.typography.bodySmall)
                    Text("Rhyme Scheme: ${res.rhymeScheme}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Meter: ${res.meterAssessment}", style = MaterialTheme.typography.bodyMedium)
                    if (res.detectedDevices.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Literary Devices Detected", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            res.detectedDevices.forEach { dev ->
                                AssistChip(onClick = {}, label = { Text(dev) })
                            }
                        }
                    }
                    if (res.structuralNotes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(res.structuralNotes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            ToolState.Idle -> {}
        }
    }
}
