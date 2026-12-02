package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.EditorFontChoice
import com.example.data.model.PageColorMode
import com.example.data.model.SintraverseThemeMode
import com.example.data.model.UserPreferences
import com.example.ui.theme.LocalManuscriptPalette
import com.example.ui.theme.toFontFamily
import kotlin.math.roundToInt

@Composable
fun SwanEmblem(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val gold = LocalManuscriptPalette.current.accentGold
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(gold, gold.copy(alpha = 0.45f), gold)
                ),
                shape = CircleShape
            )
            .padding(3.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.swan_emblem),
            contentDescription = "Sintraverse Swan Emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
fun GildedDivider(modifier: Modifier = Modifier) {
    val gold = LocalManuscriptPalette.current.accentGold
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = gold.copy(alpha = 0.28f)
    )
}

@Composable
fun LiteraryCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = MaterialTheme.colorScheme.outlineVariant
    val baseModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Card(
        modifier = baseModifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, border.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PersonalizationSheet(
    preferences: UserPreferences,
    dailyWordGoal: Long,
    onDismiss: () -> Unit,
    onThemeChange: (SintraverseThemeMode) -> Unit,
    onFontChange: (EditorFontChoice) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onLineSpacingChange: (Double) -> Unit,
    onParagraphSpacingChange: (Int) -> Unit,
    onPageColorChange: (PageColorMode) -> Unit,
    onTogglePageView: () -> Unit,
    onToggleSidebar: () -> Unit,
    onUpdateDailyGoal: (Long) -> Unit
) {
    val activeTheme = SintraverseThemeMode.fromString(preferences.themeMode)
    val activeFont = EditorFontChoice.fromString(preferences.editorFont)
    val activePageColor = PageColorMode.fromString(preferences.pageColorMode)
    var goalText by remember(dailyWordGoal) { mutableStateOf(dailyWordGoal.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Sanctuary Personalization",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close personalization")
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Reading & Writing Theme", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            SintraverseThemeMode.entries.forEach { mode ->
                val selected = mode == activeTheme
                SurfaceThemeOption(
                    title = mode.title,
                    subtitle = mode.subtitle,
                    selected = selected,
                    onClick = { onThemeChange(mode) },
                    modifier = Modifier.testTag("theme_option_${mode.name.lowercase()}")
                )
                Spacer(Modifier.height(6.dp))
            }

            Spacer(Modifier.height(14.dp))
            Text("Editor Serif & Typography", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditorFontChoice.entries.forEach { font ->
                    FilterChip(
                        selected = font == activeFont,
                        onClick = { onFontChange(font) },
                        label = {
                            Text(
                                text = font.displayName,
                                fontFamily = font.toFontFamily()
                            )
                        },
                        modifier = Modifier.testTag("font_chip_${font.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Font Size: ${preferences.fontSizeSp} sp",
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = preferences.fontSizeSp.toFloat(),
                onValueChange = { onFontSizeChange(it.roundToInt()) },
                valueRange = 13f..30f,
                steps = 16
            )

            Text(
                text = "Line Spacing: ${"%.1f".format(preferences.lineSpacingMultiplier)}x",
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = preferences.lineSpacingMultiplier.toFloat(),
                onValueChange = { onLineSpacingChange((it * 10).roundToInt() / 10.0) },
                valueRange = 1.1f..2.2f,
                steps = 10
            )

            Text(
                text = "Paragraph Spacing: ${preferences.paragraphSpacingDp} dp",
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = preferences.paragraphSpacingDp.toFloat(),
                onValueChange = { onParagraphSpacingChange(it.roundToInt()) },
                valueRange = 4f..28f,
                steps = 11
            )

            Spacer(Modifier.height(8.dp))
            Text("Manuscript Page Tint", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PageColorMode.entries.forEach { pageMode ->
                    FilterChip(
                        selected = pageMode == activePageColor,
                        onClick = { onPageColorChange(pageMode) },
                        label = { Text(pageMode.displayName) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Manuscript Page View", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Framed parchment sheet with literary margins",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = preferences.pageViewEnabled,
                    onCheckedChange = { onTogglePageView() }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Expand Navigation Rail on Wide Screens", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Show persistent literary sidebar on tablets/desktop",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = preferences.showSidebarOnWide,
                    onCheckedChange = { onToggleSidebar() }
                )
            }

            Spacer(Modifier.height(12.dp))
            Text("Daily Word Goal", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { s -> goalText = s.filter { it.isDigit() }.take(6) },
                    label = { Text("Words per day") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val parsed = goalText.toLongOrNull() ?: 500L
                        onUpdateDailyGoal(parsed.coerceIn(50L, 50_000L))
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Set")
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SurfaceThemeOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surfaceContainerLow
            )
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected theme",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AccountDialog(
    displayName: String,
    email: String?,
    photoUrl: String?,
    onDismiss: () -> Unit,
    onSaveDisplayName: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var nameInput by remember(displayName) { mutableStateOf(displayName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (!photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Author profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null)
                }
            }
        },
        title = {
            Text(
                text = "Author Sanctuary Account",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!email.isNullOrBlank()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(60) },
                    label = { Text("Pen Name / Author Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Text("Sign Out")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveDisplayName(nameInput.ifBlank { "Literary Author" })
                    onDismiss()
                },
                modifier = Modifier.testTag("save_author_name_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
