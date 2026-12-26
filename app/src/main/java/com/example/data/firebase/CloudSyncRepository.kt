package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.db.FavoriteVerseEntity
import com.example.data.db.SoapEntryEntity
import com.example.data.prefs.StreakState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val VALID_SOURCES = setOf("Camera", "Gallery", "Manual", "Daily")

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before syncing.")
        }
        return uid
    }

    private fun sanitizeDocId(reference: String): String {
        val sanitized = reference
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(120)
        return sanitized.ifBlank { "entry" }
    }

    fun observeCloudSoapEntries(userId: String): Flow<List<CloudSoapEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid/soap_entries"
        emitAll(
            db.collection("users").document(uid).collection("soap_entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudSoapEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudFavorites(userId: String): Flow<List<CloudFavoriteVerse>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudFavoriteVerse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudStats(userId: String): Flow<CloudUserStats?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed." }
        val path = "users/$uid/profile/stats"
        emitAll(
            db.collection("users").document(uid).collection("profile").document("stats")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(CloudUserStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun uploadLocalData(
        soapEntries: List<SoapEntryEntity>,
        favorites: List<FavoriteVerseEntity>,
        streak: StreakState
    ): Result<Int> {
        var currentPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            var count = 0

            soapEntries.forEach { entry ->
                val docId = sanitizeDocId(entry.reference)
                val docRef = db.collection("users").document(uid).collection("soap_entries").document(docId)
                currentPath = docRef.path
                val safeSource = if (entry.source in VALID_SOURCES) entry.source else "Manual"
                val exists = docRef.get().await().exists()
                val updateFields = mapOf(
                    "reference" to entry.reference.take(80),
                    "book" to entry.book.take(40),
                    "chapter" to entry.chapter.coerceIn(1, 150).toLong(),
                    "verseStart" to entry.verseStart.coerceIn(1, 176).toLong(),
                    "verseEnd" to entry.verseEnd.coerceIn(entry.verseStart.coerceIn(1, 176), 176).toLong(),
                    "scriptureText" to entry.scriptureText.take(8000).ifBlank { "Scripture" },
                    "observationGuide" to entry.observationGuide.take(4000),
                    "observationNote" to entry.observationNote.take(4000),
                    "applicationGuide" to entry.applicationGuide.take(4000),
                    "applicationNote" to entry.applicationNote.take(4000),
                    "prayerGuide" to entry.prayerGuide.take(4000),
                    "prayerNote" to entry.prayerNote.take(4000),
                    "contextSummary" to entry.contextSummary.take(2000),
                    "keyWords" to entry.keyWords.take(2000),
                    "godCharacter" to entry.godCharacter.take(1000),
                    "promiseOrCommand" to entry.promiseOrCommand.take(1000),
                    "source" to safeSource,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (exists) {
                    docRef.update(updateFields).await()
                } else {
                    val createPayload = updateFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(createPayload).await()
                }
                count++
            }

            favorites.forEach { fav ->
                val docId = sanitizeDocId(fav.reference)
                val docRef = db.collection("users").document(uid).collection("favorites").document(docId)
                currentPath = docRef.path
                val exists = docRef.get().await().exists()
                val updateFields = mapOf(
                    "reference" to fav.reference.take(80),
                    "book" to fav.book.take(40),
                    "chapter" to fav.chapter.coerceIn(1, 150).toLong(),
                    "verseStart" to fav.verseStart.coerceIn(1, 176).toLong(),
                    "verseEnd" to fav.verseEnd.coerceIn(fav.verseStart.coerceIn(1, 176), 176).toLong(),
                    "scriptureText" to fav.scriptureText.take(8000).ifBlank { "Scripture" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (exists) {
                    docRef.update(updateFields).await()
                } else {
                    docRef.set(
                        updateFields + mapOf(
                            "userId" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                count++
            }

            val statsRef = db.collection("users").document(uid).collection("profile").document("stats")
            currentPath = statsRef.path
            val statsExists = statsRef.get().await().exists()
            val statsUpdate = mapOf(
                "currentStreak" to streak.currentStreak.coerceIn(0, 100000).toLong(),
                "bestStreak" to streak.bestStreak.coerceIn(0, 100000).toLong(),
                "totalStudies" to streak.totalStudies.coerceIn(0, 1000000).toLong(),
                "lastStudyEpochDay" to streak.lastStudyEpochDay.coerceIn(-1L, 1000000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (statsExists) {
                statsRef.update(statsUpdate).await()
            } else {
                statsRef.set(
                    statsUpdate + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudSoapEntry(entryId: String): Result<Unit> {
        var currentPath = "users/unauthenticated/soap_entries/$entryId"
        return try {
            val uid = requireUserId()
            require(entryId.isNotBlank()) { "Entry ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("soap_entries").document(entryId)
            currentPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }
}
