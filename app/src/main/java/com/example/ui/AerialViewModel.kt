package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AerialAsset
import com.example.data.model.AerialCatalogState
import com.example.data.model.AerialCategory
import com.example.data.model.AerialSettings
import com.example.data.model.VideoQuality
import com.example.data.preferences.AerialPreferencesRepository
import com.example.data.remote.AppleAerialFeedClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScreensaverSession(
    val playlist: List<AerialAsset>,
    val startIndex: Int
)

class AerialViewModel(application: Application) : AndroidViewModel(application) {

    private val feedClient = AppleAerialFeedClient()
    private val preferences = AerialPreferencesRepository(application.applicationContext)

    private val _catalogState = MutableStateFlow<AerialCatalogState>(AerialCatalogState.Loading)
    val catalogState: StateFlow<AerialCatalogState> = _catalogState.asStateFlow()

    private val _selectedCategory = MutableStateFlow(AerialCategory.ALL)
    val selectedCategory: StateFlow<AerialCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeSession = MutableStateFlow<ScreensaverSession?>(null)
    val activeSession: StateFlow<ScreensaverSession?> = _activeSession.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = preferences.favoriteIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    val settings: StateFlow<AerialSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AerialSettings()
    )

    val filteredAssets: StateFlow<List<AerialAsset>> = combine(
        _catalogState,
        _selectedCategory,
        _searchQuery
    ) { state, category, query ->
        if (state !is AerialCatalogState.Success) {
            emptyList()
        } else {
            val q = query.trim().lowercase()
            state.assets.filter { asset ->
                val matchesCategory = category == AerialCategory.ALL || asset.category == category
                val matchesQuery = q.isEmpty() ||
                    asset.title.lowercase().contains(q) ||
                    asset.category.displayName.lowercase().contains(q) ||
                    asset.pointsOfInterest.values.any { it.lowercase().contains(q) }
                matchesCategory && matchesQuery
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val favoriteAssets: StateFlow<List<AerialAsset>> = combine(
        _catalogState,
        favoriteIds
    ) { state, ids ->
        if (state !is AerialCatalogState.Success) emptyList()
        else state.assets.filter { it.id in ids }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        refreshCatalog()
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _catalogState.value = AerialCatalogState.Loading
            feedClient.fetchCatalog()
                .onSuccess { assets ->
                    _catalogState.value = AerialCatalogState.Success(
                        assets = assets,
                        lastUpdatedEpochMs = System.currentTimeMillis()
                    )
                }
                .onFailure { error ->
                    _catalogState.value = AerialCatalogState.Error(
                        message = error.localizedMessage ?: "Failed to load Apple Aerial catalog"
                    )
                }
        }
    }

    fun selectCategory(category: AerialCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(assetId: String) {
        viewModelScope.launch {
            preferences.toggleFavorite(assetId)
        }
    }

    fun startScreensaverFromAsset(asset: AerialAsset, sourceList: List<AerialAsset>) {
        if (sourceList.isEmpty()) return
        val index = sourceList.indexOfFirst { it.id == asset.id }.coerceAtLeast(0)
        _activeSession.value = ScreensaverSession(playlist = sourceList, startIndex = index)
    }

    fun startScreensaver(sourceList: List<AerialAsset>, shuffle: Boolean) {
        if (sourceList.isEmpty()) return
        val playlist = if (shuffle) sourceList.shuffled() else sourceList
        _activeSession.value = ScreensaverSession(playlist = playlist, startIndex = 0)
    }

    fun exitScreensaver() {
        _activeSession.value = null
    }

    fun setQuality(quality: VideoQuality) {
        viewModelScope.launch { preferences.setQuality(quality) }
    }

    fun setAutoShuffle(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoShuffle(enabled) }
    }

    fun setLoopCurrent(enabled: Boolean) {
        viewModelScope.launch { preferences.setLoopCurrent(enabled) }
    }

    fun setShowClock(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowClock(enabled) }
    }

    fun setShowDate(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowDate(enabled) }
    }

    fun setShowLocationCaptions(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowLocationCaptions(enabled) }
    }

    fun setOledDrift(enabled: Boolean) {
        viewModelScope.launch { preferences.setOledDrift(enabled) }
    }
}
