package presentation.fragments.ticket

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import models.ticket_by_userid.Ticket
import presentation.bottom_sheets.create_ticket_sheet.CreateTicket
import presentation.components.CustomButton
import presentation.components.ItemRow
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.PaginatedList
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.parseDateTimeTicketList
import utils.language.language_manager.LanguageManager


@Composable
fun TicketCompose() {
    val ticketModel = remember { TicketsViewModel() }
    val state by ticketModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(top = 20.dp)) {

        Box(modifier = Modifier.weight(1f)) {
            when (state.apiStatus) {
                UiStates.None -> {}
                UiStates.Loading -> LoadingScreen()
                UiStates.Success -> {
                    if (ticketModel.tickets.tickets.isNullOrEmpty()) {
                        NoDataFound(LanguageManager.currentStrings.noTicketsCreatedYet)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (ticketModel.tickets.tickets.isNullOrEmpty()) {
                                NoDataFound(LanguageManager.currentStrings.noTicketsCreatedYet)
                            } else
                                TicketInfoList(ticketModel)
                        }
                    }
                }

                UiStates.Error -> {
                    RetryScreen(
                        message = LanguageManager.currentStrings.retry,
                        onRetry = { ticketModel.retry() }
                    )
                }
            }
        }

        CustomButton(
            modifier = Modifier.conditionalFillMaxWidth(isMobile = isMobile).align(Alignment.End),
            onClick = { ticketModel.showDialog = true },
            text = LanguageManager.currentStrings.createTicket
        )

        Spacer(modifier = Modifier.height(spaceBwFields * 2))
    }

    if (ticketModel.showDialog) {

        CreateTicket(
            onDismissRequest = {
                ticketModel.showDialog = false
            },
            onSubmit = { _, _, _, _ ->
                ticketModel.getTickets(0)
                ticketModel.showDialog = false
            }
        )
    }
}

@Composable
private fun TicketInfoList(ticketModel: TicketsViewModel) {

    ticketModel.tickets.tickets?.let {
        PaginatedList(
            items = it,
            paginationState = ticketModel.paginationState,
            onLoadMore = { nextIndex ->
                ticketModel.getTickets(nextIndex)
            },
            loadingContent = { CircularProgressIndicator() },
            itemContent = { ticket ->
                TicketCard(ticket)
            }
        )
    }



    /*LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(viewModel.tickets.tickets!!) { ticket ->
            TicketCard(ticket)
        }
    }*/
}


@Composable
fun TicketCard(it: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .background(Color.Transparent)
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
                .background(Color.White) // Set background color here
                .padding(12.dp)
        ) {

            val date = it.createdDate.toString().parseDateTimeTicketList()
            val formatedDate = "${date?.first} ${date?.second}"

            val isOpen = it.status.toString().equals("Open", true)

            ItemRow("${LanguageManager.currentStrings.ticketNo}:", it.ticketNumber.toString())
            ItemRow("${LanguageManager.currentStrings.createdAt}:", formatedDate)
            ItemRow("${LanguageManager.currentStrings.subject}:", it.subject.toString())
            //ItemRow("status:", it.statusType.toString())

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(
                    modifier = Modifier.weight(1f),
                    text = "${LanguageManager.currentStrings.status}:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    modifier = Modifier.weight(1f)
                        .padding(5.dp)
                        .background(
                            if (!isOpen)
                                AppColors.ExpiredButtonColor else AppColors.ToastSuccess,
                            RoundedCornerShape(5.dp)
                        ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    text = it.status.toString(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        }
    }
}


fun extractDateFromTimestamp(timestamp: String): String {
    return try {
        // Split on 'T' and take the first part
        timestamp.substringBefore("T")
    } catch (e: Exception) {
        // Fallback if format is unexpected
        println("Error parsing timestamp: ${e.message}")
        timestamp.takeWhile { it != 'T' }.ifEmpty { timestamp }
    }
}
/*
fun formatDate(inputDate: String): String {
    // Parse the input date
    val instant = Instant.parse(inputDate) // Automatically handles ISO 8601 format

    // Convert to local date-time
    val localDateTime = instant.toLocalDateTime(TimeZone.UTC)

    // Format the date as desired
    val formattedDate = "${localDateTime.dayOfMonth.toString().padStart(2, '0')}-" +
            "${localDateTime.monthNumber.toString().padStart(2, '0')}-${localDateTime.year} " +
            "${localDateTime.hour.toString().padStart(2, '0')}:" +
            "${localDateTime.minute.toString().padStart(2, '0')}:" +
            "${localDateTime.second.toString().padStart(2, '0')} " +
            if (localDateTime.hour >= 12) "PM" else "AM"

    return formattedDate
}*/
