package presentation.screen.quotes_screen.vehicles.missingInformation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import presentation.components.CustomOutlinedTextField
import presentation.components.InActivityDetector.interactionModifier
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MissingInformationSheet(
    title: String = "",
    onDismiss: () -> Unit,
    itemLabel: (T) -> String,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    onSearch: (String) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {

        Column(
            modifier = interactionModifier.padding(16.dp)
                .fillMaxHeight(0.8f)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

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

            LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {

                if (items.isEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            text = LanguageManager.currentStrings.noResultFound
                        )
                    }

                } else {
                    items(items.size) {
                        Text(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onItemSelected(items[it])
                            }.padding(vertical = 10.dp),
                            textAlign = TextAlign.End,
                            text = itemLabel(items[it]).trim()
                        )
                    }
                }
            }

        }


    }
}