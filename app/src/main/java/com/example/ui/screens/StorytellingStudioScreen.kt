package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BeatDecision
import com.example.data.model.CharacterProfile
import com.example.data.model.PlotBeat
import com.example.data.model.PlotOutline
import com.example.data.model.StoryElement
import com.example.data.model.StoryElementType
import com.example.data.model.WorldLore
import com.example.ui.components.GildedDivider
import com.example.ui.components.LiteraryCard
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.theme.SageSuccess
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.ToolState
import com.example.ui.viewmodel.ToolsViewModel
import org.json.JSONArray
import org.json.JSONObject

private enum class StudioTab(val title: String) {
    PLOT("Plot Generator"),
    CHARACTERS("Characters"),
    WORLD("World-Builder"),
    STORY_BIBLE("Story Bible")
}

private val PRESET_GENRES = listOf(
    "Fantasy", "Sci-Fi", "Mystery", "Gothic Mystery", "Historical Fiction",
    "Literary Fiction", "Romance", "Speculative", "Thriller"
)

private val PRESET_THEMES = listOf(
    "Memory", "Obsession", "Redemption", "Betrayal", "Forbidden Knowledge",
    "Exile & Home", "Identity", "Time & Mortality", "Found Family", "Power & Hubris"
)

private val PRESET_FORMATS = listOf("Short Story", "Novella", "Novel", "Play")

