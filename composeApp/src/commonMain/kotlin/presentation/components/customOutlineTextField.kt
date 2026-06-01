package presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import presentation.components.InActivityDetector.lastInteractionTime
import utils.AppColors
import utils.AppConstants.Companion.getOutlineTextFieldColors
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

sealed class IconType {
    data class Vector(
        val icon: ImageVector,
        val color: Color = AppColors.AppColor,
        val click: (() -> Unit)? = null
    ) : IconType()

    data class Resource(
        val res: DrawableResource,
        val color: Color = AppColors.AppColor,
        val click: (() -> Unit)? = null
    ) : IconType()

    data class CircularProgressIndicator(
        val modifier: Modifier = Modifier,
        val strokeWidth: Dp = 2.dp,
        val color: Color = AppColors.AppColor
    ) : IconType()

    data class CustomButton(
        val modifier: Modifier = Modifier,
        val textModifier: Modifier = Modifier,
        val text: String,
        val textColor: Color = Color.White,
        val fontSize: TextUnit = 12.sp,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
        val shapeRadius: Dp = 5.dp,
        val inProgress: Boolean = false,
        val indicatorCompose : @Composable ()-> Unit = {}
    ) : IconType()

    data class Text(
        val modifier: Modifier = Modifier,
        val text: String
    ) : IconType()
}

@Composable
fun CustomOutlinedTextField(
    shouldApplyArabicDirection: Boolean = true,
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    outlinedBoxModifier: Modifier = if (isMobile) Modifier.fillMaxWidth() else Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorText: String? = null,
    singleLine: Boolean = false,
    leadingIcon: IconType? = null,
    trailingIcon: IconType? = null,
    placeholder: String? = null,
    supportingText: (@Composable () -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    passwordVisibility: Boolean = true
) {

    val keepLtr = keyboardOptions.keyboardType == KeyboardType.Number || !shouldApplyArabicDirection

    val changeIcons = LanguageManager.isArabicLanguage() &&
            (keyboardOptions.keyboardType == KeyboardType.Number || !shouldApplyArabicDirection)

    //val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    //val textAlignment = TextAlign.Start

    //CompositionLocalProvider(value = LocalLayoutDirection provides layoutDirection) {
        Column(modifier = modifier) {
            OutlinedTextField(
                value = value,
                onValueChange = {
                    lastInteractionTime = kotlin.time.Clock.System.now().toEpochMilliseconds()

                    if (keyboardOptions.keyboardType == KeyboardType.Number) {
                        val newValue = it.filter { digit -> digit.isDigit() }
                        onValueChange(newValue)
                    } else {
                        onValueChange(it)
                    }
                },
                enabled = enabled,
                maxLines = maxLines,
                singleLine = singleLine,
                shape = shape,
                supportingText = supportingText,
                keyboardOptions = keyboardOptions,
                label = label?.let {
                    {
                        Text(
                            modifier = Modifier,
                            text = label,
                            style = if (label.length > 30)
                                MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            else
                                MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start
                        )
                    }

                },
                textStyle = LocalTextStyle.current.copy(
                    textDirection = if (keepLtr)
                        TextDirection.Ltr else TextDirection.Content,
                    textAlign = TextAlign.Start
                ),
                visualTransformation =
                    if (passwordVisibility) VisualTransformation.None
                    else PasswordVisualTransformation(),

                readOnly = readOnly,

                placeholder = placeholder?.let {
                    {
                        Text(
                            color = Color.Gray,
                            text = it,
                            textAlign = TextAlign.Start
                        )
                    }
                },

                leadingIcon = if (!changeIcons) leadingIcon?.toComposable() else trailingIcon?.toComposable(),
                trailingIcon = if (!changeIcons) trailingIcon?.toComposable() else leadingIcon?.toComposable(),

                isError = isError || errorText != null,
                modifier = outlinedBoxModifier,
                colors = getOutlineTextFieldColors()
            )

            AddErrorText(errorText)
        }
   // }
}

@Composable
private fun IconType.toComposable(): @Composable (() -> Unit) = {
    when (this) {
        is IconType.Vector -> {
            val content: @Composable () -> Unit = {
                Icon(
                    imageVector = icon,
                    tint = color,
                    contentDescription = null
                )
            }
            if (click != null) IconButton(onClick = click) { content() } else content()
        }

        is IconType.Resource -> {
            val content: @Composable () -> Unit = {
                Icon(
                    painter = painterResource(res),
                    tint = color,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(horizontal = 2.dp),
                    contentDescription = null
                )
            }
            if (click != null) IconButton(onClick = click) { content() }
            else content()
        }

        is IconType.CircularProgressIndicator -> {
            CircularProgressIndicator(
                modifier = modifier,
                strokeWidth = strokeWidth
            )
        }

        is IconType.CustomButton -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.BottomCenter
            ) {
                CustomButton(
                    enabled = enabled,
                    shapeRadius = shapeRadius,
                    text = text,
                    onClick = onClick
                )

                indicatorCompose()
            }
        }

        is IconType.Text -> {
            Text(text)
        }
    }
}
