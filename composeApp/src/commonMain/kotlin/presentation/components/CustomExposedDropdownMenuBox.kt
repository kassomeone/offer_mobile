package presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomExposedDropdownMenuBox(
    modifier: Modifier = Modifier,
    label: String,
    selected: Pair<String, String>,
    options: Map<String, String>,
    onSelected: (Map.Entry<String, String>) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected.first,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(entry.key) },
                    onClick = {
                        onSelected(entry)
                        expanded = false
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SearchableMenuBox(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String,
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    onSearch: (String) -> Unit,
    onValueChanged: (String) -> Unit = {}
) {

    var isFocused by remember { mutableStateOf(false) }
    var value by remember(selectedItem) { mutableStateOf(selectedItem?.let { itemLabel(it) } ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current


    Column(modifier = modifier) {

        ExposedDropdownMenuBox(
            expanded = isFocused /*&& expanded*/,
            modifier = Modifier,
            onExpandedChange = {
                expanded = !expanded
            }
        ) {
            CustomOutlinedTextField(
                enabled = enabled,
                value = value,
                singleLine = true,
                onValueChange = {
                    value = it
                    errorText = if (it.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null
                    onSearch(it)
                    onValueChanged(it)
                    isFocused = true
                },
                trailingIcon = IconType.Vector(
                    icon = if (isFocused) Icons.Default.KeyboardArrowUp
                    else Icons.Default.ArrowDropDown,
                    color = if (enabled) AppColors.AppColor else Color.Gray
                ),
                errorText = errorText,
                label = label,
                placeholder = LanguageManager.currentStrings.search,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    }
            )

            ExposedDropdownMenu(
                expanded = isFocused /*&& expanded*/,
                onDismissRequest = { }
            ) {
                if (items.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text(LanguageManager.currentStrings.noResultFound) },
                        onClick = {
                            expanded = false
                            isFocused = false
                            focusManager.clearFocus()
                        }
                    )
                } else {
                    items.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(itemLabel(item)) },
                            onClick = {
                                onItemSelected(item)
                                errorText = null
                                expanded = false
                                isFocused = false
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SearchableMenuBox2(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String,
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    onSearch: (String) -> Unit,
    onValueChanged: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
            if (!expanded) {
                search = ""
                //onSearch("")
            }
        }
    ) {

        DropdownField(
            enabled = enabled,
            label = label,
            onClick = {},
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .conditionalFillMaxWidth(isMobile),
            errorValue = null,
            value = selectedItem?.let { itemLabel(it) } ?: ""
        )

        ExposedDropdownMenu(
            expanded = enabled && expanded,
            onDismissRequest = {
                expanded = false
                search = ""
                //onSearch("")
            }
        ) {

            CustomOutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                    onSearch(it)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                placeholder = LanguageManager.currentStrings.search,
                label = LanguageManager.currentStrings.search,
                modifier = Modifier
                    .conditionalFillMaxWidth(isMobile = isMobile)
                    .padding(8.dp)
            )

            if (items.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(LanguageManager.currentStrings.noResultFound) },
                    onClick = {}
                )
            } else {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(itemLabel(item)) },
                        onClick = {
                            onItemSelected(item)
                            expanded = false
                            search = ""
                            //onSearch("") // clear search
                        }
                    )
                }
            }
        }
    }
}