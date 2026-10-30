package com.football.score.video.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.analytics.AnalyticsEvent
import com.football.analytics.AnalyticsEvent.ParamKeys.Companion.SCREEN_NAME
import com.football.analytics.AnalyticsHelper
import com.football.domain.domain.VideoUseCase
import com.football.model.AdUnit
import com.football.model.YoutubeVideo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

sealed class ShortsItem {
    data class Video(val video: YoutubeVideo) : ShortsItem()
    data class Ad(val adUnit: AdUnit) : ShortsItem()
}

sealed interface VideoUiState {
    data object Loading : VideoUiState
    data class Success(val items: List<ShortsItem>) : VideoUiState
    data class Error(val message: String) : VideoUiState
}

sealed interface HubUiState {
    data object Loading : HubUiState
    data class Success(val categories: Map<String, List<ShortsItem>>) : HubUiState
    data class Error(val message: String) : HubUiState
}

sealed interface VideoUiIntent {
    data class FetchVideos(val type: String, val id: String, val query: String? = null) : VideoUiIntent
    data class FetchShorts(val type: String, val id: String, val query: String? = null) : VideoUiIntent
    data object FetchHub : VideoUiIntent
    data class VideoClicked(val video: YoutubeVideo) : VideoUiIntent
    data class VideoPlayback(val videoId: String, val title: String, val action: String) : VideoUiIntent
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val videoUseCase: VideoUseCase,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "VideoViewModel unhandled coroutine exception")
        _uiState.value = VideoUiState.Error(throwable.message ?: "An unexpected error occurred")
    }

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var currentType: String? = null
    private var currentId: String? = null

    private val _shortsUiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val shortsUiState = _shortsUiState.asStateFlow()

    private var currentShortsType: String? = null
    private var currentShortsId: String? = null
    private val _shortsAdUnit = MutableStateFlow<AdUnit?>(null)

    private val _hubUiState = MutableStateFlow<HubUiState>(HubUiState.Loading)
    val hubUiState = _hubUiState.asStateFlow()

    fun dispatch(intent: VideoUiIntent) {
        when (intent) {
            is VideoUiIntent.FetchVideos -> fetchVideos(intent.type, intent.id, intent.query)
            is VideoUiIntent.FetchShorts -> fetchShorts(intent.type, intent.id, intent.query)
            is VideoUiIntent.FetchHub -> fetchVideoHub()
            is VideoUiIntent.VideoClicked -> logVideoClicked(intent.video)
            is VideoUiIntent.VideoPlayback -> logVideoPlayback(intent.videoId, intent.title, intent.action)
        }
    }

    fun fetchVideos(type: String, id: String, query: String? = null) {
        if (currentType == type && currentId == id && (_uiState.value is VideoUiState.Success || _uiState.value is VideoUiState.Loading)) {
            return
        }

        currentType = type
        currentId = id

        viewModelScope.launch(exceptionHandler) {
            _uiState.value = VideoUiState.Loading
            videoUseCase.getVideos(type, id, query)
                .catch { e ->
                    currentType = null
                    currentId = null
                    _uiState.value = VideoUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { videos ->
                    if (videos.isNotEmpty()) {
                        _uiState.value = VideoUiState.Success(videos.map { ShortsItem.Video(it) })
                    } else {
                        currentType = null
                        currentId = null
                        _uiState.value = VideoUiState.Error("No videos found")
                    }
                }
        }
    }

    fun fetchShorts(type: String, id: String, query: String? = null) {
        if (currentShortsType == type && currentShortsId == id && (_shortsUiState.value is VideoUiState.Success || _shortsUiState.value is VideoUiState.Loading)) {
            return
        }

        currentShortsType = type
        currentShortsId = id

        viewModelScope.launch(exceptionHandler) {
            _shortsUiState.value = VideoUiState.Loading

            launch {
                videoUseCase.getShortsAdUnit().collect {
                    _shortsAdUnit.value = it
                }
            }

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.SCREEN_TAB,
                    listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "shorts"))
                )
            )

            videoUseCase.getVideos(type, id, query, isShorts = true)
                .catch { e ->
                    currentShortsType = null
                    currentShortsId = null
                    _shortsUiState.value = VideoUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { videos ->
                    if (videos.isNotEmpty()) {
                        val items = withContext(Dispatchers.Default) {
                            insertAds(videos)
                        }
                        _shortsUiState.value = VideoUiState.Success(items)
                    } else {
                        currentShortsType = null
                        currentShortsId = null
                        _shortsUiState.value = VideoUiState.Error("No videos found")
                    }
                }
        }
    }

    private fun insertAds(videos: List<YoutubeVideo>): List<ShortsItem> {
        val items = mutableListOf<ShortsItem>()
        val adUnit = _shortsAdUnit.value

        videos.forEachIndexed { index, video ->
            items.add(ShortsItem.Video(video))
            if (adUnit != null && (index + 1) % 5 == 0 && index != videos.lastIndex) {
                items.add(ShortsItem.Ad(adUnit))
            }
        }
        return items
    }

    fun fetchVideoHub() {
        if (_hubUiState.value is HubUiState.Success) return

        viewModelScope.launch(exceptionHandler) {
            _hubUiState.value = HubUiState.Loading

            analyticsHelper.logEvent(
                AnalyticsEvent(
                    AnalyticsEvent.Types.SCREEN_TAB,
                    listOf(AnalyticsEvent.Param(key = SCREEN_NAME, "video_hub"))
                )
            )

            videoUseCase.getVideoHub()
                .catch { e ->
                    _hubUiState.value = HubUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { categories ->
                    if (categories.isNotEmpty()) {
                        val mappedCategories = withContext(Dispatchers.Default) {
                            categories.mapValues { entry ->
                                entry.value.map { ShortsItem.Video(it) }
                            }
                        }
                        _hubUiState.value = HubUiState.Success(mappedCategories)
                    } else {
                        _hubUiState.value = HubUiState.Error("No videos found")
                    }
                }
        }
    }

    fun logVideoClicked(video: YoutubeVideo) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.VIDEO_ACTION,
                listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ACTION, "video_clicked"),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VIDEO_ID, video.videoId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VIDEO_TITLE, video.title)
                )
            )
        )
    }

    fun logVideoPlayback(videoId: String, title: String, action: String) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                AnalyticsEvent.Types.VIDEO_ACTION,
                listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ACTION, action),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VIDEO_ID, videoId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.VIDEO_TITLE, title)
                )
            )
        )
    }

    fun logEvent(type: String, extras: List<AnalyticsEvent.Param> = emptyList()) {
        analyticsHelper.logEvent(AnalyticsEvent(type, extras))
    }

    fun logScreenEvent(screenName: String) {
        logEvent(
            AnalyticsEvent.Types.SCREEN_VIEW,
            listOf(AnalyticsEvent.Param(SCREEN_NAME, screenName))
        )
    }
}
