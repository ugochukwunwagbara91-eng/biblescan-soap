package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.BibleVerseEntity
import com.example.data.db.FavoriteVerseEntity
import com.example.data.db.ScanHistoryEntity
import com.example.data.db.SoapEntryEntity
import com.example.data.firebase.CloudFavoriteVerse
import com.example.data.firebase.CloudSoapEntry
import com.example.data.firebase.CloudUserStats
import com.example.data.prefs.StreakState
import com.example.data.repository.BibleRepository
import com.example.data.repository.ResolvedVerse
import com.example.domain.BibleReference
import com.example.domain.BibleReferenceParser
import com.example.domain.PageScanAnalysis
import com.example.domain.SoapStudyDraft
import com.example.ui.components.TtsManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SoapEditorState(
    val existingId: Long = 0L,
    val reference: String = "",
    val book: String = "",
    val chapter: Int = 1,
    val verseStart: Int = 1,
    val verseEnd: Int = 1,
    val scriptureText: String = "",
    val source: String = "Manual",
    val contextSummary: String = "",
    val observationGuide: String = "",
    val observationNote: String = "",
    val keyWords: String = "",
    val godCharacter: String = "",
    val promiseOrCommand: String = "",
    val applicationGuide: String = "",
    val applicationNote: String = "",
    val prayerGuide: String = "",
    val prayerNote: String = "",
    val isSaved: Boolean = false
)

