package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curated.LiteraryCuratedCatalog
import com.example.data.model.LiteraryDocument
import com.example.data.model.UserProfile
import com.example.ui.components.GildedDivider
import com.example.ui.components.LiteraryCard
import com.example.ui.components.SwanEmblem
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.viewmodel.DataState
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    displayName: String,
    userProfile: UserProfile?,
    documentsState: DataState<List<LiteraryDocument>>,
    onNewDocument: () -> Unit,
    onNewPoetry: () -> Unit,
    onOpenDocument: (LiteraryDocument) -> Unit,
    onNavigateLibrary: () -> Unit,
    onNavigateDictionary: () -> Unit,
    onNavigateRhymes: () -> Unit,
    onNavigateGrammar: () -> Unit,
    onNavigateStorytelling: () -> Unit,
    onNavigateInspiration: () -> Unit,
    onNavigateLiterature: () -> Unit,
    onOpenPersonalization: () -> Unit,
    onOpenAccount: () -> Unit
) {
    val activeDocs = when (documentsState) {
        is DataState.Success -> documentsState.data.filter { !it.isTrashed }
        else -> emptyList()
    }
    val favouriteDocs = activeDocs.filter { it.isFavourite }
    val recentDocs = activeDocs.sortedByDescending { (it.updatedAt ?: it.createdAt) ?: Timestamp(0, 0) }.take(6)
    val totalWords = activeDocs.sumOf { it.wordCount }
    val poemCount = activeDocs.count { it.category == "Poems" }
    val dailyGoal = (userProfile?.dailyWordGoal ?: 500L).coerceAtLeast(1L)
    val goalProgress = (totalWords.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)

    val wordOfDay = LiteraryCuratedCatalog.wordOfTheDay()
    val quoteOfDay = LiteraryCuratedCatalog.quoteOfTheDay()
    val gold = LocalManuscriptPalette.current.accentGold

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Welcome Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SwanEmblem(size = 54.dp)
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "SINTRAVERSE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = gold
                                        )
                                        Text(
                                            text = "Welcome back, ${displayName.substringBefore(" ").ifBlank { "Writer" }}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Where Words Find Their Universe.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = onOpenPersonalization,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("dashboard_theme_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Palette,
                                            contentDescription = "Themes & Personalization",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenAccount,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("dashboard_account_button")
                                    ) {
                                        Icon(
                                            Icons.Default.AccountCircle,
                                            contentDescription = "Author Account",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = onNewDocument,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("new_document_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("New Document")
                                }
                                FilledTonalButton(
                                    onClick = onNewPoetry,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("new_poetry_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(Icons.Default.HistoryEdu, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("New Poetry")
                                }
                            }
                        }
                    }
                }
            }

            // Writing Statistics & Goal Card
            item {
                LiteraryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Writing Statistics", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Goal: $dailyGoal words",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatPill("Total Words", totalWords.toString())
                        StatPill("Works", activeDocs.size.toString())
                        StatPill("Poems", poemCount.toString())
                        StatPill("Favourites", favouriteDocs.size.toString())
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${(goalProgress * 100).toInt()}% toward your corpus milestone",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Studio Access Tiles
            item {
                Text("Literary Chambers", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 3
                ) {
                    ChamberTile(
                        title = "My Library",
                        subtitle = "Notes & manuscripts",
                        icon = Icons.Default.FolderCopy,
                        onClick = onNavigateLibrary,
                        modifier = Modifier.weight(1f).testTag("chamber_library")
                    )
                    ChamberTile(
                        title = "Dictionary",
                        subtitle = "Etymology & usage",
                        icon = Icons.Default.MenuBook,
                        onClick = onNavigateDictionary,
                        modifier = Modifier.weight(1f).testTag("chamber_dictionary")
                    )
                    ChamberTile(
                        title = "Poet's Corner",
                        subtitle = "Rhymes & scansion",
                        icon = Icons.Default.Create,
                        onClick = onNavigateRhymes,
                        modifier = Modifier.weight(1f).testTag("chamber_rhymes")
                    )
                    ChamberTile(
                        title = "Grammar AI",
                        subtitle = "Non-destructive edits",
                        icon = Icons.Default.Spellcheck,
                        onClick = onNavigateGrammar,
                        modifier = Modifier.weight(1f).testTag("chamber_grammar")
                    )
                    ChamberTile(
                        title = "Story Studio",
                        subtitle = "Plot, cast & worlds",
                        icon = Icons.Default.AutoAwesome,
                        onClick = onNavigateStorytelling,
                        modifier = Modifier.weight(1f).testTag("chamber_story")
                    )
                    ChamberTile(
                        title = "Inspiration",
                        subtitle = "Devices & canon",
                        icon = Icons.Default.AutoStories,
                        onClick = onNavigateInspiration,
                        modifier = Modifier.weight(1f).testTag("chamber_inspiration")
                    )
                }
            }

            // Daily Inspiration Snippet
            item {
                LiteraryCard(onClick = onNavigateInspiration) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WORD OF THE DAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = gold
                        )
                        TextButton(onClick = onNavigateLiterature) {
                            Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Read Canon")
                        }
                    }
                    Text(
                        text = "${wordOfDay.word}  ${wordOfDay.phonetic}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = wordOfDay.definition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    GildedDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "“${quoteOfDay.quote}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "— ${quoteOfDay.author}, ${quoteOfDay.work}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Recent Documents
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Manuscripts", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onNavigateLibrary) {
                        Text("View All")
                    }
                }
            }

            when (documentsState) {
                is DataState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is DataState.Error -> {
                    item {
                        LiteraryCard {
                            Text(
                                text = documentsState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                is DataState.Success -> {
                    if (recentDocs.isEmpty()) {
                        item {
                            LiteraryCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.TheaterComedy,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("Your Desk Awaits", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Begin a fresh manuscript or poem to see your recent drafts and statistics blossom here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(recentDocs, key = { it.id }) { doc ->
                                    RecentDocumentCard(doc = doc, onClick = { onOpenDocument(doc) })
                                }
                            }
                        }
                    }

                    if (favouriteDocs.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text("Favourite Works", style = MaterialTheme.typography.titleLarge)
                        }
                        items(favouriteDocs.take(4), key = { "fav_${it.id}" }) { doc ->
                            LiteraryCard(onClick = { onOpenDocument(doc) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = doc.title.ifBlank { "Untitled" },
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${doc.category} • ${doc.wordCount} words",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = "Favourite",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChamberTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .widthIn(min = 104.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentDocumentCard(
    doc: LiteraryDocument,
    onClick: () -> Unit
) {
    val dateLabel = remember(doc.updatedAt, doc.createdAt) {
        val date = (doc.updatedAt ?: doc.createdAt)?.toDate() ?: java.util.Date()
        SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
    }

    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = doc.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = doc.title.ifBlank { "Untitled Manuscript" },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = doc.content.ifBlank { "Empty page awaiting words..." },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${doc.wordCount} words • $dateLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
