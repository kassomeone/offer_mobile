package presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import utils.AppColors
import utils.AppConstants.Companion.getButtonColors

@Composable
fun CustomButton(
    modifier: Modifier = Modifier,
    progressIndicatorModifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    text: String,
    progressColorBar : Color = Color.White,
    textColor: Color = Color.White,
    fontSize : TextUnit = TextUnit.Unspecified,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shapeRadius : Dp = 4.dp,
    bgColor : Color = AppColors.AppColor,
    loading: Boolean = false
) {

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(shapeRadius),
        colors = getButtonColors(bgColor, textColor)
    ) {

        Box(
            modifier = Modifier,
            contentAlignment = Alignment.Center
        ) {
            // Keep text space stable
            Text(
                text = text,
                fontSize = fontSize,
                textAlign = TextAlign.Center,
                modifier = textModifier.alpha(if (loading) 0.5f else 1f)
            )

            if (loading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = progressIndicatorModifier,
                    color = progressColorBar
                )
            }
        }

    }

}