data class ChapterReaderState(
    val book: String = "Psalms",
    val chapter: Int = 23,
    val highlightVerseStart: Int = 1,
    val highlightVerseEnd: Int = 1,
    val verses: List<BibleVerseEntity> = emptyList(),
    val availableChapters: List<Int> = emptyList(),
    val isLoading: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BibleRepository(application.applicationContext)
    val ttsManager = TtsManager(application.applicationContext)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val streakState: StateFlow<StreakState> = repository.streakFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakState())

    val journalEntries: StateFlow<List<SoapEntryEntity>> = repository.allSoapEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestSoapEntry: StateFlow<SoapEntryEntity?> = repository.latestSoapEntry
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val scanHistory: StateFlow<List<ScanHistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestHistory: StateFlow<ScanHistoryEntity?> = repository.latestHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val favoriteVerses: StateFlow<List<FavoriteVerseEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableBooks: StateFlow<List<String>> = repository.availableBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _dailyVerse = MutableStateFlow<ResolvedVerse?>(null)
    val dailyVerse: StateFlow<ResolvedVerse?> = _dailyVerse.asStateFlow()

    private val _activeVerse = MutableStateFlow<ResolvedVerse?>(null)
    val activeVerse: StateFlow<ResolvedVerse?> = _activeVerse.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val isActiveVerseFavorite: StateFlow<Boolean> = _activeVerse
        .flatMapLatest { verse ->
            if (verse == null) flowOf(false) else repository.observeIsFavorite(verse.reference)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _soapState = MutableStateFlow(SoapEditorState())
    val soapState: StateFlow<SoapEditorState> = _soapState.asStateFlow()

    private val _chapterState = MutableStateFlow(ChapterReaderState())
    val chapterState: StateFlow<ChapterReaderState> = _chapterState.asStateFlow()

    private val _scanAnalysis = MutableStateFlow<PageScanAnalysis?>(null)
    val scanAnalysis: StateFlow<PageScanAnalysis?> = _scanAnalysis.asStateFlow()

    private val _scanSource = MutableStateFlow("Camera")
    val scanSource: StateFlow<String> = _scanSource.asStateFlow()

    private val _searchResults = MutableStateFlow<List<BibleVerseEntity>>(emptyList())
    val searchResults: StateFlow<List<BibleVerseEntity>> = _searchResults.asStateFlow()

    private val _isLoadingVerse = MutableStateFlow(false)
    val isLoadingVerse: StateFlow<Boolean> = _isLoadingVerse.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDatabase()
            val dailyRefStr = repository.getDailyReference()
            val parsed = BibleReferenceParser.parseSingleReference(dailyRefStr)
            if (parsed != null) {
                val resolved = repository.resolveReference(parsed, source = "Daily", recordHistory = false)
                _dailyVerse.value = resolved
                if (_activeVerse.value == null) {
                    _activeVerse.value = resolved
                }
            }
        }
    }

    fun openVerse(
        book: String,
        chapter: Int,
        verseStart: Int,
        verseEnd: Int = verseStart,
        source: String,
        fallbackOcrText: String = "",
        recordHistory: Boolean = true,
        onReady: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoadingVerse.value = true
            ttsManager.stop()
            val resolved = repository.resolveVerse(
                book = book,
                chapter = chapter,
                verseStart = verseStart,
                verseEnd = verseEnd,
                source = source,
                fallbackOcrText = fallbackOcrText,
                recordHistory = recordHistory
            )
            _activeVerse.value = resolved
            _isLoadingVerse.value = false
            onReady()
        }
    }

    fun openReferenceString(refText: String, source: String, onReady: () -> Unit = {}): Boolean {
        val parsed = BibleReferenceParser.parseSingleReference(refText) ?: return false
        openVerse(
            book = parsed.book,
            chapter = parsed.chapter,
            verseStart = parsed.verseStart,
            verseEnd = parsed.verseEnd,
            source = source,
            fallbackOcrText = "",
            recordHistory = true,
            onReady = onReady
        )
        return true
    }

    fun openDailyVerse(onReady: () -> Unit) {
        val daily = _dailyVerse.value ?: return
        openVerse(
            book = daily.book,
            chapter = daily.chapter,
            verseStart = daily.verseStart,
            verseEnd = daily.verseEnd,
            source = "Daily",
            recordHistory = true,
            onReady = onReady
        )
    }

    fun openReferenceFromScan(ref: BibleReference, onReady: () -> Unit) {
        openVerse(
            book = ref.book,
            chapter = ref.chapter,
            verseStart = ref.verseStart,
            verseEnd = ref.verseEnd,
            source = _scanSource.value,
            fallbackOcrText = ref.extractedSnippet,
            recordHistory = true,
            onReady = onReady
        )
    }

    fun openHistoryItem(item: ScanHistoryEntity, onReady: () -> Unit) {
        openVerse(
            book = item.book,
            chapter = item.chapter,
            verseStart = item.verseStart,
            verseEnd = item.verseEnd,
            source = item.source,
            fallbackOcrText = if (item.isFromBundledBible) "" else item.scriptureText,
            recordHistory = false,
            onReady = onReady
        )
    }

    fun openFavoriteItem(item: FavoriteVerseEntity, onReady: () -> Unit) {
        openVerse(
            book = item.book,
            chapter = item.chapter,
            verseStart = item.verseStart,
            verseEnd = item.verseEnd,
            source = "Manual",
            fallbackOcrText = item.scriptureText,
            recordHistory = false,
            onReady = onReady
        )
    }

    fun onOcrCompleted(rawText: String, source: String) {
        _scanSource.value = source
        _scanAnalysis.value = BibleReferenceParser.analyzeOcrText(rawText)
    }

    fun clearScanAnalysis() {
        _scanAnalysis.value = null
    }

    fun searchScripture(query: String) {
        viewModelScope.launch {
            _searchResults.value = repository.searchBundledVerses(query)
        }
    }

    fun toggleFavoriteActive() {
        val verse = _activeVerse.value ?: return
        viewModelScope.launch {
            val saved = repository.toggleFavorite(verse)
            _snackbarEvents.emit(if (saved) "Saved ${verse.reference} to Favorites" else "Removed from Favorites")
        }
    }

    fun removeFavorite(reference: String) {
        viewModelScope.launch {
            repository.removeFavorite(reference)
            _snackbarEvents.emit("Removed from Favorites")
        }
    }

    fun prepareSoapForActiveVerse(onReady: () -> Unit = {}) {
        val verse = _activeVerse.value ?: _dailyVerse.value ?: return
        viewModelScope.launch {
            ttsManager.stop()
            val existing = repository.getExistingSoapForReference(verse.reference)
            if (existing != null) {
                _soapState.value = SoapEditorState(
                    existingId = existing.id,
                    reference = existing.reference,
                    book = existing.book,
                    chapter = existing.chapter,
                    verseStart = existing.verseStart,
                    verseEnd = existing.verseEnd,
                    scriptureText = existing.scriptureText,
                    source = existing.source,
                    contextSummary = existing.contextSummary,
                    observationGuide = existing.observationGuide,
                    observationNote = existing.observationNote,
                    keyWords = existing.keyWords,
                    godCharacter = existing.godCharacter,
                    promiseOrCommand = existing.promiseOrCommand,
                    applicationGuide = existing.applicationGuide,
                    applicationNote = existing.applicationNote,
                    prayerGuide = existing.prayerGuide,
                    prayerNote = existing.prayerNote,
                    isSaved = true
                )
            } else {
                val draft: SoapStudyDraft = repository.generateSoapDraft(verse)
                _soapState.value = SoapEditorState(
                    existingId = 0L,
                    reference = draft.reference,
                    book = verse.book,
                    chapter = verse.chapter,
                    verseStart = verse.verseStart,
                    verseEnd = verse.verseEnd,
                    scriptureText = draft.scriptureText,
                    source = verse.source,
                    contextSummary = draft.contextSummary,
                    observationGuide = draft.observationGuide,
                    observationNote = "",
                    keyWords = draft.keyWords,
                    godCharacter = draft.godCharacter,
                    promiseOrCommand = draft.promiseOrCommand,
                    applicationGuide = draft.applicationGuide,
                    applicationNote = "",
                    prayerGuide = draft.prayerGuide,
                    prayerNote = "",
                    isSaved = false
                )
            }
            onReady()
        }
    }

    fun openSoapEntry(entry: SoapEntryEntity, onReady: () -> Unit) {
        ttsManager.stop()
        _soapState.value = SoapEditorState(
            existingId = entry.id,
            reference = entry.reference,
            book = entry.book,
            chapter = entry.chapter,
            verseStart = entry.verseStart,
            verseEnd = entry.verseEnd,
            scriptureText = entry.scriptureText,
            source = entry.source,
            contextSummary = entry.contextSummary,
            observationGuide = entry.observationGuide,
            observationNote = entry.observationNote,
            keyWords = entry.keyWords,
            godCharacter = entry.godCharacter,
            promiseOrCommand = entry.promiseOrCommand,
            applicationGuide = entry.applicationGuide,
            applicationNote = entry.applicationNote,
            prayerGuide = entry.prayerGuide,
            prayerNote = entry.prayerNote,
            isSaved = true
        )
        onReady()
    }

    fun updateObservationNote(text: String) {
        _soapState.value = _soapState.value.copy(observationNote = text, isSaved = false)
    }

    fun updateApplicationNote(text: String) {
        _soapState.value = _soapState.value.copy(applicationNote = text, isSaved = false)
    }

    fun updatePrayerNote(text: String) {
        _soapState.value = _soapState.value.copy(prayerNote = text, isSaved = false)
    }

    fun saveCurrentSoap() {
        val s = _soapState.value
        if (s.reference.isBlank()) return
        viewModelScope.launch {
            val entity = SoapEntryEntity(
                id = s.existingId,
                reference = s.reference,
                book = s.book,
                chapter = s.chapter,
                verseStart = s.verseStart,
                verseEnd = s.verseEnd,
                scriptureText = s.scriptureText,
                observationGuide = s.observationGuide,
                observationNote = s.observationNote.trim(),
                applicationGuide = s.applicationGuide,
                applicationNote = s.applicationNote.trim(),
                prayerGuide = s.prayerGuide,
                prayerNote = s.prayerNote.trim(),
                contextSummary = s.contextSummary,
                keyWords = s.keyWords,
                godCharacter = s.godCharacter,
                promiseOrCommand = s.promiseOrCommand,
                source = s.source
            )
            val savedId = repository.saveSoapEntry(entity)
            _soapState.value = s.copy(existingId = savedId, isSaved = true)
            _snackbarEvents.emit("Saved SOAP study for ${s.reference}")
        }
    }

    fun deleteSoapEntry(entry: SoapEntryEntity) {
        viewModelScope.launch {
            repository.deleteSoapEntry(entry)
            _snackbarEvents.emit("Deleted journal entry")
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarEvents.emit("History cleared")
        }
    }

    fun openChapterReader(book: String, chapter: Int, highlightStart: Int = 1, highlightEnd: Int = highlightStart, onReady: () -> Unit = {}) {
        viewModelScope.launch {
            _chapterState.value = _chapterState.value.copy(isLoading = true)
            val verses = repository.getChapterVerses(book, chapter)
            val chapters = repository.getChaptersForBook(book)
            _chapterState.value = ChapterReaderState(
                book = book,
                chapter = chapter,
                highlightVerseStart = highlightStart,
                highlightVerseEnd = highlightEnd,
                verses = verses,
                availableChapters = chapters,
                isLoading = false
            )
            onReady()
        }
    }

    fun updateScriptureFontSize(sizeSp: Int) {
        viewModelScope.launch {
            repository.updateScriptureFontSize(sizeSp)
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        _snackbarEvents.tryEmit("Copied to clipboard")
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun toggleTts(text: String, tag: String) {
        val started = ttsManager.toggleSpeak(text, tag)
        if (!started && !ttsManager.isSpeaking.value) {
            _snackbarEvents.tryEmit("Reading voice is preparing — tap Listen again in a moment")
        }
    }

    fun formatSoapShareText(s: SoapEditorState): String = buildString {
        append("${s.reference} (KJV) — SOAP Study\n")
        append("────────────────────────\n\n")
        append("S — SCRIPTURE\n\"${s.scriptureText}\"\n\n")
        append("O — OBSERVATION\n${s.observationGuide}\n")
        append("Context: ${s.contextSummary}\n")
        append("Key Words: ${s.keyWords}\n")
        append("God's Character: ${s.godCharacter}\n")
        append("${s.promiseOrCommand}\n")
        if (s.observationNote.isNotBlank()) {
            append("My Notes: ${s.observationNote}\n")
        }
        append("\nA — APPLICATION\n${s.applicationGuide}\n")
        if (s.applicationNote.isNotBlank()) {
            append("My Commitment: ${s.applicationNote}\n")
        }
        append("\nP — PRAYER\n${s.prayerGuide}\n")
        if (s.prayerNote.isNotBlank()) {
            append("My Prayer: ${s.prayerNote}\n")
        }
        append("\n— Studied offline with BibleScan SOAP")
    }

    fun restoreFromCloud(
        cloudSoap: List<CloudSoapEntry>,
        cloudFavorites: List<CloudFavoriteVerse>,
        cloudStats: CloudUserStats?,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            var restoredSoap = 0
            var restoredFavs = 0
            cloudSoap.forEach { entry ->
                if (repository.upsertSoapFromCloud(entry)) restoredSoap++
            }
            cloudFavorites.forEach { fav ->
                if (repository.upsertFavoriteFromCloud(fav)) restoredFavs++
            }
            if (cloudStats != null) {
                repository.mergeStreakFromCloud(cloudStats)
            }
            val message = if (restoredSoap == 0 && restoredFavs == 0) {
                "Your device is already up to date with the cloud."
            } else {
                "Restored $restoredSoap SOAP ${if (restoredSoap == 1) "entry" else "entries"} and $restoredFavs favorite${if (restoredFavs == 1) "" else "s"}."
            }
            _snackbarEvents.emit(message)
            onComplete(message)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
