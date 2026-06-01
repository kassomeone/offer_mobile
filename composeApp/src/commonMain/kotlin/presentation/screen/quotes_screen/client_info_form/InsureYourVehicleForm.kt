package presentation.screen.quotes_screen.client_info_form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import models.InsuranceTypeCodeModel
import models.enums.InsuranceType
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.components.NationalIdCompose
import presentation.components.SequenceCompose
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.mainQuoteViewModel
import utils.LogInManager
import utils.Utils
import utils.Utils.isValidNationalId
import utils.Utils.verifyCustomCard
import utils.language.language_manager.LanguageManager

@Composable
fun IqamaFormScreen(
    viewModel: ClientInfoViewHolder,
    selectedTab: InsuranceType
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
        //.verticalScroll(rememberScrollState())
        //.imePadding()
    ) {

        val nationalIdLabel = when (selectedTab) {
            InsuranceType.INSURE_YOUR_VEHICLE -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedID
            InsuranceType.OWNER_TRANSFER -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDBuyer
            InsuranceType.AUTHORIZED_DRIVER -> LanguageManager.currentStrings.nationalIDIqamaIDInTam
            else -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDNEWOwner
        }

        LargeScreenInsuranceView(viewModel, nationalIdLabel, selectedTab)

    }
}

@Composable
fun LargeScreenInsuranceView(
    viewModel: ClientInfoViewHolder,
    nationalIdLabel: String,
    selectedTab: InsuranceType
) {

    LaunchedEffect(Unit) {
        viewModel.policyHolderUiData.selectedCity = null

        if (selectedTab == InsuranceType.CUSTOM_CARD)
            mainQuoteViewModel.vehiclesViewModel.getVehicleBrands()
    }

    LaunchedEffect(LogInManager.loggedIn) {
        if (viewModel.policyHolderUiData.nationalId.isEmpty()) {
            viewModel.policyHolderUiData = viewModel.buildPolicyHolderUiData()
        }
    }

    LaunchedEffect(viewModel.policyHolderUiData) {
        viewModel.updateErrorMessages()
        viewModel.checkButtonEnabled(selectedTab)
    }


    viewModel.policyHolderUiData.selectedTab = when (selectedTab) {
        InsuranceType.INSURE_YOUR_VEHICLE -> "OWNER_INSURANCE"
        InsuranceType.OWNER_TRANSFER -> "TRANSFER_OWNERSHIP"
        InsuranceType.AUTHORIZED_DRIVER -> "AUTHORIZED_DRIVER"
        InsuranceType.CUSTOM_CARD -> "INSURANCE_BY_CUSTMOS_CARD"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        CustomFlowLayout(modifier = Modifier.fillMaxWidth()) {

            NationalIdCompose(
                label = nationalIdLabel,
                nationalId = viewModel.policyHolderUiData.nationalId,
                nationalIdError = viewModel.policyHolderUiData.nationalIDError,
                onValueChanged = viewModel::onNationalIdChange,
                nationalIdList = viewModel.policyHoldersList,
                modifier = Modifier
            )

            if (
                viewModel.policyHolderUiData.nationalIDError == null &&
                viewModel.policyHolderUiData.nationalId.isNotEmpty()
            ) {

                DropdownField(
                    label = LanguageManager.currentStrings.dobMonth,
                    onClick = {
                        viewModel.isSheetVisible = true
                        viewModel.selectedSheet = BottomSheetCaller.MONTH
                    },
                    modifier = Modifier,
                    errorValue = viewModel.policyHolderUiData.dobMonthError,
                    value = if (viewModel.policyHolderUiData.dobMonth == null) "" else getTitle(
                        viewModel.policyHolderUiData.dobMonth
                    )
                )



                DropdownField(
                    label = LanguageManager.currentStrings.dobYear,
                    onClick = {
                        viewModel.isSheetVisible = true
                        viewModel.selectedSheet = BottomSheetCaller.YEAR
                    },
                    modifier = Modifier,
                    errorValue = viewModel.policyHolderUiData.dobYearError,
                    value = if (viewModel.policyHolderUiData.dobYear == null) "" else getTitle(
                        viewModel.policyHolderUiData.dobYear
                    )
                )

            }

            // Sequence Number (when applicable)
            if (selectedTab != InsuranceType.CUSTOM_CARD) {

                SequenceCompose(
                    modifier = Modifier,
                    sequence = viewModel.policyHolderUiData.sequenceNumber,
                    sequenceError = viewModel.policyHolderUiData.sequenceNumberError,
                    sequenceResponse = viewModel.sequenceResponse,
                    onValueChanged = viewModel::onSeqNoChange,
                    isValidNationalId = viewModel.policyHolderUiData.nationalId.isValidNationalId() == null,
                )

            }

            // Effective Date

            DropdownField(
                label = LanguageManager.currentStrings.effectiveDate,
                onClick = { viewModel.datePickerSheetVisible = true },
                leadingIcon = Icons.Default.DateRange,
                modifier = Modifier,
                errorValue = viewModel.policyHolderUiData.insuranceEffectiveDateError,
                value = viewModel.policyHolderUiData.insuranceEffectiveDate
            )


            // Conditional fields based on tab
            when (selectedTab) {
                InsuranceType.OWNER_TRANSFER -> {

                    CustomOutlinedTextField(
                        value = viewModel.policyHolderUiData.sellerNationalId,
                        onValueChange = Utils.withMaxLength(isNationalId = true) {
                            viewModel.policyHolderUiData = viewModel.policyHolderUiData.copy(
                                sellerNationalId = it,
                                sellerNationalIdError = it.isValidNationalId()
                            )
                        },
                        label = LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDSeller,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier,
                        errorText = viewModel.policyHolderUiData.sellerNationalIdError,
                    )

                }

                InsuranceType.CUSTOM_CARD -> {

                    CustomOutlinedTextField(
                        value = viewModel.policyHolderUiData.customCard,
                        onValueChange = Utils.withMaxLength {
                            viewModel.policyHolderUiData = viewModel.policyHolderUiData.copy(
                                customCard = it,
                                customCardError = it.verifyCustomCard()
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = LanguageManager.currentStrings.customCard,
                        singleLine = true,
                        isError = viewModel.policyHolderUiData.customCardError != null,
                        errorText = viewModel.policyHolderUiData.customCardError,
                        modifier = Modifier,
                    )



                    DropdownField(
                        label = LanguageManager.currentStrings.manufactureYear,
                        onClick = {
                            viewModel.isSheetVisible = true
                            viewModel.selectedSheet = BottomSheetCaller.MANUFACTURING_YEAR
                        },
                        modifier = Modifier,
                        errorValue = viewModel.policyHolderUiData.manufactureYearError,
                        value = if (viewModel.policyHolderUiData.manufactureYear == null) "" else getTitle(
                            viewModel.policyHolderUiData.manufactureYear
                        )
                    )

                }

                else -> {
                    // Additional fields for other insurance types can be added here
                }
            }
        }
    }
}

fun getTitle(selectedMonth: InsuranceTypeCodeModel?): String {
    selectedMonth?.let {
        return if (LanguageManager.isEnglishLanguage())
            it.description.en
        else
            it.description.ar
    }

    return selectedMonth?.description?.en.toString()
}