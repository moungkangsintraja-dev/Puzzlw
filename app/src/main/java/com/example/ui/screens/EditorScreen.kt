package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.export.DocumentExporter
import com.example.data.model.DocumentCategory
import com.example.data.model.EditorFontChoice
import com.example.data.model.HeadingLevel
import com.example.data.model.ListStyleType
import com.example.data.model.RichTextCodec
import com.example.data.model.TextAlignMode
import com.example.ui.components.FloatingDictionaryContent
import com.example.ui.components.PoetRhymeContent
import com.example.ui.components.PoemStructureContent
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.theme.toFontFamily
import com.example.ui.viewmodel.CompanionPanelMode
import com.example.ui.viewmodel.SaveStatus
import com.example.ui.viewmodel.SintraverseViewModel
import com.example.ui.viewmodel.ToolsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: SintraverseViewModel,
    toolsViewModel: ToolsViewModel,
    onBack: () -> Unit,
    onOpenPersonalization: () -> Unit,
    onSendToGrammarAssistant: (String) -> Unit
) {
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val dictQuery by toolsViewModel.dictionaryQuery.collectAsStateWithLifecycle()
    val dictState by toolsViewModel.dictionaryState.collectAsStateWithLifecycle()
    val recentWords by toolsViewModel.recentWords.collectAsStateWithLifecycle()
    val rhymeQuery by toolsViewModel.rhymeQuery.collectAsStateWithLifecycle()
    val rhymeState by toolsViewModel.rhymeState.collectAsStateWithLifecycle()
    val selectedRhymeCat by toolsViewModel.selectedRhymeCategory.collectAsStateWithLifecycle()
    val syllableFilter by toolsViewModel.syllableFilter.collectAsStateWithLifecycle()
    val poemAnalysisState by toolsViewModel.poemAnalysisState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val palette = LocalManuscriptPalette.current

    var showFontMenu by remember { mutableStateOf(false) }
    var showHeadingMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showTextColorMenu by remember { mutableStateOf(false) }
    var showHighlightMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var newTagText by remember { mutableStateOf("") }
    var showTagBar by remember { mutableStateOf(false) }

    // Real SAF Exporters (PDF, DOCX, TXT)
    val safeBaseName = remember(editorState.title) {
        editorState.title.ifBlank { "sintraverse_manuscript" }
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(40)
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                DocumentExporter.exportPdf(context, uri, viewModel.toCurrentExportDocument())
                    .onSuccess { viewModel.showMessage("Exported as PDF successfully.") }
                    .onFailure { viewModel.showMessage(it.message ?: "PDF export failed.") }
            }
        }
    }

    val docxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                DocumentExporter.exportDocx(context, uri, viewModel.toCurrentExportDocument())
                    .onSuccess { viewModel.showMessage("Exported as DOCX successfully.") }
                    .onFailure { viewModel.showMessage(it.message ?: "DOCX export failed.") }
            }
        }
    }

    val txtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                DocumentExporter.exportTxt(context, uri, viewModel.toCurrentExportDocument())
                    .onSuccess { viewModel.showMessage("Exported as TXT successfully.") }
                    .onFailure { viewModel.showMessage(it.message ?: "TXT export failed.") }
            }
        }
    }

    BackHandler {
        if (editorState.isDistractionFree) {
            viewModel.toggleDistractionFree()
        } else if (editorState.companionPanel != CompanionPanelMode.NONE) {
            viewModel.setCompanionPanel(CompanionPanelMode.NONE)
        } else {
            viewModel.saveNow()
            onBack()
        }
    }

    val activeFont = editorState.fontOverride ?: EditorFontChoice.fromString(preferences.editorFont)
    val fontSizeSp = preferences.fontSizeSp.toInt()
    val lineHeightSp = (fontSizeSp * preferences.lineSpacingMultiplier).sp
    val currentPara = editorState.currentParagraphMeta
    val textAlign = when (currentPara.alignment) {
        TextAlignMode.CENTER -> TextAlign.Center
        TextAlignMode.RIGHT -> TextAlign.End
        TextAlignMode.JUSTIFY -> TextAlign.Justify
        TextAlignMode.LEFT -> TextAlign.Start
    }

    val richVisualTransformation = remember(editorState.richData, fontSizeSp) {
        VisualTransformation { text ->
            val annotated = RichTextCodec.buildAnnotatedString(
                text = text.text,
                richData = editorState.richData,
                baseFontSizeSp = fontSizeSp
            )
            TransformedText(annotated, OffsetMapping.Identity)
        }
    }

    val wordCount = editorState.wordCount
    val charCount = editorState.characterCount
    val readingMinutes = ((wordCount / 200.0).let { if (it < 1 && wordCount > 0) 1 else it.toInt() })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar (hidden in Distraction-Free Full-Screen Mode)
        if (!editorState.isDistractionFree) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                viewModel.saveNow()
                                onBack()
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = editorState.category.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = when (editorState.saveStatus) {
                                        SaveStatus.SAVING -> Icons.Default.CloudUpload
                                        else -> Icons.Default.CloudDone
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = if (editorState.saveStatus == SaveStatus.ERROR) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = when (editorState.saveStatus) {
                                        SaveStatus.IDLE -> "Ready"
                                        SaveStatus.UNSAVED -> "Unsaved edits..."
                                        SaveStatus.SAVING -> "Autosaving..."
                                        SaveStatus.SAVED -> "Saved to Cloud"
                                        SaveStatus.ERROR -> "Sync error"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.saveNow() },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save manually")
                        }

                        // Instant Dictionary Lookup on selected/cursor word
                        IconButton(
                            onClick = {
                                val word = viewModel.extractSelectedOrCursorWord()
                                if (word.isNotBlank()) toolsViewModel.lookupWord(word)
                                viewModel.setCompanionPanel(CompanionPanelMode.DICTIONARY)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_dictionary_btn")
                        ) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = "Floating Dictionary",
                                tint = if (editorState.companionPanel == CompanionPanelMode.DICTIONARY)
                                    MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Inline Rhyming Assistant
                        IconButton(
                            onClick = {
                                val word = viewModel.extractSelectedOrCursorWord()
                                if (word.isNotBlank()) toolsViewModel.searchRhymes(word)
                                viewModel.setCompanionPanel(CompanionPanelMode.RHYMES)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_rhymes_btn")
                        ) {
                            Icon(
                                Icons.Default.Create,
                                contentDescription = "Inline Rhyming Assistant",
                                tint = if (editorState.companionPanel == CompanionPanelMode.RHYMES)
                                    MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleDistractionFree() },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_fullscreen_btn")
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Distraction-free full screen")
                        }

                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More editor options")
                            }
                            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(if (editorState.isFavourite) "Remove Favourite" else "Mark Favourite") },
                                    leadingIcon = {
                                        Icon(if (editorState.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null)
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.toggleEditorFavourite()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Poem Meter & Structure") },
                                    leadingIcon = { Icon(Icons.Default.HistoryEdu, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.setCompanionPanel(CompanionPanelMode.POEM_ANALYZER)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Analyze in Grammar Assistant") },
                                    leadingIcon = { Icon(Icons.Default.Spellcheck, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        onSendToGrammarAssistant(editorState.textFieldValue.text)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Find & Replace") },
                                    leadingIcon = { Icon(Icons.Default.FindReplace, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.toggleFindReplace()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Copy Entire Manuscript") },
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        clipboard.setText(AnnotatedString("${editorState.title}\n\n${editorState.textFieldValue.text}"))
                                        viewModel.showMessage("Copied to clipboard.")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Toggle Page View") },
                                    leadingIcon = { Icon(Icons.Default.ViewAgenda, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.togglePageView()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Theme & Typography") },
                                    leadingIcon = { Icon(Icons.Default.Palette, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        onOpenPersonalization()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export Document...") },
                                    leadingIcon = { Icon(Icons.Default.Download, null) },
                                    onClick = {
                                        showMoreMenu = false
                                        showExportMenu = true
                                    }
                                )
                            }

                            DropdownMenu(expanded = showExportMenu, onDismissRequest = { showExportMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Export as PDF (.pdf)") },
                                    onClick = {
                                        showExportMenu = false
                                        pdfLauncher.launch("$safeBaseName.pdf")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export as Word (.docx)") },
                                    onClick = {
                                        showExportMenu = false
                                        docxLauncher.launch("$safeBaseName.docx")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export as Plain Text (.txt)") },
                                    onClick = {
                                        showExportMenu = false
                                        txtLauncher.launch("$safeBaseName.txt")
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Rich Formatting Ribbon (Microsoft Word style)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = editorState.canUndo,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = editorState.canRedo,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }

                    RibbonToggle(
                        icon = Icons.Default.FormatBold,
                        description = "Bold",
                        selected = editorState.activeBold,
                        onClick = { viewModel.toggleBold() },
                        testTag = "ribbon_bold"
                    )
                    RibbonToggle(
                        icon = Icons.Default.FormatItalic,
                        description = "Italic",
                        selected = editorState.activeItalic,
                        onClick = { viewModel.toggleItalic() },
                        testTag = "ribbon_italic"
                    )
                    RibbonToggle(
                        icon = Icons.Default.FormatUnderlined,
                        description = "Underline",
                        selected = editorState.activeUnderline,
                        onClick = { viewModel.toggleUnderline() },
                        testTag = "ribbon_underline"
                    )

                    // Heading Dropdown
                    Box {
                        AssistChip(
                            onClick = { showHeadingMenu = true },
                            label = { Text(currentPara.heading.name) }
                        )
                        DropdownMenu(expanded = showHeadingMenu, onDismissRequest = { showHeadingMenu = false }) {
                            HeadingLevel.entries.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(if (level == HeadingLevel.BODY) "Body Text" else "Heading ${level.name}") },
                                    onClick = {
                                        showHeadingMenu = false
                                        viewModel.setHeading(level)
                                    }
                                )
                            }
                        }
                    }

                    // Font Family Selector right in editor
                    Box {
                        AssistChip(
                            onClick = { showFontMenu = true },
                            label = { Text(activeFont.displayName, fontFamily = activeFont.toFontFamily()) },
                            modifier = Modifier.testTag("ribbon_font_selector")
                        )
                        DropdownMenu(expanded = showFontMenu, onDismissRequest = { showFontMenu = false }) {
                            EditorFontChoice.entries.forEach { font ->
                                DropdownMenuItem(
                                    text = { Text(font.displayName, fontFamily = font.toFontFamily()) },
                                    onClick = {
                                        showFontMenu = false
                                        viewModel.setEditorFont(font)
                                    }
                                )
                            }
                        }
                    }

                    // Font Size Controls
                    TextButton(onClick = { viewModel.setFontSize((preferences.fontSizeSp - 1).toInt()) }) {
                        Text("A-")
                    }
                    Text("${preferences.fontSizeSp}", style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { viewModel.setFontSize((preferences.fontSizeSp + 1).toInt()) }) {
                        Text("A+")
                    }

                    // Text Color Picker
                    Box {
                        IconButton(onClick = { showTextColorMenu = true }) {
                            Icon(Icons.Default.FormatColorText, contentDescription = "Text color")
                        }
                        DropdownMenu(expanded = showTextColorMenu, onDismissRequest = { showTextColorMenu = false }) {
                            listOf(
                                "Default Ink" to null,
                                "Burgundy" to "#8C2D3D",
                                "Muted Gold" to "#C8A45D",
                                "Forest Emerald" to "#3B6E52",
                                "Deep Sapphire" to "#3A5A8C",
                                "Espresso Brown" to "#4E342E"
                            ).forEach { (label, hex) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        showTextColorMenu = false
                                        viewModel.applyTextColor(hex)
                                    }
                                )
                            }
                        }
                    }

                    // Highlight Color Picker
                    Box {
                        IconButton(onClick = { showHighlightMenu = true }) {
                            Icon(Icons.Default.FormatColorFill, contentDescription = "Highlight color")
                        }
                        DropdownMenu(expanded = showHighlightMenu, onDismissRequest = { showHighlightMenu = false }) {
                            listOf(
                                "No Highlight" to null,
                                "Amber Glow" to "#55C8A45D",
                                "Rose Tint" to "#558C2D3D",
                                "Sage Wash" to "#554E7A5B",
                                "Parchment Gold" to "#66E5C158"
                            ).forEach { (label, hex) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        showHighlightMenu = false
                                        viewModel.applyHighlightColor(hex)
                                    }
                                )
                            }
                        }
                    }

                    // Alignment
                    RibbonToggle(
                        icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                        description = "Align Left",
                        selected = currentPara.alignment == TextAlignMode.LEFT,
                        onClick = { viewModel.setAlignment(TextAlignMode.LEFT) }
                    )
                    RibbonToggle(
                        icon = Icons.Default.FormatAlignCenter,
                        description = "Align Center",
                        selected = currentPara.alignment == TextAlignMode.CENTER,
                        onClick = { viewModel.setAlignment(TextAlignMode.CENTER) }
                    )
                    RibbonToggle(
                        icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                        description = "Align Right",
                        selected = currentPara.alignment == TextAlignMode.RIGHT,
                        onClick = { viewModel.setAlignment(TextAlignMode.RIGHT) }
                    )
                    RibbonToggle(
                        icon = Icons.Default.FormatAlignJustify,
                        description = "Justify",
                        selected = currentPara.alignment == TextAlignMode.JUSTIFY,
                        onClick = { viewModel.setAlignment(TextAlignMode.JUSTIFY) }
                    )

                    // Lists & Indent
                    RibbonToggle(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        description = "Bullet List",
                        selected = currentPara.listType == ListStyleType.BULLET,
                        onClick = { viewModel.toggleListStyle(ListStyleType.BULLET) }
                    )
                    RibbonToggle(
                        icon = Icons.Default.FormatListNumbered,
                        description = "Numbered List",
                        selected = currentPara.listType == ListStyleType.NUMBERED,
                        onClick = { viewModel.toggleListStyle(ListStyleType.NUMBERED) }
                    )
                    IconButton(onClick = { viewModel.changeIndent(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.FormatIndentDecrease, contentDescription = "Decrease indent")
                    }
                    IconButton(onClick = { viewModel.changeIndent(1) }) {
                        Icon(Icons.AutoMirrored.Filled.FormatIndentIncrease, contentDescription = "Increase indent")
                    }

                    // Category Chip
                    Box {
                        AssistChip(
                            onClick = { showCategoryMenu = true },
                            label = { Text(editorState.category.displayName) }
                        )
                        DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                            DocumentCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.displayName) },
                                    onClick = {
                                        showCategoryMenu = false
                                        viewModel.updateCategory(cat)
                                    }
                                )
                            }
                        }
                    }

                    AssistChip(
                        onClick = { showTagBar = !showTagBar },
                        label = { Text("Tags (${editorState.tags.size})") }
                    )
                }
            }

            // Optional Tag Bar
            AnimatedVisibility(visible = showTagBar) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        editorState.tags.forEach { tag ->
                            FilterChip(
                                selected = true,
                                onClick = { viewModel.removeTag(tag) },
                                label = { Text("#$tag ×") }
                            )
                        }
                        OutlinedTextField(
                            value = newTagText,
                            onValueChange = { newTagText = it },
                            placeholder = { Text("Add tag...") },
                            singleLine = true,
                            modifier = Modifier.width(150.dp)
                        )
                        TextButton(
                            onClick = {
                                viewModel.addTag(newTagText)
                                newTagText = ""
                            }
                        ) {
                            Text("Add")
                        }
                    }
                }
            }

            // Find & Replace Bar
            AnimatedVisibility(visible = editorState.showFindReplace) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editorState.findQuery,
                            onValueChange = viewModel::updateFindQuery,
                            label = { Text("Find") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editorState.replaceQuery,
                            onValueChange = viewModel::updateReplaceQuery,
                            label = { Text("Replace") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.replaceNextMatch() }) { Text("Next") }
                        TextButton(onClick = { viewModel.replaceAllMatches() }) { Text("All") }
                        IconButton(onClick = { viewModel.toggleFindReplace() }) {
                            Icon(Icons.Default.Close, contentDescription = "Close find and replace")
                        }
                    }
                }
            }
        }

        // Main Split-Screen Responsive Editor + Floating Companion Area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 720.dp
            val showPanel = editorState.companionPanel != CompanionPanelMode.NONE && !editorState.isDistractionFree

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    ManuscriptArea(
                        title = editorState.title,
                        onTitleChange = viewModel::updateTitle,
                        textFieldValue = editorState.textFieldValue,
                        onValueChange = viewModel::onEditorValueChange,
                        fontFamily = activeFont.toFontFamily(),
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        textAlign = textAlign,
                        indentDp = currentPara.indentLevel * 18,
                        pageViewEnabled = preferences.pageViewEnabled,
                        visualTransformation = richVisualTransformation,
                        pageBackground = palette.pageBackground,
                        pageText = palette.pageText,
                        pageBorder = palette.pageBorder,
                        accentGold = palette.accentGold,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    if (showPanel) {
                        CompanionPanelContainer(
                            mode = editorState.companionPanel,
                            onClose = { viewModel.setCompanionPanel(CompanionPanelMode.NONE) },
                            onSwitchMode = { viewModel.setCompanionPanel(it) },
                            toolsViewModel = toolsViewModel,
                            poemText = editorState.textFieldValue.text,
                            onInsertIntoManuscript = { word ->
                                viewModel.insertTextAtCursor(word)
                                viewModel.showMessage("Inserted \"$word\" into manuscript.")
                            },
                            modifier = Modifier
                                .width(360.dp)
                                .fillMaxHeight()
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    ManuscriptArea(
                        title = editorState.title,
                        onTitleChange = viewModel::updateTitle,
                        textFieldValue = editorState.textFieldValue,
                        onValueChange = viewModel::onEditorValueChange,
                        fontFamily = activeFont.toFontFamily(),
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        textAlign = textAlign,
                        indentDp = currentPara.indentLevel * 14,
                        pageViewEnabled = preferences.pageViewEnabled,
                        visualTransformation = richVisualTransformation,
                        pageBackground = palette.pageBackground,
                        pageText = palette.pageText,
                        pageBorder = palette.pageBorder,
                        accentGold = palette.accentGold,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    if (showPanel) {
                        CompanionPanelContainer(
                            mode = editorState.companionPanel,
                            onClose = { viewModel.setCompanionPanel(CompanionPanelMode.NONE) },
                            onSwitchMode = { viewModel.setCompanionPanel(it) },
                            toolsViewModel = toolsViewModel,
                            poemText = editorState.textFieldValue.text,
                            onInsertIntoManuscript = { word ->
                                viewModel.insertTextAtCursor(word)
                                viewModel.showMessage("Inserted \"$word\" into manuscript.")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp, max = 350.dp)
                        )
                    }
                }
            }

            // Floating Exit Pill when in Distraction-Free Full-Screen Mode
            if (editorState.isDistractionFree) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                        tonalElevation = 3.dp
                    ) {
                        Text(
                            text = "$wordCount words",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    SmallFloatingActionButton(
                        onClick = { viewModel.toggleDistractionFree() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit full screen")
                    }
                }
            }
        }

        // Bottom Status Bar (Word Count, Character Count, Reading Time)
        if (!editorState.isDistractionFree) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$wordCount words  •  $charCount chars  •  ~${readingMinutes}m read",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("editor_word_count")
                    )
                    Text(
                        text = activeFont.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun RibbonToggle(
    icon: ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .size(40.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ManuscriptArea(
    title: String,
    onTitleChange: (String) -> Unit,
    textFieldValue: androidx.compose.ui.text.input.TextFieldValue,
    onValueChange: (androidx.compose.ui.text.input.TextFieldValue) -> Unit,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSizeSp: Int,
    lineHeightSp: androidx.compose.ui.unit.TextUnit,
    textAlign: TextAlign,
    indentDp: Int,
    pageViewEnabled: Boolean,
    visualTransformation: VisualTransformation,
    pageBackground: Color,
    pageText: Color,
    pageBorder: Color,
    accentGold: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(if (pageViewEnabled) 16.dp else 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val sheetModifier = if (pageViewEnabled) {
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .heightIn(min = 560.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(pageBackground)
                .border(1.dp, pageBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 24.dp, vertical = 28.dp)
        } else {
            Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .heightIn(min = 520.dp)
                .background(pageBackground)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        }

        Column(modifier = sheetModifier) {
            if (pageViewEnabled) {
                Text(
                    text = "SINTRAVERSE MANUSCRIPT",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentGold.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            BasicTextField(
                value = title,
                onValueChange = onTitleChange,
                textStyle = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = (fontSizeSp + 8).sp,
                    fontWeight = FontWeight.Bold,
                    color = pageText
                ),
                cursorBrush = SolidColor(accentGold),
                decorationBox = { inner ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                text = "Untitled Manuscript...",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (fontSizeSp + 8).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pageText.copy(alpha = 0.35f)
                                )
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = accentGold.copy(alpha = 0.25f))
            Spacer(Modifier.height(14.dp))

            BasicTextField(
                value = textFieldValue,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = lineHeightSp,
                    textAlign = textAlign,
                    color = pageText
                ),
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(accentGold),
                decorationBox = { inner ->
                    Box(modifier = Modifier.padding(start = indentDp.dp)) {
                        if (textFieldValue.text.isEmpty()) {
                            Text(
                                text = "Begin writing your prose, verse, or literary reflections...",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = fontSizeSp.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = pageText.copy(alpha = 0.38f)
                                )
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 420.dp)
                    .testTag("editor_body_input")
            )
        }
    }
}

@Composable
private fun CompanionPanelContainer(
    mode: CompanionPanelMode,
    onClose: () -> Unit,
    onSwitchMode: (CompanionPanelMode) -> Unit,
    toolsViewModel: ToolsViewModel,
    poemText: String,
    onInsertIntoManuscript: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dictQuery by toolsViewModel.dictionaryQuery.collectAsStateWithLifecycle()
    val dictState by toolsViewModel.dictionaryState.collectAsStateWithLifecycle()
    val recentWords by toolsViewModel.recentWords.collectAsStateWithLifecycle()
    val rhymeQuery by toolsViewModel.rhymeQuery.collectAsStateWithLifecycle()
    val rhymeState by toolsViewModel.rhymeState.collectAsStateWithLifecycle()
    val selectedRhymeCat by toolsViewModel.selectedRhymeCategory.collectAsStateWithLifecycle()
    val syllableFilter by toolsViewModel.syllableFilter.collectAsStateWithLifecycle()
    val poemAnalysisState by toolsViewModel.poemAnalysisState.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = mode == CompanionPanelMode.DICTIONARY,
                        onClick = { if (mode != CompanionPanelMode.DICTIONARY) onSwitchMode(CompanionPanelMode.DICTIONARY) },
                        label = { Text("Dictionary") }
                    )
                    FilterChip(
                        selected = mode == CompanionPanelMode.RHYMES,
                        onClick = { if (mode != CompanionPanelMode.RHYMES) onSwitchMode(CompanionPanelMode.RHYMES) },
                        label = { Text("Rhymes") }
                    )
                    FilterChip(
                        selected = mode == CompanionPanelMode.POEM_ANALYZER,
                        onClick = { if (mode != CompanionPanelMode.POEM_ANALYZER) onSwitchMode(CompanionPanelMode.POEM_ANALYZER) },
                        label = { Text("Scansion") }
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Close, contentDescription = "Close companion panel")
                }
            }
            Spacer(Modifier.height(8.dp))
            when (mode) {
                CompanionPanelMode.DICTIONARY -> {
                    FloatingDictionaryContent(
                        query = dictQuery,
                        onQueryChange = toolsViewModel::updateDictionaryQuery,
                        onSearch = toolsViewModel::lookupWord,
                        state = dictState,
                        recentWords = recentWords,
                        onInsertWord = onInsertIntoManuscript,
                        modifier = Modifier.weight(1f)
                    )
                }
                CompanionPanelMode.RHYMES -> {
                    PoetRhymeContent(
                        query = rhymeQuery,
                        onQueryChange = toolsViewModel::updateRhymeQuery,
                        onSearch = toolsViewModel::searchRhymes,
                        state = rhymeState,
                        selectedCategory = selectedRhymeCat,
                        onSelectCategory = toolsViewModel::selectRhymeCategory,
                        syllableFilter = syllableFilter,
                        onSelectSyllableFilter = toolsViewModel::selectSyllableFilter,
                        onWordClick = onInsertIntoManuscript,
                        insertModeLabel = "Tap any rhyme to insert into poem",
                        modifier = Modifier.weight(1f)
                    )
                }
                CompanionPanelMode.POEM_ANALYZER -> {
                    PoemStructureContent(
                        poemText = poemText,
                        state = poemAnalysisState,
                        onAnalyze = { toolsViewModel.analyzePoem(poemText) },
                        modifier = Modifier.weight(1f)
                    )
                }
                CompanionPanelMode.NONE -> {}
            }
        }
    }
}
