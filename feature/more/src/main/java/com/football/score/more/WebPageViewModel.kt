package com.football.score.more

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.football.common.extensions.WebRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WebPageViewModel @Inject constructor(savedStateHandle: SavedStateHandle) : ViewModel() {
    val webInfo = savedStateHandle.toRoute<WebRoute>()
}