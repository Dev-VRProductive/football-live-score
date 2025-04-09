package com.football.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.football.common.result.Result
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

open class BaseViewModel<O> : ViewModel() {

    protected var _emitter: MutableStateFlow<Result<*>> =
        MutableStateFlow(Result.Loading<O>())
    val emitter = _emitter.asStateFlow()


    fun response(): (Result<*>) -> Unit = {
        viewModelScope.launch {
            _emitter.emit(it)
        }
    }


    suspend fun emitData(resource: Result<*>) {
        _emitter.emit(resource)
    }

    //Added for safer side
    fun clear() {
        viewModelScope.cancel("Cancel ongoing request")
    }


}