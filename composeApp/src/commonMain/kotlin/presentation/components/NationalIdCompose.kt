package presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem
import utils.Utils
import utils.Utils.isValidNationalId
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NationalIdCompose(
    modifier: Modifier = Modifier,
    nationalId: String,
    nationalIdError: String?,
    label: String = "",
    nationalIdList: List<PolicyHolderResponseItem>?,
    onValueChanged: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var nationalId by remember(nationalId) { mutableStateOf(nationalId) }
    var errorText by remember { mutableStateOf(nationalIdError) }

    LaunchedEffect(nationalId){
        delay(300.milliseconds)
        errorText = nationalId.isValidNationalId()
    }

    // Filter results based on input
    val filteredList = remember(nationalIdList, nationalId) {
        if (nationalId.isBlank()) nationalIdList
        else nationalIdList?.filter {
            it.clientNationalId?.contains(nationalId, ignoreCase = true) == true
        }
    }

    Column(modifier = modifier) {

        ExposedDropdownMenuBox(
            expanded = isFocused && filteredList?.isNotEmpty() == true && nationalId.isNotEmpty(),
            modifier = Modifier,
            onExpandedChange = { }
        ) {
            // Text field stays fully editable
            CustomOutlinedTextField(
                value = nationalId,
                singleLine = true,
                onValueChange = Utils.withMaxLength(isNationalId = true) {
                    nationalId = it
                    onValueChanged(it)
                    isFocused = true
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                errorText = errorText,
                label = label,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable , true)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    }
            )

            ExposedDropdownMenu(
                expanded = isFocused && filteredList?.isNotEmpty() == true && nationalId.isNotEmpty(),
                onDismissRequest = {  }
            ) {
                filteredList?.forEachIndexed { index, product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                nationalId = product.clientNationalId.toString()
                                errorText = nationalId.isValidNationalId()
                                onValueChanged(product.clientNationalId.toString())
                                isFocused = false
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) { Text(text = product.clientNationalId.toString()) }
                }
            }
        }

        /*// Text field stays fully editable
        CustomOutlinedTextField(
            value = nationalId,
            singleLine = true,
            onValueChange = Utils.withMaxLength {
                nationalId = it
                errorText = it.isValidNationalId()
                onValueChanged(it)
                isFocused = true
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            errorText = errorText,
            label = label,
            modifier = Modifier
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )

        // Custom dropdown: shows below text field
        AnimatedVisibility(
            visible = isFocused && filteredList?.isNotEmpty() == true && nationalId.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier
                    .padding(top = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier) {
                    filteredList?.forEach { product ->
                        Row(
                            modifier = Modifier
                                .clickable {
                                    nationalId = product.clientNationalId.toString()
                                    errorText = nationalId.isValidNationalId()
                                    onValueChanged(product.clientNationalId.toString())
                                    isFocused = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) { Text(text = product.clientNationalId.toString()) }
                    }
                }
            }
        }*/
    }
}

