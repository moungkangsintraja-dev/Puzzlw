package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentCategory
import com.example.data.model.LiteraryDocument
import com.example.data.model.Notebook
import com.example.ui.components.LiteraryCard
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.viewmodel.DataState
import java.text.SimpleDateFormat
import java.util.Locale

private enum class LibraryScope(val label: String) {
    ALL("All Works"),
    FAVOURITES("Favourites"),
    NOTEBOOKS("Notebooks"),
    TRASH("Trash")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    documentsState: DataState<List<LiteraryDocument>>,
    notebooksState: DataState<List<Notebook>>,
    onOpenDocument: (LiteraryDocument) -> Unit,
    onNewDocument: (DocumentCategory, String?) -> Unit,
    onToggleFavourite: (LiteraryDocument) -> Unit,
    onTogglePinned: (LiteraryDocument) -> Unit,
    onMoveToTrash: (LiteraryDocument) -> Unit,
    onRestoreFromTrash: (LiteraryDocument) -> Unit,
    onDeletePermanently: (LiteraryDocument) -> Unit,
    onCreateNotebook: (String, String?, String?) -> Unit,
    onDeleteNotebook: (Notebook) -> Unit,
    onSendToGrammar: (LiteraryDocument) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf(LibraryScope.ALL) }
    var selectedCategory by remember { mutableStateOf<DocumentCategory?>(null) }
    var selectedNotebookId by remember { mutableStateOf<String?>(null) }
    var showCreateNotebookDialog by remember { mutableStateOf(false) }

    val gold = LocalManuscriptPalette.current.accentGold
    val allDocs = (documentsState as? DataState.Success)?.data.orEmpty()
    val notebooks = (notebooksState as? DataState.Success)?.data.orEmpty()

    val filteredDocs = remember(allDocs, searchQuery, scope, selectedCategory, selectedNotebookId) {
        allDocs.filter { doc ->
            val scopeMatch = when (scope) {
                LibraryScope.ALL -> !doc.isTrashed
                LibraryScope.FAVOURITES -> !doc.isTrashed && doc.isFavourite
                LibraryScope.NOTEBOOKS -> !doc.isTrashed && (selectedNotebookId == null || doc.notebookId == selectedNotebookId)
                LibraryScope.TRASH -> doc.isTrashed
            }
            val catMatch = selectedCategory == null || doc.category.equals(selectedCategory!!.displayName, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                doc.title.contains(q, ignoreCase = true) ||
                doc.content.contains(q, ignoreCase = true) ||
                doc.tags.any { it.contains(q, ignoreCase = true) }
            scopeMatch && catMatch && queryMatch
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onNewDocument(
                        selectedCategory ?: DocumentCategory.PERSONAL_NOTES,
                        if (scope == LibraryScope.NOTEBOOKS) selectedNotebookId else null
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("library_new_doc_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create new note or manuscript")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Literary Library", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "Notebooks, manuscripts, poems & private archive",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showCreateNotebookDialog = true },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("create_notebook_btn")
                        ) {
                            Icon(
                                Icons.Default.CreateNewFolder,
                                contentDescription = "New Notebook",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search titles, prose, or #tags") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )
                }

                // Scope Tabs
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibraryScope.entries.forEach { s ->
                            FilterChip(
                                selected = scope == s,
                                onClick = {
                                    scope = s
                                    if (s != LibraryScope.NOTEBOOKS) selectedNotebookId = null
                                },
                                label = { Text(s.label) },
                                modifier = Modifier.testTag("library_scope_${s.name.lowercase()}")
                            )
                        }
                    }
                }

                // Notebooks Shelf when Notebooks scope active
                if (scope == LibraryScope.NOTEBOOKS) {
                    item {
                        if (notebooks.isEmpty()) {
                            LiteraryCard {
                                Text("No Notebooks Yet", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Create a dedicated notebook for a novel, poetry anthology, or research dossier.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { showCreateNotebookDialog = true }) {
                                    Text("Create Notebook")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedNotebookId == null,
                                    onClick = { selectedNotebookId = null },
                                    label = { Text("All Notebooks") }
                                )
                                notebooks.forEach { nb ->
                                    FilterChip(
                                        selected = selectedNotebookId == nb.id,
                                        onClick = {
                                            selectedNotebookId = if (selectedNotebookId == nb.id) null else nb.id
                                        },
                                        leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(nb.name) }
                                    )
                                }
                            }
                            selectedNotebookId?.let { activeId ->
                                val activeNb = notebooks.find { it.id == activeId }
                                if (activeNb != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = activeNb.description ?: "Notebook",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic
                                        )
                                        TextButton(onClick = {
                                            onDeleteNotebook(activeNb)
                                            selectedNotebookId = null
                                        }) {
                                            Text("Delete Notebook", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Chips
                if (scope != LibraryScope.TRASH) {
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All Categories") }
                            )
                            DocumentCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    },
                                    label = { Text(cat.displayName) }
                                )
                            }
                        }
                    }
                }

                when (documentsState) {
                    is DataState.Loading -> {
                        item {
                            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is DataState.Error -> {
                        item {
                            LiteraryCard {
                                Text(documentsState.message, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    is DataState.Success -> {
                        if (filteredDocs.isEmpty()) {
                            item {
                                LiteraryCard {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.Book,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = if (scope == LibraryScope.TRASH) "Trash is Empty" else "No Matching Works",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (scope == LibraryScope.TRASH) "Deleted works can be restored from here."
                                            else "Tap + to start a new poem, story, essay, or personal note.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredDocs, key = { it.id }) { doc ->
                                val dateLabel = (doc.updatedAt ?: doc.createdAt)?.toDate() ?: java.util.Date()
                                val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                                    .format(dateLabel)

                                LiteraryCard(onClick = { if (!doc.isTrashed) onOpenDocument(doc) }) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (doc.isPinned) {
                                                Icon(
                                                    Icons.Default.PushPin,
                                                    contentDescription = "Pinned",
                                                    tint = gold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = doc.category.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "${doc.wordCount} words • $dateStr",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = doc.title.ifBlank { "Untitled Manuscript" },
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (doc.content.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = doc.content,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (doc.tags.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            doc.tags.forEach { t ->
                                                AssistChip(onClick = { searchQuery = t }, label = { Text("#$t") })
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (doc.isTrashed) {
                                            TextButton(onClick = { onRestoreFromTrash(doc) }) {
                                                Icon(Icons.Default.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Restore")
                                            }
                                            TextButton(onClick = { onDeletePermanently(doc) }) {
                                                Icon(
                                                    Icons.Default.DeleteForever,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("Delete", color = MaterialTheme.colorScheme.error)
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { onSendToGrammar(doc) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Default.Spellcheck, contentDescription = "Send to Grammar Assistant")
                                            }
                                            IconButton(
                                                onClick = { onTogglePinned(doc) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    Icons.Default.PushPin,
                                                    contentDescription = "Toggle pin",
                                                    tint = if (doc.isPinned) gold else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleFavourite(doc) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    if (doc.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = "Toggle favourite",
                                                    tint = if (doc.isFavourite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveToTrash(doc) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Move to trash")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showCreateNotebookDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateNotebookDialog = false },
            title = { Text("New Literary Notebook") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Notebook Title") },
                        placeholder = { Text("e.g. Winter Sonnets") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateNotebook(name, desc.ifBlank { null }, "burgundy")
                            showCreateNotebookDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateNotebookDialog = false }) { Text("Cancel") }
            }
        )
    }
}
