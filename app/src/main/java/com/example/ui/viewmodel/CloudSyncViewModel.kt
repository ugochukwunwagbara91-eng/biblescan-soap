package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.FavoriteVerseEntity
import com.example.data.db.SoapEntryEntity
import com.example.data.firebase.CloudFavoriteVerse
import com.example.data.firebase.CloudSoapEntry
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.CloudUserStats
import com.example.data.prefs.StreakState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudSyncViewModel(
    private val repository: CloudSyncRepository,
    val currentUserId: String
) : ViewModel() {

    val cloudSoapEntries: StateFlow<CloudUiState<List<CloudSoapEntry>>> =
        repository.observeCloudSoapEntries(currentUserId)
            .map<List<CloudSoapEntry>, CloudUiState<List<CloudSoapEntry>>> { entries ->
                val sorted = entries.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                CloudUiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    CloudUiState.Error(
                        firestoreError?.localizedMessage
                            ?: error.localizedMessage
                            ?: "Unable to load cloud journal entries."
                    )
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val cloudFavorites: StateFlow<CloudUiState<List<CloudFavoriteVerse>>> =
        repository.observeCloudFavorites(currentUserId)
            .map<List<CloudFavoriteVerse>, CloudUiState<List<CloudFavoriteVerse>>> { favs ->
                CloudUiState.Success(favs)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    CloudUiState.Error(
                        firestoreError?.localizedMessage
                            ?: error.localizedMessage
                            ?: "Unable to load cloud favorites."
                    )
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val cloudStats: StateFlow<CloudUiState<CloudUserStats?>> =
        repository.observeCloudStats(currentUserId)
            .map<CloudUserStats?, CloudUiState<CloudUserStats?>> { stats ->
                CloudUiState.Success(stats)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    CloudUiState.Error(
                        firestoreError?.localizedMessage
                            ?: error.localizedMessage
                            ?: "Unable to load cloud reading stats."
                    )
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    private val _isBackingUp = MutableStateFlow(false)
    val isBackingUp: StateFlow<Boolean> = _isBackingUp.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun backupToCloud(
        localSoap: List<SoapEntryEntity>,
        localFavorites: List<FavoriteVerseEntity>,
        localStreak: StreakState
    ) {
        if (_isBackingUp.value) return
        viewModelScope.launch {
            _isBackingUp.value = true
            _errorMessage.value = null
            _statusMessage.value = null
            val result = repository.uploadLocalData(localSoap, localFavorites, localStreak)
            _isBackingUp.value = false
            result.fold(
                onSuccess = { count ->
                    _statusMessage.value = if (count == 0) {
                        "Reading streak backed up. No SOAP entries or favorites yet."
                    } else {
                        "Backed up $count item${if (count == 1) "" else "s"} and your reading streak to the cloud."
                    }
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage
                        ?: "Cloud backup failed. Please check your connection and try again."
                }
            )
        }
    }

    fun deleteCloudSoapEntry(entryId: String, reference: String) {
        viewModelScope.launch {
            _errorMessage.value = null
            val result = repository.deleteCloudSoapEntry(entryId)
            result.fold(
                onSuccess = {
                    _statusMessage.value = "Removed $reference from cloud backup."
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Failed to remove cloud entry."
                }
            )
        }
    }

    fun showStatus(message: String) {
        _errorMessage.value = null
        _statusMessage.value = message
    }

    fun clearBanner() {
        _statusMessage.value = null
        _errorMessage.value = null
    }
}
