package designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.football.common.R
import designsystem.icon.NiaIcons

@Composable
fun BackItem(onBack: () -> Unit) {
    Row(Modifier.clickable {
        onBack.invoke()
    }, verticalAlignment = Alignment.CenterVertically) {
        MinSpace()
        Icon(
            imageVector = NiaIcons.ArrowBack,
            contentDescription = "Back",
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
        MinSpace()
        Text(stringResource(R.string.back), fontSize = 14.sp)
    }
}