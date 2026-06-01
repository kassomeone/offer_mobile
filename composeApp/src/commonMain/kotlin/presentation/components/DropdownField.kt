package presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile

@Composable
fun DropdownField(
    enabled: Boolean = true,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorValue: String? = null,
    value: String,
    outlinedBoxModifier : Modifier = if (isMobile) Modifier.fillMaxWidth() else Modifier,
    singleLine : Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Column(modifier = modifier) {

        Box {

            CustomOutlinedTextField(
                value = value,
                onValueChange = {},
                label = label,
                singleLine = singleLine,
                enabled = enabled,
                readOnly = true,
                modifier = Modifier,
                outlinedBoxModifier = outlinedBoxModifier,
                trailingIcon = IconType.Vector(
                    Icons.Default.ArrowDropDown,
                    color = if (enabled) AppColors.AppColor else Color.Gray
                ),
                leadingIcon = leadingIcon?.let { IconType.Vector(it) },
                errorText = errorValue,
                placeholder = label,
                isError = errorValue != null,
            )

            // Transparent overlay to capture clicks
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onClick()
                    }
            )
        }
    }


}