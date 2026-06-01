package presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DynamicInlineIconText(
    modifier: Modifier = Modifier,
    textBefore: String,
    textAfter: String = " .",
    amount: String,
    inlineKey: String = "inlineIcon",
    icon: Painter,
    iconSize: Dp = 20.dp,
    iconPadding: Dp = 5.dp,
    iconWidth: TextUnit = 20.sp,
    iconHeight: TextUnit = 20.sp,
    textColor: Color = Color.Black,
    fontSize: TextUnit = 12.sp,
    lineHeight: TextUnit = 20.sp,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            append(textBefore)
            append("")
            appendInlineContent(inlineKey, "[ICON]")
            append(" ")
            append(amount)
            append(textAfter)
        },
        inlineContent = mapOf(
            inlineKey to InlineTextContent(
                Placeholder(
                    width = iconWidth,
                    height = iconHeight,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(iconSize)
                        .padding(iconPadding)
                )
            }
        ),
        fontSize = fontSize,
        color = textColor,
        textAlign = textAlign,
        lineHeight = lineHeight
    )
}