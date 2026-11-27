package com.cockroach.tailoringmeasurements

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cockroach.tailoringmeasurements.data.EntriesRepository
import com.cockroach.tailoringmeasurements.data.Entry
import com.cockroach.tailoringmeasurements.data.ShopProfile
import com.cockroach.tailoringmeasurements.data.ShopProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EntriesViewModel(uid: String) : ViewModel() {

    private val repo = EntriesRepository(uid)
    private val profileRepo = ShopProfileRepository(uid)

    val entries: StateFlow<List<Entry>> = repo.entries
    val profile: StateFlow<ShopProfile> = profileRepo.profile

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _uploading = MutableStateFlow(false)
    val uploading: StateFlow<Boolean> = _uploading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        repo.startListening()
        profileRepo.startListening()
    }

    override fun onCleared() {
        repo.stopListening()
        profileRepo.stopListening()
        super.onCleared()
    }

    /** Next free serial number in the book: highest existing number + 1. */
    fun nextNumber(): Long =
        (repo.entries.value.maxOfOrNull { it.numberShumar } ?: 0L) + 1L

    fun saveEntry(entry: Entry, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            _saving.value = true
            val result = repo.saveEntry(entry)
            _saving.value = false
            result.onSuccess { onDone(it) }.onFailure { _error.value = it.message }
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            repo.deleteEntry(entryId).onFailure { _error.value = it.message }
        }
    }

    /**
     * Saves the shop name, converting a newly picked photo to base64 first.
     * Calls onDone only after everything is saved.
     */
    fun saveShopProfile(
        shopName: String,
        tailorName: String = "",
        shopPhone: String = "",
        photoUri: Uri?,
        context: Context,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _uploading.value = true
            var imageBase64: String? = null
            if (photoUri != null) {
                val converted = profileRepo.photoUriToBase64(context, photoUri)
                converted.onSuccess { imageBase64 = it }
                    .onFailure { _error.value = it.message }
                if (converted.isFailure) {
                    _uploading.value = false
                    return@launch
                }
            }
            val result = profileRepo.saveProfile(shopName, tailorName, shopPhone, imageBase64)
            _uploading.value = false
            result.onSuccess { onDone() }.onFailure { _error.value = it.message }
        }
    }

    fun clearError() {
        _error.value = null
    }
}

class EntriesViewModelFactory(private val uid: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EntriesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EntriesViewModel(uid) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
