package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curated.LiteraryCuratedCatalog
import com.example.data.model.DocumentCategory
import com.example.ui.components.GildedDivider
import com.example.ui.components.LiteraryCard
import com.example.ui.theme.LocalManuscriptPalette

enum class ExploreTab(val title: String) {
    INSPIRATION("Inspiration & Devices"),
    CANON("Literature & Canon")
}

@Composable
fun ExploreLiteratureScreen(
    initialTab: ExploreTab,
    onStartPromptInEditor: (category: DocumentCategory, title: String, body: String) -> Unit,
    onLookupWord: (String) -> Unit,
    onSaveNoteToLibrary: (category: DocumentCategory, title: String, body: String) -> Unit
) {
    var selectedTabIndex by remember(initialTab) { mutableIntStateOf(initialTab.ordinal) }
    val tabs = ExploreTab.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, tab ->
                Tab(
                    selected = selectedTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    text = { Text(tab.title) },
                    modifier = Modifier.testTag("explore_tab_${tab.name.lowercase()}")
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            when (tabs[selectedTabIndex]) {
                ExploreTab.INSPIRATION -> InspirationTab(
                    onStartPromptInEditor = onStartPromptInEditor,
                    onLookupWord = onLookupWord,
                    onSaveNoteToLibrary = onSaveNoteToLibrary
                )
                ExploreTab.CANON -> CanonTab(
                    onSaveNoteToLibrary = onSaveNoteToLibrary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InspirationTab(
    onStartPromptInEditor: (DocumentCategory, String, String) -> Unit,
    onLookupWord: (String) -> Unit,
    onSaveNoteToLibrary: (DocumentCategory, String, String) -> Unit
) {
    val wordOfDay = LiteraryCuratedCatalog.wordOfTheDay()
    val quoteOfDay = LiteraryCuratedCatalog.quoteOfTheDay()
    val gold = LocalManuscriptPalette.current.accentGold
    var deviceFilter by remember { mutableStateOf("") }
    var expandedDevice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Word & Quote of the Day
        LiteraryCard {
            Text("WORD OF THE DAY", style = MaterialTheme.typography.labelMedium, color = gold)
            Spacer(Modifier.height(4.dp))
            Text("${wordOfDay.word}  ${wordOfDay.phonetic}", style = MaterialTheme.typography.headlineSmall)
            Text(wordOfDay.partOfSpeech, style = MaterialTheme.typography.labelMedium, fontStyle = FontStyle.Italic)
            Spacer(Modifier.height(6.dp))
            Text(wordOfDay.definition, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Etymology: ${wordOfDay.etymology}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "“${wordOfDay.literaryExample}”",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onLookupWord(wordOfDay.word) },
                    label = { Text("Inspect in Dictionary") },
                    leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                AssistChip(
                    onClick = {
                        onSaveNoteToLibrary(
                            DocumentCategory.RESEARCH,
                            "Lexicon: ${wordOfDay.word}",
                            "${wordOfDay.word} (${wordOfDay.phonetic}) — ${wordOfDay.partOfSpeech}\n\n${wordOfDay.definition}\n\nEtymology: ${wordOfDay.etymology}\n\nExample: ${wordOfDay.literaryExample}"
                        )
                    },
                    label = { Text("Save to Library") },
                    leadingIcon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(Modifier.height(12.dp))
            GildedDivider()
            Spacer(Modifier.height(12.dp))

            Text("QUOTE OF THE DAY", style = MaterialTheme.typography.labelMedium, color = gold)
            Spacer(Modifier.height(6.dp))
            Text("“${quoteOfDay.quote}”", style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic)
            Spacer(Modifier.height(4.dp))
            Text("— ${quoteOfDay.author}, ${quoteOfDay.work}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    onSaveNoteToLibrary(
                        DocumentCategory.QUOTES,
                        "Quote — ${quoteOfDay.author}",
                        "“${quoteOfDay.quote}”\n\n— ${quoteOfDay.author}, ${quoteOfDay.work}"
                    )
                }
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Quote to Library")
            }
        }

        // Writing & Poetry Prompts
        Text("Writing & Poetry Prompts", style = MaterialTheme.typography.titleLarge)
        LiteraryCuratedCatalog.writingPrompts.forEach { item ->
            LiteraryCard {
                Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(item.prompt, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onStartPromptInEditor(
                            DocumentCategory.fromString(item.category),
                            item.title,
                            "${item.prompt}\n\n---\n\n"
                        )
                    }
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Write in Editor")
                }
            }
        }

        // Rare Words & Expressions
        Text("Rare Vocabulary & Poetic Expressions", style = MaterialTheme.typography.titleLarge)
        LiteraryCuratedCatalog.rareWords.forEach { rw ->
            LiteraryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${rw.word}  ${rw.phonetic}", style = MaterialTheme.typography.titleMedium)
                        Text(rw.definition, style = MaterialTheme.typography.bodySmall)
                    }
                    AssistChip(
                        onClick = { onLookupWord(rw.word) },
                        label = { Text("Lookup") }
                    )
                }
            }
        }

        LiteraryCard {
            Text("Luminous Expressions", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LiteraryCuratedCatalog.beautifulExpressions.forEach { (phrase, gloss) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("“$phrase”", style = MaterialTheme.typography.titleSmall, fontStyle = FontStyle.Italic)
                    Text(gloss, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // All 10 Literary Devices
        Text("The Ten Essential Literary Devices", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = deviceFilter,
            onValueChange = { deviceFilter = it },
            label = { Text("Filter literary devices") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        LiteraryCuratedCatalog.literaryDevices
            .filter {
                deviceFilter.isBlank() ||
                    it.name.contains(deviceFilter, ignoreCase = true) ||
                    it.definition.contains(deviceFilter, ignoreCase = true)
            }
            .forEach { device ->
                val isExpanded = expandedDevice == device.name
                LiteraryCard(onClick = { expandedDevice = if (isExpanded) null else device.name }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(device.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Icon(
                            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle ${device.name}"
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(device.definition, style = MaterialTheme.typography.bodyMedium)

                    AnimatedVisibility(visible = isExpanded) {
                        Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GildedDivider()
                            Text("Literary Effect: ${device.effect}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = device.example,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic
                            )
                            Text(
                                text = "— ${device.sourceWork}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    onStartPromptInEditor(
                                        DocumentCategory.POEMS,
                                        "${device.name} Study",
                                        "Practice Prompt (${device.name}): ${device.writingPrompt}\n\n"
                                    )
                                }
                            ) {
                                Icon(Icons.Default.HistoryEdu, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Practice ${device.name}")
                            }
                        }
                    }
                }
            }

        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanonTab(
    onSaveNoteToLibrary: (DocumentCategory, String, String) -> Unit
) {
    var expandedMovement by remember { mutableStateOf<String?>(LiteraryCuratedCatalog.literaryMovements.firstOrNull()?.name) }
    val gold = LocalManuscriptPalette.current.accentGold

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Literary Movements", style = MaterialTheme.typography.titleLarge)
        LiteraryCuratedCatalog.literaryMovements.forEach { mv ->
            val open = expandedMovement == mv.name
            LiteraryCard(onClick = { expandedMovement = if (open) null else mv.name }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(mv.period, style = MaterialTheme.typography.labelSmall, color = gold)
                        Text(mv.name, style = MaterialTheme.typography.titleLarge)
                    }
                    Icon(
                        if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand ${mv.name}"
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(mv.overview, style = MaterialTheme.typography.bodyMedium)

                AnimatedVisibility(visible = open) {
                    Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GildedDivider()
                        Text("Hallmarks", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        mv.hallmarks.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }

                        Text("Key Voices", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(mv.keyAuthors.joinToString(" • "), style = MaterialTheme.typography.bodySmall)

                        Text("Essential Reading", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        mv.essentialReading.forEach { Text("— $it", style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic) }

                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                onSaveNoteToLibrary(
                                    DocumentCategory.RESEARCH,
                                    "Study Note: ${mv.name}",
                                    "${mv.name} (${mv.period})\n\n${mv.overview}\n\nHallmarks:\n${mv.hallmarks.joinToString("\n") { "• $it" }}\n\nKey Authors: ${mv.keyAuthors.joinToString(", ")}\n\nFurther Reading:\n${mv.essentialReading.joinToString("\n") { "• $it" }}"
                                )
                            }
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Study Note")
                        }
                    }
                }
            }
        }

        Text("History of English Literature", style = MaterialTheme.typography.titleLarge)
        LiteraryCard {
            LiteraryCuratedCatalog.literaryHistoryEras.forEachIndexed { idx, (era, summary) ->
                if (idx > 0) {
                    Spacer(Modifier.height(8.dp))
                    GildedDivider()
                    Spacer(Modifier.height(8.dp))
                }
                Text(era, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(2.dp))
                Text(summary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Text("Famous Authors & Poets", style = MaterialTheme.typography.titleLarge)
        LiteraryCuratedCatalog.authorsAndPoets.forEach { author ->
            LiteraryCard {
                Text("${author.movement} • ${author.lifespan}", style = MaterialTheme.typography.labelSmall, color = gold)
                Text(author.name, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(author.biographyNote, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Notable Works: ${author.notableWorks.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text("“${author.signatureQuote}”", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = {
                        onSaveNoteToLibrary(
                            DocumentCategory.QUOTES,
                            "Quote — ${author.name}",
                            "“${author.signatureQuote}”\n\n— ${author.name} (${author.lifespan}), ${author.movement}"
                        )
                    },
                    label = { Text("Save Quote") },
                    leadingIcon = { Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        Text("Literary Terminology", style = MaterialTheme.typography.titleLarge)
        LiteraryCard {
            LiteraryCuratedCatalog.literaryTerminology.forEachIndexed { idx, (term, def) ->
                if (idx > 0) Spacer(Modifier.height(8.dp))
                Text(term, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(def, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
