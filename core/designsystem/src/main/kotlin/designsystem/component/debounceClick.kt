package designsystem.component

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun Modifier.debounceClick(
    debounceTime: Long = 500L, // Default debounce time
    isClickable: MutableState<Boolean> = remember { mutableStateOf(true) }, // Shared state
    onClick: () -> Unit
): Modifier {
    return this.clickable {
        if (isClickable.value) {
            isClickable.value = false // Disable all items
            onClick()

            CoroutineScope(Dispatchers.Main).launch {
                delay(debounceTime)
                isClickable.value = true // Re-enable all items
            }
        }
    }
}

@Composable
fun Modifier.debounceClick(
    debounceTime: Long = 500L, // Default debounce time in milliseconds
    onClick: () -> Unit
): Modifier {
    var isClickable by remember { mutableStateOf(true) }
    val handler = remember { Handler(Looper.getMainLooper()) }

    return this.clickable {
        if (isClickable) {
            isClickable = false
            onClick()
            handler.postDelayed({ isClickable = true }, debounceTime)
        }
    }
}