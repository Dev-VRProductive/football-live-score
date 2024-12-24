package designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil.size.Size
import com.google.android.material.bottomsheet.BottomSheetDialog

@Composable
fun Space() {
    Spacer(modifier = Modifier.size(25.dp))

}
@Composable
fun SmallSpace() {
    Spacer(modifier = Modifier.size(10.dp))

}
@Composable
fun MinSpace() {
    Spacer(modifier = Modifier.size(5.dp))

}
@Composable
fun DpSpace(size: Dp) {
    Spacer(modifier = Modifier.size(size))

}

@Composable
fun BottomBarSpace() {
    Spacer(modifier = Modifier.size(50.dp))

}