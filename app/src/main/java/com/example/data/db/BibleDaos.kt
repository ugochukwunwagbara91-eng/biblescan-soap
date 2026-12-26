package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleVerseDao {
    @Query("SELECT COUNT(*) FROM bible_verses")
    suspend fun getVerseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(verses: List<BibleVerseEntity>)

    @Query("SELECT DISTINCT book FROM bible_verses ORDER BY id ASC")
    fun observeAvailableBooks(): Flow<List<String>>

    @Query("SELECT DISTINCT chapter FROM bible_verses WHERE book = :book ORDER BY chapter ASC")
    suspend fun getChaptersForBook(book: String): List<Int>

    @Query("SELECT * FROM bible_verses WHERE book = :book AND chapter = :chapter ORDER BY verse ASC")
    suspend fun getChapterVerses(book: String, chapter: Int): List<BibleVerseEntity>

    @Query("SELECT * FROM bible_verses WHERE book = :book AND chapter = :chapter ORDER BY verse ASC")
    fun observeChapterVerses(book: String, chapter: Int): Flow<List<BibleVerseEntity>>

    @Query(
        "SELECT * FROM bible_verses " +
            "WHERE book = :book AND chapter = :chapter AND verse BETWEEN :verseStart AND :verseEnd " +
            "ORDER BY verse ASC"
    )
    suspend fun getVerseRange(
        book: String,
        chapter: Int,
        verseStart: Int,
        verseEnd: Int
    ): List<BibleVerseEntity>

    @Query(
        "SELECT * FROM bible_verses " +
            "WHERE book = :book AND chapter = :chapter AND verse < :verseStart " +
            "ORDER BY verse DESC LIMIT 1"
    )
    suspend fun getPreviousVerse(book: String, chapter: Int, verseStart: Int): BibleVerseEntity?

    @Query(
        "SELECT * FROM bible_verses " +
            "WHERE book = :book AND chapter = :chapter AND verse > :verseEnd " +
            "ORDER BY verse ASC LIMIT 1"
    )
    suspend fun getNextVerse(book: String, chapter: Int, verseEnd: Int): BibleVerseEntity?

    @Query("SELECT * FROM bible_verses WHERE text LIKE '%' || :query || '%' OR book LIKE '%' || :query || '%' LIMIT 30")
    suspend fun searchVerses(query: String): List<BibleVerseEntity>
}

@Dao
interface SoapEntryDao {
    @Query("SELECT * FROM soap_entries ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SoapEntryEntity>>

    @Query("SELECT * FROM soap_entries ORDER BY updatedAt DESC LIMIT 1")
    fun observeLatest(): Flow<SoapEntryEntity?>

    @Query("SELECT * FROM soap_entries WHERE id = :id")
    suspend fun getById(id: Long): SoapEntryEntity?

    @Query("SELECT * FROM soap_entries WHERE reference = :reference ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestByReference(reference: String): SoapEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SoapEntryEntity): Long

    @Update
    suspend fun update(entry: SoapEntryEntity)

    @Delete
    suspend fun delete(entry: SoapEntryEntity)

    @Query("DELETE FROM soap_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<ScanHistoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ScanHistoryEntity): Long

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()
}

@Dao
interface FavoriteVerseDao {
    @Query("SELECT * FROM favorite_verses ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<FavoriteVerseEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_verses WHERE reference = :reference)")
    fun observeIsFavorite(reference: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_verses WHERE reference = :reference)")
    suspend fun isFavorite(reference: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteVerseEntity)

    @Query("DELETE FROM favorite_verses WHERE reference = :reference")
    suspend fun deleteByReference(reference: String)
}