@Composable
fun StorytellingStudioScreen(
    toolsViewModel: ToolsViewModel,
    storyElementsState: DataState<List<StoryElement>>,
    onSaveStoryElement: (StoryElement) -> Unit,
    onDeleteStoryElement: (String) -> Unit,
    onSendToEditor: (title: String, body: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = StudioTab.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { idx, tab ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(tab.title) },
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}")
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            when (tabs[selectedTab]) {
                StudioTab.PLOT -> PlotGeneratorTab(
                    toolsViewModel = toolsViewModel,
                    onSaveStoryElement = onSaveStoryElement,
                    onSendToEditor = onSendToEditor
                )
                StudioTab.CHARACTERS -> CharacterCreatorTab(
                    toolsViewModel = toolsViewModel,
                    onSaveStoryElement = onSaveStoryElement,
                    onSendToEditor = onSendToEditor
                )
                StudioTab.WORLD -> WorldBuilderTab(
                    toolsViewModel = toolsViewModel,
                    onSaveStoryElement = onSaveStoryElement,
                    onSendToEditor = onSendToEditor
                )
                StudioTab.STORY_BIBLE -> StoryBibleTab(
                    storyElementsState = storyElementsState,
                    onDeleteStoryElement = onDeleteStoryElement,
                    onSendToEditor = onSendToEditor
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlotGeneratorTab(
    toolsViewModel: ToolsViewModel,
    onSaveStoryElement: (StoryElement) -> Unit,
    onSendToEditor: (String, String) -> Unit
) {
    val genre by toolsViewModel.plotGenre.collectAsStateWithLifecycle()
    val themes by toolsViewModel.plotThemes.collectAsStateWithLifecycle()
    val premise by toolsViewModel.plotPremise.collectAsStateWithLifecycle()
    val format by toolsViewModel.plotFormat.collectAsStateWithLifecycle()
    val plotState by toolsViewModel.plotState.collectAsStateWithLifecycle()

    var customThemeInput by remember { mutableStateOf("") }
    var editingBeat by remember { mutableStateOf<PlotBeat?>(null) }
    var showAddBeatDialog by remember { mutableStateOf(false) }
    val gold = LocalManuscriptPalette.current.accentGold

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiteraryCard {
            Text("AI Plot Architect", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Provide a genre and key themes to generate an optional multi-point narrative outline. Accept, reject, edit, reorder, or supplement any beat — you hold complete authorial sovereignty.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = genre,
                onValueChange = toolsViewModel::updatePlotGenre,
                label = { Text("Genre") },
                placeholder = { Text("e.g., Fantasy, Sci-Fi, Gothic Mystery") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plot_genre_input")
            )

            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PRESET_GENRES.forEach { preset ->
                    FilterChip(
                        selected = genre.equals(preset, ignoreCase = true),
                        onClick = { toolsViewModel.updatePlotGenre(preset) },
                        label = { Text(preset) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Format", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRESET_FORMATS.forEach { fmt ->
                    FilterChip(
                        selected = format == fmt,
                        onClick = { toolsViewModel.updatePlotFormat(fmt) },
                        label = { Text(fmt) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Key Themes (${themes.size}/10)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PRESET_THEMES.forEach { theme ->
                    val selected = themes.any { it.equals(theme, ignoreCase = true) }
                    FilterChip(
                        selected = selected,
                        onClick = { toolsViewModel.togglePlotTheme(theme) },
                        label = { Text(theme) }
                    )
                }
                themes.filter { t -> PRESET_THEMES.none { it.equals(t, ignoreCase = true) } }
                    .forEach { custom ->
                        InputChip(
                            selected = true,
                            onClick = { toolsViewModel.togglePlotTheme(custom) },
                            label = { Text(custom) },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove $custom", modifier = Modifier.size(16.dp))
                            }
                        )
                    }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customThemeInput,
                    onValueChange = { customThemeInput = it },
                    label = { Text("Add custom theme") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        toolsViewModel.togglePlotTheme(customThemeInput)
                        customThemeInput = ""
                    },
                    enabled = customThemeInput.isNotBlank(),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Add")
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = premise,
                onValueChange = toolsViewModel::updatePlotPremise,
                label = { Text("Optional premise, character seed, or conflict") },
                placeholder = { Text("An archivist discovers letters written in her own handwriting dated a century before her birth...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { toolsViewModel.generatePlotOutline() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("generate_plot_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Plot Outline")
                }
                OutlinedButton(
                    onClick = { showAddBeatDialog = true },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Custom Beat")
                }
            }
        }

        when (val state = plotState) {
            is ToolState.Idle -> {
                LiteraryCard {
                    Text(
                        text = "Your generated plot beats will appear here as optional creative scaffolds — none are imposed on your manuscript unless you accept or refine them.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is ToolState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Weaving optional plot architecture...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is ToolState.Error -> {
                LiteraryCard {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is ToolState.Success -> {
                val outline = state.data
                val acceptedCount = outline.beats.count { it.decision == BeatDecision.ACCEPTED }
                val activeCount = outline.beats.count { it.decision != BeatDecision.REJECTED }

                LiteraryCard {
                    Text("SUGGESTED OUTLINE", style = MaterialTheme.typography.labelMedium, color = gold)
                    Spacer(Modifier.height(4.dp))
                    Text(outline.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${outline.genre} • ${outline.themes.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(outline.logline, style = MaterialTheme.typography.bodyMedium)
                    if (outline.voiceNote.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = outline.voiceNote,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GildedDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "$acceptedCount accepted • $activeCount active beats of ${outline.beats.size}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val text = toolsViewModel.buildPlotManuscriptText(outline)
                                onSendToEditor(outline.title, text)
                            },
                            enabled = activeCount > 0,
                            modifier = Modifier.testTag("send_plot_to_editor_button")
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Active Beats in Editor")
                        }
                        OutlinedButton(
                            onClick = { onSaveStoryElement(toolsViewModel.plotToStoryElement(outline)) },
                            enabled = activeCount > 0,
                            modifier = Modifier.testTag("save_plot_to_bible_button")
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save to Story Bible")
                        }
                    }
                }

                outline.beats.forEachIndexed { index, beat ->
                    PlotBeatCard(
                        index = index,
                        total = outline.beats.size,
                        beat = beat,
                        onAccept = { toolsViewModel.setBeatDecision(beat.id, BeatDecision.ACCEPTED) },
                        onReject = { toolsViewModel.setBeatDecision(beat.id, BeatDecision.REJECTED) },
                        onReset = { toolsViewModel.setBeatDecision(beat.id, BeatDecision.SUGGESTED) },
                        onEdit = { editingBeat = beat },
                        onMoveUp = { toolsViewModel.moveBeat(beat.id, -1) },
                        onMoveDown = { toolsViewModel.moveBeat(beat.id, 1) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    editingBeat?.let { beat ->
        EditBeatDialog(
            beat = beat,
            onDismiss = { editingBeat = null },
            onSave = { title, desc, tie ->
                toolsViewModel.updateBeat(beat.id, title, desc, tie)
                editingBeat = null
            }
        )
    }

    if (showAddBeatDialog) {
        AddCustomBeatDialog(
            onDismiss = { showAddBeatDialog = false },
            onAdd = { act, title, desc ->
                toolsViewModel.addCustomBeat(act, title, desc)
                showAddBeatDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlotBeatCard(
    index: Int,
    total: Int,
    beat: PlotBeat,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val isRejected = beat.decision == BeatDecision.REJECTED
    val isAccepted = beat.decision == BeatDecision.ACCEPTED
    val borderColor = when (beat.decision) {
        BeatDecision.ACCEPTED -> SageSuccess
        BeatDecision.REJECTED -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        BeatDecision.SUGGESTED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plot_beat_card_$index"),
        colors = CardDefaults.cardColors(
            containerColor = if (isRejected) {
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(1.2.dp, borderColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isAccepted) SageSuccess.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "${index + 1}. ${beat.actLabel} • ${beat.decision.name}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onMoveUp, enabled = index > 0, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move beat up", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown, enabled = index < total - 1, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move beat down", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                text = beat.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (isRejected) TextDecoration.LineThrough else null
            )
            Text(
                text = beat.description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRejected) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.onSurface
            )
            if (beat.thematicTie.isNotBlank()) {
                Text(
                    text = "Theme tie: ${beat.thematicTie}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssistChip(
                    onClick = onAccept,
                    label = { Text(if (isAccepted) "Accepted" else "Accept") },
                    leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                AssistChip(
                    onClick = onEdit,
                    label = { Text("Modify") },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                if (isRejected) {
                    TextButton(onClick = onReset) { Text("Restore Suggestion") }
                } else {
                    AssistChip(
                        onClick = onReject,
                        label = { Text("Reject") },
                        leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditBeatDialog(
    beat: PlotBeat,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember(beat.id) { mutableStateOf(beat.title) }
    var description by remember(beat.id) { mutableStateOf(beat.description) }
    var themeTie by remember(beat.id) { mutableStateOf(beat.thematicTie) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modify Plot Beat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Beat title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Scene development") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = themeTie,
                    onValueChange = { themeTie = it },
                    label = { Text("Thematic resonance") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.ifBlank { beat.title }, description, themeTie) }
            ) {
                Text("Save & Accept")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddCustomBeatDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var actLabel by remember { mutableStateOf("Act II") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Plot Beat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = actLabel,
                    onValueChange = { actLabel = it },
                    label = { Text("Act / Section") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Beat title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("What unfolds in this scene?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(actLabel, title, description) },
                enabled = title.isNotBlank() || description.isNotBlank()
            ) {
                Text("Add Beat")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CharacterCreatorTab(
    toolsViewModel: ToolsViewModel,
    onSaveStoryElement: (StoryElement) -> Unit,
    onSendToEditor: (String, String) -> Unit
) {
    val genre by toolsViewModel.plotGenre.collectAsStateWithLifecycle()
    val themes by toolsViewModel.plotThemes.collectAsStateWithLifecycle()
    val charState by toolsViewModel.characterState.collectAsStateWithLifecycle()

    var roleInput by remember { mutableStateOf("Reluctant Protagonist") }
    var notesInput by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiteraryCard {
            Text("Dynamic Character Profile Creator", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Craft psychologically nuanced characters with motivation, internal fracture, distinct voice, and literary presence.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = roleInput,
                onValueChange = { roleInput = it },
                label = { Text("Character role or archetype") },
                placeholder = { Text("e.g., Antagonist, Unreliable Narrator, Mentor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it },
                label = { Text("Authorial traits, era, or secret flaw") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { toolsViewModel.generateCharacter(genre, roleInput, themes, notesInput) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_character_button")
            ) {
                Icon(Icons.Default.PersonOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate Character Dossier")
            }
        }

        when (val state = charState) {
            is ToolState.Idle -> Unit
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ToolState.Error -> {
                LiteraryCard { Text(state.message, color = MaterialTheme.colorScheme.error) }
            }
            is ToolState.Success -> {
                val c = state.data
                LiteraryCard {
                    Text(c.role.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(c.name, style = MaterialTheme.typography.headlineSmall)
                    Text(c.archetype, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                    Spacer(Modifier.height(10.dp))
                    GildedDivider()
                    Spacer(Modifier.height(10.dp))

                    DossierField("Core Motivation", c.coreMotivation)
                    DossierField("Internal Conflict", c.internalConflict)
                    DossierField("Backstory", c.backstory)
                    DossierField("Voice & Mannerisms", c.voiceAndMannerisms)
                    if (c.keyRelationships.isNotEmpty()) {
                        Text("Key Relationships", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        c.keyRelationships.forEach { rel ->
                            Text("• $rel", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { onSaveStoryElement(toolsViewModel.characterToStoryElement(c, genre)) }) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save to Story Bible")
                        }
                        OutlinedButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("CHARACTER DOSSIER: ${c.name}")
                                    appendLine("Role: ${c.role} | Archetype: ${c.archetype}")
                                    appendLine()
                                    appendLine("Core Motivation: ${c.coreMotivation}")
                                    appendLine("Internal Conflict: ${c.internalConflict}")
                                    appendLine("Backstory: ${c.backstory}")
                                    appendLine("Voice & Mannerisms: ${c.voiceAndMannerisms}")
                                    if (c.keyRelationships.isNotEmpty()) {
                                        appendLine()
                                        appendLine("Relationships:")
                                        c.keyRelationships.forEach { appendLine("• $it") }
                                    }
                                }
                                onSendToEditor(c.name, text)
                            }
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open in Editor")
                        }
                    }
                }

                if (showEditDialog) {
                    EditCharacterDialog(
                        profile = c,
                        onDismiss = { showEditDialog = false },
                        onSave = { updated ->
                            toolsViewModel.updateCharacterProfile(updated)
                            showEditDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditCharacterDialog(
    profile: CharacterProfile,
    onDismiss: () -> Unit,
    onSave: (CharacterProfile) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var motivation by remember(profile) { mutableStateOf(profile.coreMotivation) }
    var conflict by remember(profile) { mutableStateOf(profile.internalConflict) }
    var backstory by remember(profile) { mutableStateOf(profile.backstory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Character Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = motivation, onValueChange = { motivation = it }, label = { Text("Core Motivation") }, minLines = 2)
                OutlinedTextField(value = conflict, onValueChange = { conflict = it }, label = { Text("Internal Conflict") }, minLines = 2)
                OutlinedTextField(value = backstory, onValueChange = { backstory = it }, label = { Text("Backstory") }, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.ifBlank { profile.name },
                            coreMotivation = motivation,
                            internalConflict = conflict,
                            backstory = backstory
                        )
                    )
                }
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorldBuilderTab(
    toolsViewModel: ToolsViewModel,
    onSaveStoryElement: (StoryElement) -> Unit,
    onSendToEditor: (String, String) -> Unit
) {
    val genre by toolsViewModel.plotGenre.collectAsStateWithLifecycle()
    val themes by toolsViewModel.plotThemes.collectAsStateWithLifecycle()
    val worldState by toolsViewModel.worldState.collectAsStateWithLifecycle()

    var settingSeed by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiteraryCard {
            Text("Interactive World-Building Module", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Establish an atmospheric realm with sensory textures, social mores, governing systems, and story hooks.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = settingSeed,
                onValueChange = { settingSeed = it },
                label = { Text("Setting seed, climate, or cultural premise") },
                placeholder = { Text("e.g., A tidal library city suspended between basalt cliffs during perpetual autumn") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { toolsViewModel.generateWorld(genre, settingSeed, themes) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_world_button")
            ) {
                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Forge World Lore")
            }
        }

        when (val state = worldState) {
            is ToolState.Idle -> Unit
            is ToolState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ToolState.Error -> {
                LiteraryCard { Text(state.message, color = MaterialTheme.colorScheme.error) }
            }
            is ToolState.Success -> {
                val w = state.data
                LiteraryCard {
                    Text("WORLD LORE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(w.realmName, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    GildedDivider()
                    Spacer(Modifier.height(10.dp))

                    DossierField("Era & Atmosphere", w.eraAndAtmosphere)
                    DossierField("Sensory Palette", w.sensoryPalette)
                    DossierField("Governing Systems & Craft", w.magicOrSystemNotes)
                    if (w.culturalAndSocialRules.isNotEmpty()) {
                        Text("Cultural & Social Rules", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        w.culturalAndSocialRules.forEach { rule ->
                            Text("• $rule", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (w.loreHooks.isNotEmpty()) {
                        Text("Narrative Lore Hooks", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        w.loreHooks.forEach { hook ->
                            Text("— $hook", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { onSaveStoryElement(toolsViewModel.worldToStoryElement(w, genre)) }) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save to Story Bible")
                        }
                        OutlinedButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Realm")
                        }
                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("WORLD BIBLE: ${w.realmName}")
                                    appendLine()
                                    appendLine("Era & Atmosphere: ${w.eraAndAtmosphere}")
                                    appendLine("Sensory Palette: ${w.sensoryPalette}")
                                    appendLine("Systems & Rules: ${w.magicOrSystemNotes}")
                                    if (w.culturalAndSocialRules.isNotEmpty()) {
                                        appendLine()
                                        appendLine("Cultural Rules:")
                                        w.culturalAndSocialRules.forEach { appendLine("• $it") }
                                    }
                                    if (w.loreHooks.isNotEmpty()) {
                                        appendLine()
                                        appendLine("Lore Hooks:")
                                        w.loreHooks.forEach { appendLine("• $it") }
                                    }
                                }
                                onSendToEditor(w.realmName, text)
                            }
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open in Editor")
                        }
                    }
                }

                if (showEditDialog) {
                    EditWorldDialog(
                        world = w,
                        onDismiss = { showEditDialog = false },
                        onSave = { updated ->
                            toolsViewModel.updateWorldLore(updated)
                            showEditDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditWorldDialog(
    world: WorldLore,
    onDismiss: () -> Unit,
    onSave: (WorldLore) -> Unit
) {
    var name by remember(world) { mutableStateOf(world.realmName) }
    var era by remember(world) { mutableStateOf(world.eraAndAtmosphere) }
    var sensory by remember(world) { mutableStateOf(world.sensoryPalette) }
    var notes by remember(world) { mutableStateOf(world.magicOrSystemNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit World Lore") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Realm Name") }, singleLine = true)
                OutlinedTextField(value = era, onValueChange = { era = it }, label = { Text("Era & Atmosphere") }, minLines = 2)
                OutlinedTextField(value = sensory, onValueChange = { sensory = it }, label = { Text("Sensory Palette") }, minLines = 2)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Systems & Craft") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        world.copy(
                            realmName = name.ifBlank { world.realmName },
                            eraAndAtmosphere = era,
                            sensoryPalette = sensory,
                            magicOrSystemNotes = notes
                        )
                    )
                }
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryBibleTab(
    storyElementsState: DataState<List<StoryElement>>,
    onDeleteStoryElement: (String) -> Unit,
    onSendToEditor: (String, String) -> Unit
) {
    var filterType by remember { mutableStateOf<StoryElementType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filterType == null,
                onClick = { filterType = null },
                label = { Text("All Entries") }
            )
            FilterChip(
                selected = filterType == StoryElementType.PLOT_OUTLINE,
                onClick = { filterType = StoryElementType.PLOT_OUTLINE },
                label = { Text("Plots") }
            )
            FilterChip(
                selected = filterType == StoryElementType.CHARACTER,
                onClick = { filterType = StoryElementType.CHARACTER },
                label = { Text("Characters") }
            )
            FilterChip(
                selected = filterType == StoryElementType.WORLD_LORE,
                onClick = { filterType = StoryElementType.WORLD_LORE },
                label = { Text("Worlds") }
            )
        }

        when (storyElementsState) {
            is DataState.Loading -> {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is DataState.Error -> {
                LiteraryCard { Text(storyElementsState.message, color = MaterialTheme.colorScheme.error) }
            }
            is DataState.Success -> {
                val filtered = storyElementsState.data.filter {
                    filterType == null || it.elementType == filterType!!.name
                }
                if (filtered.isEmpty()) {
                    LiteraryCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("Your Story Bible Is Quiet", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Save plots, characters, or world dossiers from the Storytelling Studio to archive them here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    filtered.forEach { element ->
                        val formattedDetails = remember(element.id, element.detailsJson) {
                            formatStoryElementDetails(element)
                        }
                        LiteraryCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = element.elementType.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { onDeleteStoryElement(element.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete ${element.title}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Text(element.title, style = MaterialTheme.typography.titleLarge)
                            if (!element.genre.isNullOrBlank()) {
                                Text(
                                    text = element.genre,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (element.summary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(element.summary, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (formattedDetails.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = formattedDetails,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    val manuscript = buildString {
                                        appendLine(element.title)
                                        if (!element.genre.isNullOrBlank()) appendLine("Genre: ${element.genre}")
                                        appendLine()
                                        if (element.summary.isNotBlank()) {
                                            appendLine(element.summary)
                                            appendLine()
                                        }
                                        appendLine(formattedDetails)
                                    }
                                    onSendToEditor(element.title, manuscript)
                                }
                            ) {
                                Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open in Editor")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierField(label: String, value: String) {
    if (value.isBlank()) return
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatStoryElementDetails(element: StoryElement): String {
    return try {
        when (element.elementType) {
            StoryElementType.PLOT_OUTLINE.name -> {
                val arr = JSONArray(element.detailsJson)
                buildString {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        appendLine("${i + 1}. [${obj.optString("actLabel")}] ${obj.optString("title")}")
                        appendLine("   ${obj.optString("description")}")
                    }
                }.trim()
            }
            else -> {
                val obj = JSONObject(element.detailsJson)
                buildString {
                    obj.keys().forEach { key ->
                        val v = obj.opt(key)
                        val label = key.replace(Regex("([A-Z])"), " $1")
                            .replaceFirstChar { it.uppercase() }
                        if (v is JSONArray) {
                            appendLine("$label:")
                            for (i in 0 until v.length()) {
                                appendLine(" • ${v.getString(i)}")
                            }
                        } else if (v != null && v.toString().isNotBlank()) {
                            appendLine("$label: $v")
                        }
                    }
                }.trim()
            }
        }
    } catch (_: Exception) {
        element.detailsJson
    }
}
