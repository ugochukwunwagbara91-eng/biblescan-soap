package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BibleCatalog
import com.example.ui.components.OfflineKjvPill
import com.example.ui.viewmodel.MainViewModel

@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LookupScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onVerseOpened: () -> Unit
) {
    BackHandler { onBack() }

    val availableBooks by viewModel.availableBooks.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    var referenceQuery by remember { mutableStateOf("") }
    var parseError by remember { mutableStateOf<String?>(null) }
    var selectedTestament by remember { mutableStateOf("ALL") }

    var bookMenuExpanded by remember { mutableStateOf(false) }
    var selectedBook by remember { mutableStateOf("John") }
    var chapterText by remember { mutableStateOf("3") }
    var verseStartText by remember { mutableStateOf("16") }
    var verseEndText by remember { mutableStateOf("") }

    val filteredBooks = remember(selectedTestament, availableBooks) {
        BibleCatalog.allBooks.filter { book ->
            selectedTestament == "ALL" || book.testament == selectedTestament
        }
    }

    fun submitReference() {
        val ok = viewModel.openReferenceString(referenceQuery, source = "Manual") {
            onVerseOpened()
        }
        if (!ok) {
            parseError = "Try a format like John 3:16, Psalm 23:1, or 1 Corinthians 13:4-7"
        } else {
            parseError = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lookup_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Verse Reference",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                OfflineKjvPill(modifier = Modifier.padding(end = 12.dp))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Quick Reference Search Input
                item {
                    Column {
                        Text(
                            text = "Type a reference or keyword",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = referenceQuery,
                            onValueChange = {
                                referenceQuery = it
                                parseError = null
                                viewModel.searchScripture(it)
                            },
                            placeholder = { Text("e.g. Romans 8:28 or 'shepherd'") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (referenceQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        referenceQuery = ""
                                        viewModel.searchScripture("")
                                    }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            isError = parseError != null,
                            supportingText = parseError?.let { msg -> { Text(msg) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitReference() }),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lookup_reference_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { submitReference() },
                            enabled = referenceQuery.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("lookup_open_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Look Up Reference", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Live Keyword Matches from Bundled KJV
                if (searchResults.isNotEmpty() && referenceQuery.length >= 2) {
                    item {
                        Text(
                            text = "MATCHING KJV VERSES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(searchResults.take(6)) { verse ->
                        Surface(
                            onClick = {
                                viewModel.openVerse(
                                    book = verse.book,
                                    chapter = verse.chapter,
                                    verseStart = verse.verse,
                                    source = "Manual",
                                    onReady = onVerseOpened
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${verse.book} ${verse.chapter}:${verse.verse}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = verse.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Popular / Iconic Passages
                item {
                    Column {
                        Text(
                            text = "BELOVED PASSAGES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BibleCatalog.popularReferences.forEach { ref ->
                                AssistChip(
                                    onClick = {
                                        viewModel.openReferenceString(ref, source = "Manual") {
                                            onVerseOpened()
                                        }
                                    },
                                    label = { Text(ref, style = MaterialTheme.typography.labelLarge) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }

                // Structured Book / Chapter / Verse Picker
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Browse by Book",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ALL" to "All 66", "OT" to "Old Test.", "NT" to "New Test.").forEach { (key, label) ->
                                    FilterChip(
                                        selected = selectedTestament == key,
                                        onClick = {
                                            selectedTestament = key
                                            val first = BibleCatalog.allBooks.firstOrNull {
                                                key == "ALL" || it.testament == key
                                            }
                                            if (first != null && !filteredBooks.any { it.name == selectedBook }) {
                                                selectedBook = first.name
                                            }
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            ExposedDropdownMenuBox(
                                expanded = bookMenuExpanded,
                                onExpandedChange = { bookMenuExpanded = !bookMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedBook,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Book") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookMenuExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = bookMenuExpanded,
                                    onDismissRequest = { bookMenuExpanded = false }
                                ) {
                                    filteredBooks.forEach { info ->
                                        val isBundled = availableBooks.contains(info.name)
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(info.name)
                                                    if (isBundled) {
                                                        Text(
                                                            "KJV",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                    }
                                                }
                                            },
                                            onClick = {
                                                selectedBook = info.name
                                                bookMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = chapterText,
                                    onValueChange = { chapterText = it.filter(Char::isDigit).take(3) },
                                    label = { Text("Chapter") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = verseStartText,
                                    onValueChange = { verseStartText = it.filter(Char::isDigit).take(3) },
                                    label = { Text("Verse") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = verseEndText,
                                    onValueChange = { verseEndText = it.filter(Char::isDigit).take(3) },
                                    label = { Text("To (opt)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val c = chapterText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    val vs = verseStartText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    val ve = verseEndText.toIntOrNull()?.coerceAtLeast(vs) ?: vs
                                    viewModel.openVerse(
                                        book = selectedBook,
                                        chapter = c,
                                        verseStart = vs,
                                        verseEnd = ve,
                                        source = "Manual",
                                        onReady = onVerseOpened
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("browse_open_verse_button")
                            ) {
                                Text("Open Scripture", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}
