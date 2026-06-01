package presentation.screen.quotes_screen.client_info_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import layoutDirection
import presentation.components.CustomButton
import presentation.components.InActivityDetector
import presentation.components.MyRadioButton
import presentation.screen.quotes_screen.models.Address
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun MultipleAddressDialog(
    addresses: List<Address>? = null,
    onDismiss: () -> Unit,
    onCitySelected: (Address) -> Unit
) {
    var selectedIndex by remember { mutableStateOf<Address?>(null) }


    CompositionLocalProvider(value = LocalLayoutDirection provides layoutDirection) {
        AlertDialog(
            modifier = InActivityDetector.interactionModifier
                .padding(20.dp)
                .then(Modifier
                    /*if (isMobile) Modifier
                    else Modifier.width(300.dp)*/
                ),
            onDismissRequest = onDismiss,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = LanguageManager.currentStrings.selectYourCity,
                        fontSize = 20.sp
                    )

                    IconButton(onClick = { onDismiss() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }
            },
            text = {
                Column {
                    Text(
                        text = LanguageManager.currentStrings.weFoundMultipleAddresses,
                        color = AppColors.myTextColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = LanguageManager.currentStrings.noteLargeCityMoreExpensive,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    addresses?.let {
                        it.forEach { address ->

                            val city = address.city.toString()
                            val district = address.district.toString()

                            MyRadioButton(
                                text = "$city, $district",
                                modifier = Modifier,
                                isSelected = selectedIndex == address,
                                onClick = { selectedIndex = address }
                            )

                        }
                    }
                }
            },
            confirmButton = {
                CustomButton(
                    enabled = selectedIndex != null,
                    text = LanguageManager.currentStrings.ok,
                    onClick = {
                        selectedIndex?.let {
                            onCitySelected(it)
                            onDismiss()
                        }
                    }
                )
            }
        )
    }

}