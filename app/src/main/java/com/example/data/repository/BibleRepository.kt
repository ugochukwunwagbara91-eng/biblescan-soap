package com.example.data.repository

import android.content.Context
import com.example.data.db.BibleAssetSeeder
import com.example.data.db.BibleDatabase
import com.example.data.db.BibleVerseEntity
import com.example.data.db.FavoriteVerseEntity
import com.example.data.db.ScanHistoryEntity
import com.example.data.db.SoapEntryEntity
import com.example.data.firebase.CloudFavoriteVerse
import com.example.data.firebase.CloudSoapEntry
import com.example.data.firebase.CloudUserStats
import com.example.data.model.BibleCatalog
import com.example.data.prefs.StreakPreferences
import com.example.data.prefs.StreakState
import com.example.domain.BibleReference
import com.example.domain.SoapStudyDraft
import com.example.domain.SoapStudyEngine
import kotlinx.coroutines.flow.Flow

data class ResolvedVerse(
    val reference: String,
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val text: String,
    val previousVerse: BibleVerseEntity?,
    val nextVerse: BibleVerseEntity?,
    val isFromBundledBible: Boolean,
    val hasBundledChapter: Boolean,
    val source: String
)

class BibleRepository(private val context: Context) {
    private val db = BibleDatabase.getInstance(context)
    private val verseDao = db.bibleVerseDao()
    private val soapDao = db.soapEntryDao()
    private val historyDao = db.scanHistoryDao()
    private val favoriteDao = db.favoriteVerseDao()
    private val streakPrefs = StreakPreferences(context)

    val streakFlow: Flow<StreakState> = streakPrefs.streakFlow
    val allSoapEntries: Flow<List<SoapEntryEntity>> = soapDao.observeAll()
    val latestSoapEntry: Flow<SoapEntryEntity?> = soapDao.observeLatest()
    val allHistory: Flow<List<ScanHistoryEntity>> = historyDao.observeAll()
    val latestHistory: Flow<ScanHistoryEntity?> = historyDao.observeLatest()
    val allFavorites: Flow<List<FavoriteVerseEntity>> = favoriteDao.observeAll()
    val availableBooks: Flow<List<String>> = verseDao.observeAvailableBooks()

    private val dailyReferences = listOf(
        "John 3:16",
        "Psalms 23:1",
        "Lamentations 3:22-23",
        "Proverbs 3:5-6",
        "Isaiah 41:10",
        "Romans 8:28",
        "Philippians 4:6-7",
        "Joshua 1:9",
        "Psalms 46:10",
        "Matthew 11:28",
        "Psalms 119:105",
        "Isaiah 40:31",
        "1 Peter 5:7",
        "2 Timothy 1:7",
        "John 14:27",
        "Ephesians 2:8-9",
        "1 John 4:8",
        "Matthew 6:33",
        "Psalms 121:1-2",
        "Jeremiah 29:11",
        "Galatians 5:22-23",
        "1 Corinthians 13:4-7",
        "Genesis 1:1",
        "Micah 6:8"
    )

    suspend fun initializeDatabase() {
        BibleAssetSeeder.ensureSeeded(context, verseDao)
    }

    fun getDailyReference(): String {
        val index = (StreakPreferences.todayEpochDay().toInt().let { if (it < 0) -it else it }) % dailyReferences.size
        return dailyReferences[index]
    }

