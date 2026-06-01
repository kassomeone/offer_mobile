package presentation.screen.referral

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.CustomScaffold
import presentation.components.DropdownField
import presentation.components.IconType
import presentation.components.NationalIdCompose
import presentation.components.SequenceCompose
import presentation.components.Tabs
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.spaceBwFields
import utils.Utils.isValidEmail
import utils.Utils.isValidIBAN
import utils.Utils.isValidMobile
import utils.Utils.isValidNationalId
import utils.Utils.verifyCustomCard
import utils.Utils.withMaxLength
import utils.language.language_manager.LanguageManager
import utils.language.languages.EnglishStrings.countryCode

class ReferralScreen : Screen {
    @Composable
    override fun Content() {

        val refViewModel = remember { ReferralViewModel() }
        val uiData = remember { refViewModel.policyHolderUiData }
        var selectedTab by remember { mutableStateOf(0) }

        val nationalIdLabel = when (selectedTab) {
            0 -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedID
            1 -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDBuyer
            else -> LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDNEWOwner
        }

        CustomScaffold(
            title = LanguageManager.currentStrings.referral,
        ) { it ->

            Column(
                Modifier.padding(
                    top = it.calculateTopPadding(),
                    start = 10.dp, end = 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(spaceBwFields)
            ) {

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tabs(
                        items = listOf(
                            LanguageManager.currentStrings.insureYourVehicle,
                            LanguageManager.currentStrings.ownerTransfer,
                            LanguageManager.currentStrings.customCard
                        ),
                        onTabChanged = { selectedTab = it },
                        parentWidth = maxWidth
                    )
                }

                NationalIdCompose(
                    label = nationalIdLabel,
                    nationalId = uiData.nationalId,
                    nationalIdError = uiData.nationalIDError,
                    nationalIdList = refViewModel.policyHoldersList,
                    onValueChanged = refViewModel::onNationalIdChange
                )


                if (
                    refViewModel.policyHolderUiData.nationalIDError == null
                    && refViewModel.policyHolderUiData.nationalId.isNotEmpty()
                ) {

                    DropdownField(
                        label = LanguageManager.currentStrings.dobMonth,
                        onClick = {
                            refViewModel.isSheetVisible = true
                            refViewModel.selectedSheet = BottomSheetCaller.MONTH
                        },
                        modifier = Modifier.fillMaxWidth(),
                        errorValue = uiData.dobMonthError,
                        value = getTitle(uiData.dobMonth)
                    )

                    DropdownField(
                        label = LanguageManager.currentStrings.dobYear,
                        onClick = {
                            refViewModel.isSheetVisible = true
                            refViewModel.selectedSheet = BottomSheetCaller.YEAR
                        },
                        modifier = Modifier.fillMaxWidth(),
                        errorValue = uiData.dobYearError,
                        value = getTitle(uiData.dobYear)
                    )
                }

                if (selectedTab != 2) {
                    SequenceCompose(
                        sequence = uiData.sequenceNumber,
                        sequenceResponse = refViewModel.sequenceResponse,
                        onValueChanged = refViewModel::onSeqNoChange,
                        isValidNationalId = uiData.nationalId.isValidNationalId() == null,
                    )
                }

                DropdownField(
                    label = LanguageManager.currentStrings.effectiveDate,
                    onClick = { refViewModel.datePickerSheetVisible = true },
                    leadingIcon = Icons.Default.DateRange,
                    modifier = Modifier.fillMaxWidth(),
                    errorValue = uiData.insuranceEffectiveDateError,
                    value = uiData.insuranceEffectiveDate
                )

                CustomOutlinedTextField(
                    value = uiData.mobile,
                    onValueChange = withMaxLength { it: String ->
                        val newValue = it.filter { it2 -> it2.isDigit() }

                        refViewModel.policyHolderUiData = uiData.copy(
                            mobile = newValue,
                            mobileError = newValue.isValidMobile()
                        )
                    },
                    leadingIcon = IconType.Text(text = countryCode),
                    label = LanguageManager.currentStrings.mobileNoWithStar,
                    placeholder = LanguageManager.currentStrings.mobileNoWithStar,
                    singleLine = true,
                    errorText = uiData.mobileError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                CustomOutlinedTextField(
                    value = uiData.email,
                    onValueChange = {
                        refViewModel.policyHolderUiData = uiData.copy(
                            email = it,
                            emailError = it.isValidEmail()
                        )
                    },
                    label = LanguageManager.currentStrings.email,
                    placeholder = LanguageManager.currentStrings.email,
                    singleLine = true,
                    errorText = uiData.emailError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                CustomOutlinedTextField(
                    value = uiData.iban,
                    onValueChange = withMaxLength(22) {
                        refViewModel.policyHolderUiData =
                            uiData.copy(
                                iban = it,
                                ibanError = it.isValidIBAN()
                            )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = IconType.Text(text = "SA"),
                    singleLine = true,
                    errorText = uiData.ibanError,
                    label = LanguageManager.currentStrings.iBANNumber,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedTab == 1) {

                    CustomOutlinedTextField(
                        value = uiData.sellerNationalId,
                        onValueChange = withMaxLength(isNationalId = true) {
                            refViewModel.policyHolderUiData = uiData.copy(
                                sellerNationalId = it,
                                sellerNationalIdError = it.isValidNationalId()
                            )

                            /*                            viewModel.checkButtonEnabled(
                                                            InsuranceType.OWNER_TRANSFER
                                                        )*/
                        },
                        label = LanguageManager.currentStrings.nationalIDSlashIqamaIDSlashCompanyUnifiedIDSeller,
                        singleLine = true,
                        //trailingIcon = { Icon(Icons.Default.Info, contentDescription = "Info") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        errorText = uiData.sellerNationalIdError,
                    )

                } else if (selectedTab == 2) {
                    CustomOutlinedTextField(
                        value = uiData.customCard,
                        onValueChange = withMaxLength {
                            refViewModel.policyHolderUiData = uiData.copy(
                                customCard = it,
                                customCardError = it.verifyCustomCard()
                            )

                            /*
                                                        viewModel.checkButtonEnabled(
                                                            InsuranceType.CUSTOM_CARD
                                                        )*/
                        },
                        label = LanguageManager.currentStrings.customCard,
                        singleLine = true,
                        isError = uiData.customCardError != null,
                        errorText = uiData.customCardError,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    DropdownField(
                        label = LanguageManager.currentStrings.manufactureYear,
                        onClick = {
                            refViewModel.isSheetVisible = true
                            refViewModel.selectedSheet = BottomSheetCaller.MANUFACTURING_YEAR
                        },
                        modifier = Modifier.fillMaxWidth(),
                        errorValue = uiData.manufactureYearError,
                        value = getTitle(uiData.manufactureYear)
                    )
                }

                CustomOutlinedTextField(
                    value = uiData.yourMobile,
                    onValueChange = withMaxLength { it: String ->
                        val newValue = it.filter { it2 -> it2.isDigit() }

                        refViewModel.policyHolderUiData = uiData.copy(
                            yourMobile = newValue,
                            yourMobileError = newValue.isValidMobile()
                        )
                    },
                    leadingIcon = IconType.Text(text = countryCode),
                    label = LanguageManager.currentStrings.yourMobileNumberOptional,
                    placeholder = LanguageManager.currentStrings.mobileNoWithStar,
                    singleLine = true,
                    errorText = uiData.yourMobileError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                CustomButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        refViewModel.sendVerificationCode(
                            uiData.mobile,
                            uiData.nationalId
                        )
                    },
                    shapeRadius = 10.dp,
                    text = LanguageManager.currentStrings.submit
                )
            }
        }
    }
}