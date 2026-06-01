package presentation.bottom_sheets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDefaults.DatePickerHeadline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import presentation.components.InActivityDetector.interactionModifier
import presentation.screen.quotes_screen.spaceBwFields
import showErrorForBottomSheet
import utils.AppColors
import utils.AppConstants
import utils.language.language_manager.LanguageManager
import kotlin.time.Clock

const val FUTURE_DATES_IN_WEEKS = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateBottomSheet(
    title: String,
    onDismissSheet: () -> Unit,
    onDateSelected: (selectedMonth: String, millis : Long?) -> Unit,
    disablePreviousDates : Boolean = true
) {

    val timeZone = TimeZone.currentSystemDefault()

    // Get the current date
    val currentDate = Clock.System.now().toLocalDateTime(timeZone).date
    val tomorrowDate = currentDate.plus(1, kotlinx.datetime.DateTimeUnit.DAY)

    // Start of tomorrow in milliseconds
    val startOfTomorrowMillis = tomorrowDate.atStartOfDayIn(timeZone).toEpochMilliseconds()

    // Calculate the end date as 3 weeks from tomorrow
    val endDate = tomorrowDate.plus(FUTURE_DATES_IN_WEEKS, kotlinx.datetime.DateTimeUnit.WEEK)
    val endOfThreeWeeksMillis = endDate.atStartOfDayIn(timeZone).toEpochMilliseconds()

    // Define selectable dates (only dates within the next 3 weeks)
    val selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            return if (disablePreviousDates) utcTimeMillis in startOfTomorrowMillis..endOfThreeWeeksMillis else true
        }
    }

    // Initialize the DatePicker state with the selectable dates
    val state = rememberDatePickerState(
        selectableDates = selectableDates
    )

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        modifier = interactionModifier,
        onDismissRequest = onDismissSheet,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                title,
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            DatePicker(
                state = state,
                modifier = Modifier.padding(2.dp).fillMaxWidth(),
                dateFormatter = remember { DatePickerDefaults.dateFormatter() },
                title = null,
                headline = {
                    DatePickerHeadline(
                        selectedDateMillis = state.selectedDateMillis,
                        displayMode = state.displayMode,
                        dateFormatter = DatePickerDefaults.dateFormatter(),
                        modifier = Modifier.padding(16.dp)
                    )
                },
                showModeToggle = true,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    selectedDayContentColor = Color.White,
                    selectedDayContainerColor = AppColors.AppColor,
                    todayContentColor = Color.Gray,
                    todayDateBorderColor = Color.Transparent
                )
            )

            Button(
                modifier = Modifier.padding(bottom = 45.dp, end = spaceBwFields)
                    .align(Alignment.End),
                onClick = {
                    
                    if (state.selectedDateMillis != null) {
                        onDateSelected(
                            convertMillisToFormattedDate(state.selectedDateMillis!!),
                            state.selectedDateMillis
                        )
                    } else {
                        scope.launch {
                            showErrorForBottomSheet(LanguageManager.currentStrings.selectDate)
                        }
                    }
                },
                colors = AppConstants.getButtonColors()
            ) {
                Text(
                    text = LanguageManager.currentStrings.done,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp)
                )
            }

        }
    }
}

fun convertMillisToFormattedDate(millis: Long): String {
    val instant = kotlin.time.Instant.fromEpochMilliseconds(millis)
    val timeZone = TimeZone.currentSystemDefault()
    val localDateTime = instant.toLocalDateTime(timeZone)

    // Return the formatted date as yyyy-MM-dd
    return "${localDateTime.date.year}-${
        localDateTime.date.month.number.toString().padStart(2, '0')
    }-${localDateTime.date.day.toString().padStart(2, '0')}"
}
