import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


data class CloudConfig(
    val alignment: Alignment,
    val offsetX: Dp,
    val offsetY: Dp,
    val size: Dp,
    val color: Color,
    val alpha: Float
)


private val BackgroundClouds = listOf(
    CloudConfig(Alignment.TopEnd, (-16).dp, 24.dp, 72.dp, Color(0xFFFF4B91), 0.15f),
    CloudConfig(Alignment.TopStart, (-30).dp, 120.dp, 100.dp, Color(0xFFA885B4), 0.10f),
    CloudConfig(Alignment.TopEnd, 20.dp, 550.dp, 80.dp, Color(0xFFA885B4), 0.08f),
    CloudConfig(Alignment.TopStart, (-10).dp, 900.dp, 64.dp, Color(0xFFFF4B91), 0.12f),
    CloudConfig(Alignment.TopEnd, (-24).dp, 1350.dp, 90.dp, Color(0xFFA885B4), 0.15f)
)