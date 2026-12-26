package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudSoapEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reference: String = "",
    val book: String = "",
    val chapter: Long = 1L,
    val verseStart: Long = 1L,
    val verseEnd: Long = 1L,
    val scriptureText: String = "",
    val observationGuide: String = "",
    val observationNote: String = "",
    val applicationGuide: String = "",
    val applicationNote: String = "",
    val prayerGuide: String = "",
    val prayerNote: String = "",
    val contextSummary: String = "",
    val keyWords: String = "",
    val godCharacter: String = "",
    val promiseOrCommand: String = "",
    val source: String = "Manual",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFavoriteVerse(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reference: String = "",
    val book: String = "",
    val chapter: Long = 1L,
    val verseStart: Long = 1L,
    val verseEnd: Long = 1L,
    val scriptureText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUserStats(
    @DocumentId val id: String = "",
    val userId: String = "",
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val totalStudies: Long = 0L,
    val lastStudyEpochDay: Long = -1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
