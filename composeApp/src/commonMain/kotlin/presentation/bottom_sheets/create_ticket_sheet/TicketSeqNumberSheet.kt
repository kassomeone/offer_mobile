package presentation.bottom_sheets.create_ticket_sheet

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import models.seq_list_for_tickets.SeqNajm
import presentation.components.CustomOutlinedTextField
import presentation.components.IconType
import utils.Utils.parseDateTime
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketSeqNumberSheet(
    data: List<SeqNajm?>? = listOf(),
    title: String,
    onDismiss: () -> Unit,
    onSelected: (selectedData: SeqNajm?) -> Unit
) {

    var searchQuery by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val filteredList = remember(searchQuery) {
        data?.filter {
            it?.seq?.contains(searchQuery, false) == true
        } as? ArrayList<SeqNajm?> ?: arrayListOf()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
                .fillMaxHeight(0.8f)
        ) {

            Text(title, fontSize = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))


            // Search Field
            CustomOutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = LanguageManager.currentStrings.search,
                leadingIcon = IconType.Vector(Icons.Default.Search),
                trailingIcon = if (searchQuery.isNotEmpty())
                    IconType.Vector(icon = Icons.Default.Clear , click = {
                        searchQuery = ""
                    }) else null
                ,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                label = LanguageManager.currentStrings.search,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
            )


            Spacer(modifier = Modifier.height(16.dp))

            // Filtered List
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!filteredList.isEmpty()) {
                    items(filteredList.size) { pos ->
                        Box(modifier = Modifier.fillMaxWidth().clickable {
                            onSelected(filteredList[pos])
                        }) {
                            Text(
                                text = getRefNoTitle(filteredList[pos]),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getRefNoTitle(seqNajm: SeqNajm?): String {
    val date = seqNajm?.date.toString().parseDateTime()
    val formatedDate = "${date?.first} ${date?.second}"


    return "${seqNajm?.seq}  $formatedDate"
}
