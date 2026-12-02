package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EditingMode
import com.example.data.model.LiteraryDocument
import com.example.data.model.SuggestionDecision
import com.example.ui.components.FloatingDictionaryContent
import com.example.ui.components.GildedDivider
import com.example.ui.components.LiteraryCard
import com.example.ui.components.PoetRhymeContent
import com.example.ui.components.PoemStructureContent
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.theme.SageSuccess
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.ToolState
import com.example.ui.viewmodel.ToolsViewModel

enum class WordToolTab(val title: String) {
    DICTIONARY("Dictionary"),
    POETS_CORNER("Poet's Corner"),
    GRAMMAR("Grammar AI")
}

@Composable
fun WordToolsScreen(
    initialTab: WordToolTab,
    toolsViewModel: ToolsViewModel,
    documentsState: DataState<List<LiteraryDocument>>,
    onInsertOrOpenInEditor: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedTabIndex by remember(initialTab) { mutableIntStateOf(initialTab.ordinal) }
    val tabs = WordToolTab.entries

    val dictQuery by toolsViewModel.dictionaryQuery.collectAsStateWithLifecycle()
    val dictState by toolsViewModel.dictionaryState.collectAsStateWithLifecycle()
    val recentWords by toolsViewModel.recentWords.collectAsStateWithLifecycle()

    val rhymeQuery by toolsViewModel.rhymeQuery.collectAsStateWithLifecycle()
    val rhymeState by toolsViewModel.rhymeState.collectAsStateWithLifecycle()
    val selectedRhymeCat by toolsViewModel.selectedRhymeCategory.collectAsStateWithLifecycle()
    val syllableFilter by toolsViewModel.syllableFilter.collectAsStateWithLifecycle()
    val poemAnalysisState by toolsViewModel.poemAnalysisState.collectAsStateWithLifecycle()

    val clipboard = LocalClipboardManager.current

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
                    modifier = Modifier.testTag("word_tool_tab_${tab.name.lowercase()}")
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            when (tabs[selectedTabIndex]) {
                WordToolTab.DICTIONARY -> {
                    FloatingDictionaryContent(
                        query = dictQuery,
                        onQueryChange = toolsViewModel::updateDictionaryQuery,
                        onSearch = toolsViewModel::lookupWord,
                        state = dictState,
                        recentWords = recentWords,
                        onInsertWord = null
                    )
                }

                WordToolTab.POETS_CORNER -> {
                    var poetSubMode by remember { mutableIntStateOf(0) }
                    var poemDraft by remember { mutableStateOf("") }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = poetSubMode == 0,
                                onClick = { poetSubMode = 0 },
                                label = { Text("Rhyming Dictionary") }
                            )
                            FilterChip(
                                selected = poetSubMode == 1,
                                onClick = { poetSubMode = 1 },
                                label = { Text("Meter & Poem Analyzer") }
                            )
                        }
                        if (poetSubMode == 0) {
                            PoetRhymeContent(
                                query = rhymeQuery,
                                onQueryChange = toolsViewModel::updateRhymeQuery,
                                onSearch = toolsViewModel::searchRhymes,
                                state = rhymeState,
                                selectedCategory = selectedRhymeCat,
                                onSelectCategory = toolsViewModel::selectRhymeCategory,
                                syllableFilter = syllableFilter,
                                onSelectSyllableFilter = toolsViewModel::selectSyllableFilter,
                                onWordClick = { word ->
                                    clipboard.setText(AnnotatedString(word))
                                    onShowMessage("Copied \"$word\" to clipboard.")
                                },
                                insertModeLabel = "Tap any rhyme to copy"
                            )
                        } else {
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = poemDraft,
                                    onValueChange = { poemDraft = it },
                                    label = { Text("Paste or compose stanzas to scan meter & syllables") },
                                    minLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                PoemStructureContent(
                                    poemText = poemDraft,
                                    state = poemAnalysisState,
                                    onAnalyze = { toolsViewModel.analyzePoem(poemDraft) }
                                )
                            }
                        }
                    }
                }

                WordToolTab.GRAMMAR -> {
                    GrammarAssistantContent(
                        toolsViewModel = toolsViewModel,
                        documentsState = documentsState,
                        onSaveAsNewDraft = { title, body ->
                            onInsertOrOpenInEditor(title, body)
                        },
                        onShowMessage = onShowMessage
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrammarAssistantContent(
    toolsViewModel: ToolsViewModel,
    documentsState: DataState<List<LiteraryDocument>>,
    onSaveAsNewDraft: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val inputText by toolsViewModel.grammarText.collectAsStateWithLifecycle()
    val mode by toolsViewModel.editingMode.collectAsStateWithLifecycle()
    val state by toolsViewModel.grammarState.collectAsStateWithLifecycle()

    val clipboard = LocalClipboardManager.current
    val gold = LocalManuscriptPalette.current.accentGold
    var showImportDialog by remember { mutableStateOf(false) }

    val docs = (documentsState as? DataState.Success)?.data?.filter { !it.isTrashed }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Grammar & Literary Assistant", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Preserves your original voice—accept or reject each refinement individually.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = { showImportDialog = true },
                modifier = Modifier.testTag("grammar_import_btn")
            ) {
                Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Import")
            }
        }

        // 6 Editing Modes
        Text("Editing Mode", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EditingMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { toolsViewModel.selectEditingMode(m) },
                    label = { Text(m.title) },
                    modifier = Modifier.testTag("grammar_mode_${m.name.lowercase()}")
                )
            }
        }
        Text(
            text = mode.description,
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = inputText,
            onValueChange = toolsViewModel::updateGrammarText,
            label = { Text("Paste poem, story, essay, or prose passage") },
            minLines = 5,
            maxLines = 10,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("grammar_text_input")
        )

        Button(
            onClick = { toolsViewModel.analyzeGrammar() },
            enabled = inputText.isNotBlank() && state !is ToolState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("grammar_analyze_btn")
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Review & Suggest Refinements")
        }

        when (val currentState = state) {
            is ToolState.Idle -> {}
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Examining syntax, cadence, and diction...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is ToolState.Error -> {
                LiteraryCard {
                    Text(currentState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is ToolState.Success -> {
                val analysis = currentState.data
                val reviewedText = toolsViewModel.buildNonDestructivePreview()

                LiteraryCard {
                    Text("Editorial Assessment", style = MaterialTheme.typography.titleMedium, color = gold)
                    Spacer(Modifier.height(4.dp))
                    Text(analysis.editorialOverview, style = MaterialTheme.typography.bodyMedium)
                    if (analysis.readabilityNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Clarity & Pacing: ${analysis.readabilityNote}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (analysis.voicePreservationNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Voice Note: ${analysis.voicePreservationNote}",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Side-by-Side Original vs. Reviewed Preview (Responsive)
                Text("Side-by-Side Comparison (Non-Destructive)", style = MaterialTheme.typography.titleMedium)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val sideBySide = maxWidth >= 680.dp
                    if (sideBySide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ComparisonPane(
                                title = "Original Writing (Untouched)",
                                body = inputText,
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonPane(
                                title = "Preview With Accepted Edits",
                                body = reviewedText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ComparisonPane(title = "Original Writing (Untouched)", body = inputText)
                            ComparisonPane(title = "Preview With Accepted Edits", body = reviewedText)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(reviewedText))
                            onShowMessage("Copied reviewed draft to clipboard.")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Reviewed")
                    }
                    Button(
                        onClick = { onSaveAsNewDraft("Edited Draft", reviewedText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SaveAs, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open as Draft")
                    }
                }

                // Individual Suggestions
                Text(
                    text = "Individual Suggestions (${analysis.suggestions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                analysis.suggestions.forEach { suggestion ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(
                            1.dp,
                            when (suggestion.decision) {
                                SuggestionDecision.ACCEPTED -> SageSuccess
                                SuggestionDecision.REJECTED -> MaterialTheme.colorScheme.outlineVariant
                                SuggestionDecision.PENDING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = suggestion.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = suggestion.decision.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (suggestion.decision) {
                                        SuggestionDecision.ACCEPTED -> SageSuccess
                                        SuggestionDecision.REJECTED -> MaterialTheme.colorScheme.onSurfaceVariant
                                        SuggestionDecision.PENDING -> gold
                                    }
                                )
                            }
                            Text(
                                text = suggestion.originalSnippet,
                                style = MaterialTheme.typography.bodySmall,
                                textDecoration = TextDecoration.LineThrough,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = suggestion.suggestedReplacement,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = SageSuccess
                            )
                            Text(
                                text = suggestion.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = suggestion.decision == SuggestionDecision.ACCEPTED,
                                    onClick = { toolsViewModel.setSuggestionDecision(suggestion.id, SuggestionDecision.ACCEPTED) },
                                    leadingIcon = { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) },
                                    label = { Text("Accept") }
                                )
                                FilterChip(
                                    selected = suggestion.decision == SuggestionDecision.REJECTED,
                                    onClick = { toolsViewModel.setSuggestionDecision(suggestion.id, SuggestionDecision.REJECTED) },
                                    leadingIcon = { Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp)) },
                                    label = { Text("Reject") }
                                )
                                if (suggestion.decision != SuggestionDecision.PENDING) {
                                    TextButton(
                                        onClick = { toolsViewModel.setSuggestionDecision(suggestion.id, SuggestionDecision.PENDING) }
                                    ) {
                                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reset")
                                    }
                                }
                            }
                        }
                    }
                }

                // Repetitive Words & Weak Verbs
                if (analysis.repetitiveWords.isNotEmpty()) {
                    LiteraryCard {
                        Text("Repetitive Words Detected", style = MaterialTheme.typography.titleSmall, color = gold)
                        Spacer(Modifier.height(6.dp))
                        analysis.repetitiveWords.forEach { rep ->
                            Text(
                                text = "“${rep.word}” (${rep.count}×) → ${rep.alternatives.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }

                if (analysis.weakExpressions.isNotEmpty()) {
                    LiteraryCard {
                        Text("Weak Verbs & Redundant Modifiers", style = MaterialTheme.typography.titleSmall, color = gold)
                        Spacer(Modifier.height(6.dp))
                        analysis.weakExpressions.forEach { weak ->
                            Text("“${weak.original}” — ${weak.reason}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text("Stronger options: ${weak.strongerOptions.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import From Your Library") },
            text = {
                if (docs.isEmpty()) {
                    Text("No active manuscripts found in your library yet.")
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        docs.forEach { doc ->
                            Surface(
                                onClick = {
                                    toolsViewModel.updateGrammarText(doc.content)
                                    showImportDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(doc.title.ifBlank { "Untitled" }, style = MaterialTheme.typography.titleSmall)
                                    Text("${doc.category} • ${doc.wordCount} words", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ComparisonPane(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    LiteraryCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        GildedDivider()
        Spacer(Modifier.height(8.dp))
        Text(
            text = body.ifBlank { "(Empty)" },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
