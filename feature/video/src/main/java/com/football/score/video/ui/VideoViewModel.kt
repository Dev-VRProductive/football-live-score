package com.football.score.video.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.data.repository.video.VideoRepository
import com.football.model.YoutubeVideo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface VideoUiState {
    data object Loading : VideoUiState
    data class Success(val videos: List<YoutubeVideo>) : VideoUiState
    data class Error(val message: String) : VideoUiState
}

sealed interface HubUiState {
    data object Loading : HubUiState
    data class Success(val categories: Map<String, List<YoutubeVideo>>) : HubUiState
    data class Error(val message: String) : HubUiState
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var currentType: String? = null
    private var currentId: String? = null

    fun fetchVideos(type: String, id: String, query: String? = null) {
        // Prevent redundant fetching if we're already loading or have successfully loaded this same content
        if (currentType == type && currentId == id && (_uiState.value is VideoUiState.Success || _uiState.value is VideoUiState.Loading)) {
            return
        }
        
        currentType = type
        currentId = id

        viewModelScope.launch {
            _uiState.value = VideoUiState.Loading
            videoRepository.getVideos(type, id, query)
                .catch { e ->
                    // Reset on error so we can retry later
                    currentType = null
                    currentId = null
                    _uiState.value = VideoUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { videos ->
                    if (videos.isNotEmpty()) {
                        _uiState.value = VideoUiState.Success(videos)
                    } else {
                        // Reset on error so we can retry later
                        currentType = null
                        currentId = null
                        _uiState.value = VideoUiState.Error("No videos found")
                    }
                }
        }
    }

    private val _shortsUiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val shortsUiState = _shortsUiState.asStateFlow()

    private var currentShortsType: String? = null
    private var currentShortsId: String? = null

    fun fetchShorts(type: String, id: String, query: String? = null) {
        if (currentShortsType == type && currentShortsId == id && (_shortsUiState.value is VideoUiState.Success || _shortsUiState.value is VideoUiState.Loading)) {
            return
        }
        
        currentShortsType = type
        currentShortsId = id

        viewModelScope.launch {
            _shortsUiState.value = VideoUiState.Loading

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.SCREEN_TAB,
                    listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "shorts"))
                )
            )

            videoRepository.getVideos(type, id, query, isShorts = true)
                .catch { e ->
                    currentShortsType = null
                    currentShortsId = null
                    _shortsUiState.value = VideoUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { videos ->
                    if (videos.isNotEmpty()) {
                        _shortsUiState.value = VideoUiState.Success(videos)
                    } else {
                        currentShortsType = null
                        currentShortsId = null
                        _shortsUiState.value = VideoUiState.Error("No videos found")
                    }
                }
        }
    }

    private val _hubUiState = MutableStateFlow<HubUiState>(HubUiState.Loading)
    val hubUiState = _hubUiState.asStateFlow()

    fun fetchVideoHub() {
        if (_hubUiState.value is HubUiState.Success) return

        viewModelScope.launch {
            _hubUiState.value = HubUiState.Loading

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.SCREEN_TAB,
                    listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "video_hub"))
                )
            )

            videoRepository.getVideoHub()
                .catch { e ->
                    _hubUiState.value = HubUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { categories ->
                    if (categories.isNotEmpty()) {
                        _hubUiState.value = HubUiState.Success(categories)
                    } else {
                        _hubUiState.value = HubUiState.Error("No videos found")
                    }
                }
        }
    }
}
