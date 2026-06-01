package presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import models.SequenceResponse
import utils.Utils
import utils.Utils.isValidSequenceNumber
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SequenceCompose(
    modifier: Modifier = Modifier,
    sequence: String,
    sequenceError : String? = null,
    sequenceResponse: List<SequenceResponse>?,
    isValidNationalId: Boolean,
    onValueChanged: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var sequenceNumber by remember { mutableStateOf(sequence) }
    var errorText by remember { mutableStateOf(sequenceError) }

    LaunchedEffect(Unit){
        delay(300.milliseconds)
        errorText = sequenceNumber.isValidSequenceNumber()
    }

    // Filter results based on input
    val filteredList = remember(sequenceResponse, sequenceNumber) {
        if (sequenceNumber.isBlank()) sequenceResponse
        else sequenceResponse?.filter {
            it.sequenceNo?.contains(sequenceNumber, ignoreCase = true) == true
        }
    }

    Column(modifier = modifier) {

        ExposedDropdownMenuBox(
            expanded = isFocused && filteredList?.isNotEmpty() == true && isValidNationalId && sequenceNumber.isNotEmpty(),
            modifier = Modifier,
            onExpandedChange = { }
        ) {
            CustomOutlinedTextField(
                value = sequenceNumber,
                singleLine = true,
                onValueChange = Utils.withMaxLength {
                    sequenceNumber = it
                    errorText = it.isValidSequenceNumber()
                    onValueChanged(it)
                    isFocused = true
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                errorText = errorText,
                label = LanguageManager.currentStrings.sequenceNo,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable , true)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    }
            )

            ExposedDropdownMenu(
                expanded = isFocused && filteredList?.isNotEmpty() == true && isValidNationalId && sequenceNumber.isNotEmpty(),
                onDismissRequest = {  }
            ) {
                filteredList?.forEachIndexed { index, product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val seq = product.sequenceNo.toString()
                                sequenceNumber = seq
                                errorText = seq.isValidSequenceNumber()
                                onValueChanged(seq)
                                isFocused = false
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyCoilImage(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .padding(end = 6.dp),
                            imageUrl = product.logoUrl.toString()
                        )

                        Text("${product.sequenceNo} - ${product.make}")
                    }
                }
            }
        }

        /*// Text field stays fully editable
        CustomOutlinedTextField(
            value = sequenceNumber,
            singleLine = true,
            onValueChange = Utils.withMaxLength {
                sequenceNumber = it
                errorText = it.isValidSequenceNumber()
                onValueChanged(it)
                isFocused = true
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            errorText = errorText,
            label = LanguageManager.currentStrings.sequenceNo,
            modifier = Modifier
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )

        // Custom dropdown: shows below text field
        AnimatedVisibility(
            visible = isFocused && filteredList?.isNotEmpty() == true && isValidNationalId && sequenceNumber.isNotEmpty(),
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
                                    val seq = product.sequenceNo.toString()
                                    sequenceNumber = seq
                                    errorText = seq.isValidSequenceNumber()
                                    onValueChanged(seq)
                                    isFocused = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KamelImage(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .padding(end = 6.dp),
                                resource = asyncPainterResource(product.logoUrl.toString()),
                                contentScale = ContentScale.Fit,
                                contentDescription = null,
                                onLoading = {
                                    CircularProgressIndicator()
                                }
                            )
                            Text("${product.sequenceNo} - ${product.make}")
                        }
                    }
                }
            }
        }*/
    }
}

