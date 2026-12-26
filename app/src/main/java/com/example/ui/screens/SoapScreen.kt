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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.SoapBadge
import com.example.ui.theme.SoapApplicationColor
import com.example.ui.theme.SoapObservationColor
import com.example.ui.theme.SoapPrayerColor
import com.example.ui.theme.SoapScriptureColor
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SoapScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onSavedAndViewJournal: () -> Unit
) {
    BackHandler {
        viewModel.ttsManager.stop()
        onBack()
    }

    val context = LocalContext.current
    val s by viewModel.soapState.collectAsStateWithLifecycle()
    val streak by viewModel.streakState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.ttsManager.isSpeaking.collectAsStateWithLifecycle()
    val activeTag by viewModel.ttsManager.activeUtteranceTag.collectAsStateWithLifecycle()
    val speakingSoap = isSpeaking && activeTag == "soap_${s.reference}"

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
            // Top Bar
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
                    modifier = Modifier.testTag("soap_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SOAP Bible Study",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = {
                        viewModel.toggleTts(
                            viewModel.formatSoapShareText(s),
                            "soap_${s.reference}"
                        )
                    },
                    modifier = Modifier.testTag("soap_listen_button")
                ) {
                    Icon(
                        imageVector = if (speakingSoap) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (speakingSoap) "Stop reading" else "Listen to SOAP study",
                        tint = if (speakingSoap) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = {
                        viewModel.copyToClipboard(
                            context,
                            "${s.reference} SOAP Study",
                            viewModel.formatSoapShareText(s)
                        )
                    },
                    modifier = Modifier.testTag("soap_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy SOAP study")
                }
                IconButton(
                    onClick = {
                        viewModel.shareText(
                            context,
                            "${s.reference} — SOAP Study",
                            viewModel.formatSoapShareText(s)
                        )
                    },
                    modifier = Modifier.testTag("soap_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share SOAP study")
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header badge
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Scripture • Observation • Application • Prayer",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (s.isSaved) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // S — SCRIPTURE
                item {
                    SoapSectionCard(
                        letter = "S",
                        title = "Scripture",
                        subtitle = s.reference,
                        accentColor = SoapScriptureColor
                    ) {
                        Text(
                            text = "“${s.scriptureText}”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = streak.scriptureFontSizeSp.sp,
                                lineHeight = (streak.scriptureFontSizeSp * 1.55f).sp,
                                fontStyle = FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // O — OBSERVATION
                item {
                    SoapSectionCard(
                        letter = "O",
                        title = "Observation",
                        subtitle = "Meaning, context & what God reveals",
                        accentColor = SoapObservationColor
                    ) {
                        Text(
                            text = s.observationGuide,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(12.dp))
                        ObservationDetailRow(label = "CONTEXT & SPEAKER", value = s.contextSummary)
                        Spacer(Modifier.height(8.dp))
                        ObservationDetailRow(label = "KEY WORDS", value = s.keyWords)
                        Spacer(Modifier.height(8.dp))
                        ObservationDetailRow(label = "GOD'S CHARACTER", value = s.godCharacter)
                        Spacer(Modifier.height(8.dp))
                        ObservationDetailRow(label = "PROMISE OR COMMAND", value = s.promiseOrCommand)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = s.observationNote,
                            onValueChange = { viewModel.updateObservationNote(it) },
                            label = { Text("My Observation Notes (optional)") },
                            placeholder = { Text("What phrase stood out to you most?") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("soap_observation_input")
                        )
                    }
                }

                // A — APPLICATION
                item {
                    SoapSectionCard(
                        letter = "A",
                        title = "Application",
                        subtitle = "How to live this truth today",
                        accentColor = SoapApplicationColor
                    ) {
                        Text(
                            text = s.applicationGuide,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = s.applicationNote,
                            onValueChange = { viewModel.updateApplicationNote(it) },
                            label = { Text("My Personal Step Today") },
                            placeholder = { Text("Write one specific action you will take today…") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("soap_application_input")
                        )
                    }
                }

                // P — PRAYER
                item {
                    SoapSectionCard(
                        letter = "P",
                        title = "Prayer",
                        subtitle = "Respond to God from your heart",
                        accentColor = SoapPrayerColor
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoapPrayerColor.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = s.prayerGuide,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 26.sp,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = s.prayerNote,
                            onValueChange = { viewModel.updatePrayerNote(it) },
                            label = { Text("Add Your Own Prayer") },
                            placeholder = { Text("Lord, today I ask You to…") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("soap_prayer_input")
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            // Bottom Save Bar
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.saveCurrentSoap() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("soap_save_journal_button")
                    ) {
                        Icon(
                            imageVector = if (s.isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.CheckCircle,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (s.isSaved) "Update Journal" else "Save to Journal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    if (s.isSaved) {
                        Button(
                            onClick = onSavedAndViewJournal,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("soap_view_journal_button")
                        ) {
                            Text("Journal", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoapSectionCard(
    letter: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SoapBadge(letter = letter, accentColor = accentColor, sizeDp = 38)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ObservationDetailRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
