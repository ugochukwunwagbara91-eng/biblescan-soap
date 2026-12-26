package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bible_verses",
    indices = [
        Index(value = ["book", "chapter", "verse"], unique = true),
        Index(value = ["book", "chapter"])
    ]
)
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val book: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val testament: String
)

@Entity(
    tableName = "soap_entries",
    indices = [Index(value = ["reference"])]
)
data class SoapEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val scriptureText: String,
    val observationGuide: String,
    val observationNote: String = "",
    val applicationGuide: String,
    val applicationNote: String = "",
    val prayerGuide: String,
    val prayerNote: String = "",
    val contextSummary: String,
    val keyWords: String,
    val godCharacter: String,
    val promiseOrCommand: String,
    val source: String = "Manual", // Camera, Gallery, Manual, Daily
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val scriptureText: String,
    val source: String, // Camera, Gallery, Manual, Daily
    val isFromBundledBible: Boolean = true,
    val rawOcrSnippet: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorite_verses",
    indices = [Index(value = ["reference"], unique = true)]
)
data class FavoriteVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val scriptureText: String,
    val savedAt: Long = System.currentTimeMillis()
)
