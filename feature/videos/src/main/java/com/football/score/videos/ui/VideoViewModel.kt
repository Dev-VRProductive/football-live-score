package com.football.score.videos.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope // Import for viewModelScope
import com.football.common.extensions.VideoDetailRoute // Your import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class VideoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // The key used for the videoId argument in your navigation graph.
    // Replace "videoId" if your argument name is different (e.g., from path "video/{myVideoIdArg}")
    private val videoIdArgKey = "videoId"

    val videoRoute: StateFlow<VideoDetailRoute> =
        savedStateHandle.getStateFlow(key = videoIdArgKey, initialValue = "") // Provide a default for videoId string
            .map { currentVideoId ->
                VideoDetailRoute(videoId = currentVideoId) // Construct VideoDetailRoute directly
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                // Use `toRoute<VideoDetailRoute>()` for the initial value if it's reliable for the first emission
                // This assumes `toRoute` can correctly parse the initial `savedStateHandle`
                // or if `initialValue` of `getStateFlow` is sufficient to build a valid initial `VideoDetailRoute`.
                // If `savedStateHandle.toRoute<VideoDetailRoute>()` might fail if `videoIdArgKey` is not yet populated,
                // consider a safer initial value based on the initialValue of getStateFlow.
                initialValue = VideoDetailRoute(videoId = savedStateHandle[videoIdArgKey] ?: "")
            )
}