    suspend fun resolveVerse(
        book: String,
        chapter: Int,
        verseStart: Int,
        verseEnd: Int = verseStart,
        source: String = "Manual",
        fallbackOcrText: String = "",
        recordHistory: Boolean = true
    ): ResolvedVerse {
        initializeDatabase()
        val canonicalBook = BibleCatalog.findBook(book)?.name ?: book
        val safeEnd = verseEnd.coerceAtLeast(verseStart)
        val verses = verseDao.getVerseRange(canonicalBook, chapter, verseStart, safeEnd)
        val chapterVerses = verseDao.getChapterVerses(canonicalBook, chapter)

        val formattedRef = if (safeEnd > verseStart) {
            "$canonicalBook $chapter:$verseStart-$safeEnd"
        } else {
            "$canonicalBook $chapter:$verseStart"
        }

        val isBundled = verses.isNotEmpty()
        val verseText = when {
            verses.size == 1 -> verses.first().text
            verses.size > 1 -> verses.joinToString(" ") { "${it.verse} ${it.text}" }
            fallbackOcrText.isNotBlank() -> fallbackOcrText.trim()
            else -> "This verse is outside the compact offline KJV pack bundled in the app. You can still study, reflect, and save a SOAP journal entry for $formattedRef, or scan the printed page to capture its text directly."
        }

        val prev = verseDao.getPreviousVerse(canonicalBook, chapter, verseStart)
        val next = verseDao.getNextVerse(canonicalBook, chapter, safeEnd)

        if (recordHistory) {
            historyDao.insert(
                ScanHistoryEntity(
                    reference = formattedRef,
                    book = canonicalBook,
                    chapter = chapter,
                    verseStart = verseStart,
                    verseEnd = safeEnd,
                    scriptureText = verseText,
                    source = source,
                    isFromBundledBible = isBundled,
                    rawOcrSnippet = fallbackOcrText.take(280)
                )
            )
        }

        return ResolvedVerse(
            reference = formattedRef,
            book = canonicalBook,
            chapter = chapter,
            verseStart = verseStart,
            verseEnd = safeEnd,
            text = verseText,
            previousVerse = prev,
            nextVerse = next,
            isFromBundledBible = isBundled,
            hasBundledChapter = chapterVerses.isNotEmpty(),
            source = source
        )
    }

    suspend fun resolveReference(ref: BibleReference, source: String, recordHistory: Boolean = true): ResolvedVerse {
        return resolveVerse(
            book = ref.book,
            chapter = ref.chapter,
            verseStart = ref.verseStart,
            verseEnd = ref.verseEnd,
            source = source,
            fallbackOcrText = ref.extractedSnippet,
            recordHistory = recordHistory
        )
    }

    suspend fun getChaptersForBook(book: String): List<Int> {
        initializeDatabase()
        return verseDao.getChaptersForBook(book)
    }

    suspend fun getChapterVerses(book: String, chapter: Int): List<BibleVerseEntity> {
        initializeDatabase()
        return verseDao.getChapterVerses(book, chapter)
    }

    suspend fun searchBundledVerses(query: String): List<BibleVerseEntity> {
        if (query.trim().length < 2) return emptyList()
        initializeDatabase()
        return verseDao.searchVerses(query.trim())
    }

    fun observeIsFavorite(reference: String): Flow<Boolean> = favoriteDao.observeIsFavorite(reference)

    suspend fun toggleFavorite(verse: ResolvedVerse): Boolean {
        return if (favoriteDao.isFavorite(verse.reference)) {
            favoriteDao.deleteByReference(verse.reference)
            false
        } else {
            favoriteDao.insert(
                FavoriteVerseEntity(
                    reference = verse.reference,
                    book = verse.book,
                    chapter = verse.chapter,
                    verseStart = verse.verseStart,
                    verseEnd = verse.verseEnd,
                    scriptureText = verse.text
                )
            )
            true
        }
    }

    suspend fun removeFavorite(reference: String) {
        favoriteDao.deleteByReference(reference)
    }

    fun generateSoapDraft(verse: ResolvedVerse): SoapStudyDraft {
        return SoapStudyEngine.generate(
            reference = verse.reference,
            book = verse.book,
            chapter = verse.chapter,
            scriptureText = verse.text
        )
    }

    suspend fun getExistingSoapForReference(reference: String): SoapEntryEntity? =
        soapDao.getLatestByReference(reference)

    suspend fun getSoapById(id: Long): SoapEntryEntity? = soapDao.getById(id)

    suspend fun saveSoapEntry(entry: SoapEntryEntity): Long {
        val id = if (entry.id == 0L) {
            soapDao.insert(entry.copy(createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()))
        } else {
            soapDao.update(entry.copy(updatedAt = System.currentTimeMillis()))
            entry.id
        }
        streakPrefs.recordDailyStudy()
        return id
    }

