package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BibleCatalog
import com.example.ui.components.OfflineKjvPill
import com.example.ui.components.SacredDivider
import com.example.ui.components.SourcePill
import com.example.ui.viewmodel.MainViewModel

@Composable
fun VerseDisplayScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onReadFullChapter: () -> Unit,
    onStartSoap: () -> Unit
) {
    BackHandler {
        viewModel.ttsManager.stop()
        onBack()
    }

    val context = LocalContext.current
    val verse by viewModel.activeVerse.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isActiveVerseFavorite.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingVerse.collectAsStateWithLifecycle()
    val streak by viewModel.streakState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.ttsManager.isSpeaking.collectAsStateWithLifecycle()
    val activeTag by viewModel.ttsManager.activeUtteranceTag.collectAsStateWithLifecycle()

    val isSpeakingThis = isSpeaking && activeTag == "verse_${verse?.reference}"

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
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        viewModel.ttsManager.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("verse_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Scripture",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { viewModel.updateScriptureFontSize(streak.scriptureFontSizeSp - 2) },
                    modifier = Modifier.testTag("verse_font_smaller_button")
                ) {
                    Icon(Icons.Rounded.TextDecrease, contentDescription = "Decrease text size")
                }
                IconButton(
                    onClick = { viewModel.updateScriptureFontSize(streak.scriptureFontSizeSp + 2) },
                    modifier = Modifier.testTag("verse_font_larger_button")
                ) {
                    Icon(Icons.Rounded.TextIncrease, contentDescription = "Increase text size")
                }
            }

            if (isLoading || verse == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@Column
            }

            val current = verse!!
            val bookMeta = BibleCatalog.findByName(current.book)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Reference & Badges
                item {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OfflineKjvPill()
                            SourcePill(source = current.source)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = current.reference,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (bookMeta != null) {
                            Text(
                                text = "${bookMeta.category} • ${bookMeta.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Primary Scripture Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .background(
                                        MaterialTheme.colorScheme.secondary,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = current.text,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = streak.scriptureFontSizeSp.sp,
                                    lineHeight = (streak.scriptureFontSizeSp * 1.62f).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (current.isFromBundledBible) "King James Version (Public Domain)" else "Scanned / Manual Reference",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Action Row: Listen, Copy, Share, Favorite
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VerseActionButton(
                            icon = if (isSpeakingThis) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            label = if (isSpeakingThis) "Stop" else "Listen",
                            highlighted = isSpeakingThis,
                            onClick = {
                                viewModel.toggleTts(
                                    "${current.reference}. ${current.text}",
                                    "verse_${current.reference}"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("verse_listen_button")
                        )
                        VerseActionButton(
                            icon = Icons.Rounded.ContentCopy,
                            label = "Copy",
                            onClick = {
                                viewModel.copyToClipboard(
                                    context,
                                    current.reference,
                                    "${current.reference} (KJV)\n\"${current.text}\""
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("verse_copy_button")
                        )
                        VerseActionButton(
                            icon = Icons.Rounded.Share,
                            label = "Share",
                            onClick = {
                                viewModel.shareText(
                                    context,
                                    current.reference,
                                    "${current.reference} (KJV)\n\n\"${current.text}\"\n\n— Shared from BibleScan SOAP"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("verse_share_button")
                        )
                        VerseActionButton(
                            icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            label = if (isFavorite) "Saved" else "Save",
                            highlighted = isFavorite,
                            onClick = { viewModel.toggleFavoriteActive() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("verse_favorite_button")
                        )
                    }
                }

                // Surrounding Context Verses
                if (current.previousVerse != null || current.nextVerse != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SacredDivider()
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "SURROUNDING CONTEXT",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            current.previousVerse?.let { prev ->
                                ContextVerseRow(
                                    label = "Previous • v.${prev.verse}",
                                    text = prev.text,
                                    onClick = {
                                        viewModel.openVerse(
                                            book = prev.book,
                                            chapter = prev.chapter,
                                            verseStart = prev.verse,
                                            source = "Manual"
                                        )
                                    }
                                )
                            }

                            current.nextVerse?.let { next ->
                                ContextVerseRow(
                                    label = "Next • v.${next.verse}",
                                    text = next.text,
                                    onClick = {
                                        viewModel.openVerse(
                                            book = next.book,
                                            chapter = next.chapter,
                                            verseStart = next.verse,
                                            source = "Manual"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Read Full Chapter Button
                if (current.hasBundledChapter) {
                    item {
                        OutlinedButton(
                            onClick = {
                                viewModel.openChapterReader(
                                    book = current.book,
                                    chapter = current.chapter,
                                    highlightStart = current.verseStart,
                                    highlightEnd = current.verseEnd,
                                    onReady = onReadFullChapter
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verse_read_chapter_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Read Full Chapter (${current.book} ${current.chapter})")
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            // Bottom Docked Primary CTA: Start SOAP Study
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.prepareSoapForActiveVerse { onStartSoap() }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("verse_start_soap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondaryContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Start SOAP Study",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = modifier
            .height(62.dp)
            .border(
                1.dp,
                if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(14.dp)
            )
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ContextVerseRow(
    label: String,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
