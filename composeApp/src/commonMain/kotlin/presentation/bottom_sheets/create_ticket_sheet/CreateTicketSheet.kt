package presentation.bottom_sheets.create_ticket_sheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dropDownValues
import models.InsuranceTypeCodeModel
import models.seq_list_for_tickets.SeqNajm
import presentation.bottom_sheets.BottomSheet
import presentation.components.CustomButton
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.screen.quotes_screen.client_info_form.getTitle
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTicket(
    onDismissRequest: () -> Unit,
    onSubmit: (productType: InsuranceTypeCodeModel, type: InsuranceTypeCodeModel, refNo: SeqNajm, query: String) -> Unit
) {
    val viewModel = remember { CreateTicketViewModel() }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var productType by remember { mutableStateOf(dropDownValues.ticketProductType.insuranceTypeCodeModels[0]) }
    var type by remember {
        mutableStateOf(
            when (productType.code) {
                1 -> dropDownValues.ticketTypeForMotor.insuranceTypeCodeModels[0]
                2 -> dropDownValues.ticketTypeForHealth.insuranceTypeCodeModels[0]
                else -> dropDownValues.ticketTypeForMalPractice.insuranceTypeCodeModels[0]
            }
        )
    }


    var refNo by remember { mutableStateOf("") }
    var refNoError: String? by remember { mutableStateOf(null) }
    refNoError = if (refNo.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null

    var query by remember { mutableStateOf("") }

    val isSubmitEnabled = refNo.isNotBlank() && query.isNotBlank()

    // Track changes individually
    LaunchedEffect(productType) {
        refNo = ""
        type = when (productType.code) {
            1 -> dropDownValues.ticketTypeForMotor.insuranceTypeCodeModels[0]
            2 -> dropDownValues.ticketTypeForHealth.insuranceTypeCodeModels[0]
            else -> dropDownValues.ticketTypeForMalPractice.insuranceTypeCodeModels[0]
        }
    }

    LaunchedEffect(type) {
        refNo = ""
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = LanguageManager.currentStrings.createTicket,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            CustomFlowLayout {

                DropdownField(
                    label = LanguageManager.currentStrings.product,
                    onClick = {
                        viewModel.selectedSheet = TicketType.PRODUCTS
                        viewModel.isSheetVisible = true
                    },
                    modifier = Modifier.conditionalFillMaxWidth(isMobile),
                    errorValue = null,
                    value = getTitle(productType)
                )

                DropdownField(
                    label = LanguageManager.currentStrings.type, onClick = {
                        viewModel.selectedSheet = TicketType.TYPE
                        viewModel.isSheetVisible = true
                    },
                    modifier = Modifier.conditionalFillMaxWidth(isMobile),
                    value = getTitle(type)
                )


                DropdownField(
                    label = LanguageManager.currentStrings.sequenceNo,
                    onClick = {

                        val list = getListToShow(viewModel, productType, type)

                        if (!list.isNullOrEmpty()) {
                            viewModel.selectedSheet = TicketType.REF_NO
                            viewModel.isSheetVisible = true
                        } else {
                            refNoError =
                                LanguageManager.currentStrings.noHistoryFound
                        }

                    },
                    modifier = Modifier.conditionalFillMaxWidth(isMobile),
                    errorValue = refNoError, value = refNo
                )

                CustomOutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = LanguageManager.currentStrings.yourQuery,
                    modifier = Modifier.conditionalFillMaxWidth(isMobile),
                    maxLines = 5
                )
            }


            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(
                text =  LanguageManager.currentStrings.submit,
                onClick = {
                    viewModel.createTicket(productType, type, viewModel.selectRefNo, query) {
                        onSubmit(productType, type, viewModel.selectRefNo, query)
                    }
                },
                enabled = isSubmitEnabled,
                modifier = Modifier.conditionalFillMaxWidth(isMobile).align(Alignment.End)
            )
        }

        if (viewModel.isSheetVisible) {
            when (viewModel.selectedSheet) {
                TicketType.TYPE -> {
                    BottomSheet(
                        title = LanguageManager.currentStrings.type,
                        data = when (productType.code) {
                            1 -> dropDownValues.ticketTypeForMotor
                            2 -> dropDownValues.ticketTypeForHealth
                            else -> dropDownValues.ticketTypeForMalPractice
                        },
                        onDismiss = { viewModel.isSheetVisible = false },
                        onSelected = {
                            type = it
                            viewModel.isSheetVisible = false
                        })
                }

                TicketType.PRODUCTS -> {
                    BottomSheet(
                        title = LanguageManager.currentStrings.selectProductType,
                        data = dropDownValues.ticketProductType,
                        onDismiss = { viewModel.isSheetVisible = false },
                        onSelected = {
                            productType = it
                            viewModel.isSheetVisible = false
                        })
                }

                else -> {
                    TicketSeqNumberSheet(
                        title = LanguageManager.currentStrings.selectSequenceNo,
                        data = getListToShow(viewModel, productType, type),
                        onSelected = {
                            viewModel.isSheetVisible = false
                            viewModel.selectRefNo = it!!
                            refNo =
                                getRefNoTitle(it)
                        },
                        onDismiss = {
                            viewModel.isSheetVisible = false
                        })
                }
            }
        }

    }
}

fun getListToShow(
    viewModel: CreateTicketViewModel,
    productType: InsuranceTypeCodeModel,
    type: InsuranceTypeCodeModel
): List<SeqNajm?>? {

    return when (productType.code) {
        1 -> {
            when (type.code) {
                1, 4 -> {
                    viewModel.seqListForTicket.seqNajm
                }

                2, 3 -> {
                    viewModel.seqListForTicket.seqPayment
                }

                else -> {
                    null
                }
            }
        }

        2 -> {
            when (type.code) {
                1, 4 -> {
                    viewModel.seqListForTicket.healthPolicies
                }

                2, 3 -> {
                    viewModel.seqListForTicket.healthCrPayment
                }

                else -> {
                    null
                }
            }
        }

        else -> {
            when (type.code) {
                1, 4 -> {
                    viewModel.seqListForTicket.malPractice
                }

                2, 3 -> {
                    viewModel.seqListForTicket.malPracticePayment
                }

                else -> {
                    null
                }
            }
        }
    }

}