    suspend fun deleteSoapEntry(entry: SoapEntryEntity) = soapDao.delete(entry)

    suspend fun deleteHistoryItem(id: Long) = historyDao.deleteById(id)

    suspend fun clearHistory() = historyDao.clearAll()

    suspend fun updateScriptureFontSize(sizeSp: Int) = streakPrefs.updateScriptureFontSize(sizeSp)

    suspend fun upsertSoapFromCloud(entry: CloudSoapEntry): Boolean {
        if (entry.reference.isBlank()) return false
        val cloudUpdatedAtMs = entry.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        val cloudCreatedAtMs = entry.createdAt?.toDate()?.time ?: cloudUpdatedAtMs
        val existing = soapDao.getLatestByReference(entry.reference)
        return if (existing == null) {
            soapDao.insert(
                SoapEntryEntity(
                    reference = entry.reference,
                    book = entry.book,
                    chapter = entry.chapter.toInt().coerceIn(1, 150),
                    verseStart = entry.verseStart.toInt().coerceIn(1, 176),
                    verseEnd = entry.verseEnd.toInt().coerceIn(entry.verseStart.toInt().coerceIn(1, 176), 176),
                    scriptureText = entry.scriptureText,
                    observationGuide = entry.observationGuide,
                    observationNote = entry.observationNote,
                    applicationGuide = entry.applicationGuide,
                    applicationNote = entry.applicationNote,
                    prayerGuide = entry.prayerGuide,
                    prayerNote = entry.prayerNote,
                    contextSummary = entry.contextSummary,
                    keyWords = entry.keyWords,
                    godCharacter = entry.godCharacter,
                    promiseOrCommand = entry.promiseOrCommand,
                    source = entry.source,
                    createdAt = cloudCreatedAtMs,
                    updatedAt = cloudUpdatedAtMs
                )
            )
            true
        } else if (cloudUpdatedAtMs > existing.updatedAt) {
            soapDao.update(
                existing.copy(
                    book = entry.book,
                    chapter = entry.chapter.toInt().coerceIn(1, 150),
                    verseStart = entry.verseStart.toInt().coerceIn(1, 176),
                    verseEnd = entry.verseEnd.toInt().coerceIn(entry.verseStart.toInt().coerceIn(1, 176), 176),
                    scriptureText = entry.scriptureText,
                    observationGuide = entry.observationGuide,
                    observationNote = entry.observationNote,
                    applicationGuide = entry.applicationGuide,
                    applicationNote = entry.applicationNote,
                    prayerGuide = entry.prayerGuide,
                    prayerNote = entry.prayerNote,
                    contextSummary = entry.contextSummary,
                    keyWords = entry.keyWords,
                    godCharacter = entry.godCharacter,
                    promiseOrCommand = entry.promiseOrCommand,
                    source = entry.source,
                    updatedAt = cloudUpdatedAtMs
                )
            )
            true
        } else {
            false
        }
    }

    suspend fun upsertFavoriteFromCloud(fav: CloudFavoriteVerse): Boolean {
        if (fav.reference.isBlank()) return false
        val alreadyExists = favoriteDao.isFavorite(fav.reference)
        if (alreadyExists) return false
        val savedAtMs = fav.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        favoriteDao.insert(
            FavoriteVerseEntity(
                reference = fav.reference,
                book = fav.book,
                chapter = fav.chapter.toInt().coerceIn(1, 150),
                verseStart = fav.verseStart.toInt().coerceIn(1, 176),
                verseEnd = fav.verseEnd.toInt().coerceIn(fav.verseStart.toInt().coerceIn(1, 176), 176),
                scriptureText = fav.scriptureText,
                savedAt = savedAtMs
            )
        )
        return true
    }

    suspend fun mergeStreakFromCloud(stats: CloudUserStats) {
        streakPrefs.mergeCloudStats(
            cloudCurrentStreak = stats.currentStreak.toInt(),
            cloudBestStreak = stats.bestStreak.toInt(),
            cloudTotalStudies = stats.totalStudies.toInt(),
            cloudLastStudyEpochDay = stats.lastStudyEpochDay
        )
    }
}
