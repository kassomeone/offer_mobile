package presentation.fragments.agent_purchased_policies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import presentation.bottom_sheets.DateBottomSheet
import presentation.components.CustomButton
import presentation.components.CustomExposedDropdownMenuBox
import presentation.components.DropdownField
import utils.language.language_manager.LanguageManager

val companyList = mapOf(
    "GGI" to "ggi",
    "Walaa" to "walaa",
    "Asico" to "asico",
    "Wataniya" to "wataniya",
    "Malath" to "malath",
    "Alsagr" to "alsagr",
    "Aljazira" to "aljazira",
    "Medgulf" to "medgulf"
)

val typeList = mapOf(
    "None" to "null",
    "TPL" to "quote-tpl",
    "COMP" to "quote-comp",
    "TPL Plus" to "quote-tplp"
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun FilterBottomSheet(
    onDismiss: () -> Unit,
    onSearchClicked: (
        company: Pair<String, String>,
        type: Pair<String, String>,
        referenceNo: String,
        startDate: String,
        endDate: String
    ) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedCompany by remember { mutableStateOf(companyList.entries.first().toPair()) }
    var selectedType by remember { mutableStateOf(typeList.entries.first().toPair()) }
    var referenceNo by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }

    var datePickerSheetVisible by remember { mutableStateOf(false) }
    var startDateSelected by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {


        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                LanguageManager.currentStrings.filterData,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            CustomExposedDropdownMenuBox(
                label = LanguageManager.currentStrings.selectCompany,
                selected = selectedCompany,
                options = companyList,
                onSelected = { selectedCompany = it.toPair() }
            )

            CustomExposedDropdownMenuBox(
                label = LanguageManager.currentStrings.selectType,
                selected = selectedType,
                options = typeList,
                onSelected = { selectedType = it.toPair() }
            )

            OutlinedTextField(
                value = referenceNo,
                onValueChange = { referenceNo = it },
                label = { Text(LanguageManager.currentStrings.referenceNo) },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = LanguageManager.currentStrings.startDate,
                onClick = {
                    startDateSelected = true
                    datePickerSheetVisible = true
                },
                leadingIcon = Icons.Default.DateRange,
                modifier = Modifier.fillMaxWidth(),
                errorValue = null,
                value = startDate
            )

            DropdownField(
                label = LanguageManager.currentStrings.endDate,
                onClick = {
                    startDateSelected = false
                    datePickerSheetVisible = true
                },
                leadingIcon = Icons.Default.DateRange,
                modifier = Modifier.fillMaxWidth(),
                errorValue = null,
                value = endDate
            )

            CustomButton(
                text = LanguageManager.currentStrings.search,
                onClick = {
                    onSearchClicked(
                        selectedCompany,
                        selectedType,
                        referenceNo,
                        startDate,
                        endDate
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }
    }


    if (datePickerSheetVisible) {


        DateBottomSheet(
            disablePreviousDates = false,
            title = LanguageManager.currentStrings.selectDate,
            onDismissSheet = { datePickerSheetVisible = false },
            onDateSelected = { formatedDate, millis ->
                datePickerSheetVisible = false

                if (startDateSelected) {
                    startDate = formatedDate
                } else {
                    endDate = formatedDate
                }

                /*millis?.let {
                    val timeZone = TimeZone.currentSystemDefault()
                    val dateTime: LocalDateTime = Instant.fromEpochMilliseconds(millis)
                        .toLocalDateTime(timeZone)

                    val selectedTime = dateTime.date.atStartOfDayIn(TimeZone.UTC)

                    if (startDateSelected) {
                        startDate = formatedDate
                    } else {
                        endDate = formatedDate
                        *//*endDate = dateTime.date
                            .plus(DatePeriod(days = 1))
                            .atStartOfDayIn(TimeZone.UTC)
                            .minus(1.nanoseconds).toString()*//*
                    }

                    println("---start---: $startDate")
                    println("---end---: $endDate")
                }*/
            }
        )
    }

}
