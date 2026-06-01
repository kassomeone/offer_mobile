package presentation.bottom_sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import models.DataXXX
import models.InsuranceTypeCodeModel
import presentation.components.CustomOutlinedTextField
import presentation.components.IconType
import presentation.components.InActivityDetector.interactionModifier
import presentation.screen.quotes_screen.client_info_form.getTitle
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager
import utils.language.language_manager.LanguageManager.currentLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    alreadySelected: ArrayList<String>? = arrayListOf(),
    data: DataXXX? = DataXXX(),
    title: String,
    onDismiss: () -> Unit,
    onSelected: (selectedData: InsuranceTypeCodeModel) -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    ) {

    val focusRequesters = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(100)
        focusRequesters.requestFocus()
    }

    var searchQuery by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filteredList = remember(searchQuery) {
        data?.insuranceTypeCodeModels?.filter {
            if (LanguageManager.isEnglishLanguage()) {
                it.description.en.contains(
                    searchQuery, ignoreCase = true
                )
            } else {
                it.description.ar.contains(
                    searchQuery, ignoreCase = true
                )
            }
        } as ArrayList
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = interactionModifier.padding(16.dp)
                .fillMaxHeight(0.8f)
        ) {
            Text(title, fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))


            // Search Field
            CustomOutlinedTextField(
                label = LanguageManager.currentStrings.search,
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = LanguageManager.currentStrings.search,
                leadingIcon = IconType.Vector(Icons.Default.Search),
                trailingIcon = if (searchQuery.isNotEmpty())
                    IconType.Vector(
                        icon = Icons.Default.Clear,
                        click = { searchQuery = "" }
                    ) else null,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .conditionalFillMaxWidth(isMobile)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer,
                        RoundedCornerShape(12.dp)
                    ).focusRequester(focusRequesters)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtered List
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                if (!filteredList.isEmpty()) {
                    items(filteredList.size) { pos ->

                        val isAlreadySelected =
                            alreadySelected?.contains(getTitle(filteredList[pos])) == true


                        Box(modifier = Modifier.fillMaxWidth().clickable {
                            if (!isAlreadySelected)
                                onSelected(filteredList[pos])
                        }) {
                            Text(
                                text = getTitle(filteredList[pos]),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(15.dp),
                                color = if (isAlreadySelected) Color.Gray
                                else AppColors.myTextColor
                            )
                        }
                    }
                }
            }
        }
    }
}

