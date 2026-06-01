package presentation.screen.quotes_screen.payment_form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import presentation.components.CustomFlowLayout
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.components.IconType
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.isValidEmail
import utils.Utils.isValidIBAN
import utils.Utils.isValidMobile
import utils.Utils.withMaxLength
import utils.language.language_manager.LanguageManager


@Composable
fun BillingDetailsForm(
    reviewInsuranceViewModel: ReviewInsurancePolicyViewModel,
    modifier: Modifier = Modifier
) {

    LaunchedEffect(Unit) {
        policyHolderData.data?.let { reviewInsuranceViewModel.buildBillingDetailsData(it) }
        reviewInsuranceViewModel.validateInitialFormData()
    }

    val uiData by mutableStateOf(reviewInsuranceViewModel.billingDetailsUIData)

    LaunchedEffect(uiData.billingIbanError , uiData.billingIban) {

        val ibanEnabled = Utils.getSettings()?.ibanCheckEnable == true
        if (ibanEnabled) {
            reviewInsuranceViewModel.billingDetailsUIData =
                reviewInsuranceViewModel.billingDetailsUIData
                    .copy(
                        billingIbanVerified = if (uiData.billingIbanError != null)
                            false else uiData.billingIbanVerified
                    )

            if (uiData.billingIbanError == null && uiData.billingIban.isNotEmpty()) {
                reviewInsuranceViewModel.verifyIban(
                    refNo = policyHolderData.data?.referenceNo.toString(),
                    billingIban = uiData.billingIban
                )
            }
        }

    }


    Card(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent, shape = RoundedCornerShape(10.dp)),
        elevation = CardDefaults.cardElevation(3.dp)

    ) {
        val weight = 0.5f
        Column(
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(10.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = LanguageManager.currentStrings.billingInformation,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(spaceBwFields))

            CustomFlowLayout(maxItemsInEachRow = if (isMobile) 2 else 20) {

                // First and Last Name
                CustomOutlinedTextField(

                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                    value = uiData.customerGivenName,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                customerGivenName = it,
                                customerGivenNameError = if (it.isEmpty()) LanguageManager.currentStrings.firstNameIsRequired else null
                            )
                    },
                    singleLine = true,
                    errorText = uiData.customerGivenNameError,
                    label = LanguageManager.currentStrings.firstName,
                )

                CustomOutlinedTextField(

                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                    value = uiData.customerSurname,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                customerSurname = it,
                                customerSurnameError = if (it.isEmpty()) LanguageManager.currentStrings.lastNameIsRequired else null
                            )
                    },
                    singleLine = true,
                    errorText = uiData.customerSurnameError,
                    label = LanguageManager.currentStrings.lastName,
                )

                CustomOutlinedTextField(
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                    shouldApplyArabicDirection = false,
                    value = uiData.customerEmail,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData = uiData.copy(
                            customerEmail = it,
                            customerEmailError = it.isValidEmail()
                        )
                    },
                    singleLine = true,
                    errorText = uiData.customerEmailError,
                    label = LanguageManager.currentStrings.email
                )


                CustomOutlinedTextField(
                    shouldApplyArabicDirection = false,
                    value = uiData.billingMobileNo,
                    onValueChange = withMaxLength { newValue ->
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingMobileNo = newValue,
                                billingMobileNoError = newValue.isValidMobile()
                            )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    errorText = uiData.billingMobileNoError,
                    label = LanguageManager.currentStrings.mobileNumber,
                    placeholder = AppConstants.MOBILE_PLACEHOLDER,
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                )

                CustomOutlinedTextField(
                    value = uiData.billingStreet1,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingStreet1 = it,
                                billingStreet1Error = if (it.isEmpty()) LanguageManager.currentStrings.streetIsRequired else null
                            )
                    },
                    singleLine = true,
                    errorText = uiData.billingStreet1Error,
                    label = LanguageManager.currentStrings.street,
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                )


                CustomOutlinedTextField(
                    value = uiData.billingCity,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingCity = it,
                                billingCityError = if (it.isEmpty()) LanguageManager.currentStrings.cityIsRequired else null
                            )
                    },
                    singleLine = true,
                    errorText = uiData.billingCityError,
                    label = LanguageManager.currentStrings.city,
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                )



                CustomOutlinedTextField(
                    value = uiData.billingState,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingState = it,
                                billingStateError = if (it.isEmpty()) LanguageManager.currentStrings.stateIsRequired else null
                            )
                    },
                    singleLine = true,
                    errorText = uiData.billingStateError,
                    label = LanguageManager.currentStrings.state,
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )


                DropdownField(
                    label = LanguageManager.currentStrings.country,
                    onClick = { reviewInsuranceViewModel.isSheetVisible = true },
                    modifier = Modifier.weight(weight),
                    errorValue = uiData.billingCountryError,
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                    value = getTitle(uiData.billingCountry)
                )

                CustomOutlinedTextField(
                    value = uiData.billingPostcode,
                    onValueChange = {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingPostcode = it,
                                billingPostcodeError = if (it.isEmpty()) LanguageManager.currentStrings.postcodeIsRequired else null
                            )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    errorText = uiData.billingPostcodeError,
                    label = LanguageManager.currentStrings.postCode,
                    modifier = Modifier.weight(weight),
                    outlinedBoxModifier = Modifier.fillMaxWidth()
                )

                val ibanLeadingIcon = if (reviewInsuranceViewModel.verifyingIBAN)
                    IconType.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                else if (uiData.billingIbanVerified)
                    IconType.Vector(icon = Icons.Default.Check)
                else null

                val showBankName = uiData.billingIbanVerified && !uiData.billingIbanBank.isNullOrEmpty()

                CustomOutlinedTextField(
                    value = uiData.billingIban,
                    onValueChange = withMaxLength(22) {
                        reviewInsuranceViewModel.billingDetailsUIData =
                            uiData.copy(
                                billingIban = it,
                                billingIbanError = it.isValidIBAN()
                            )
                    },
                    leadingIcon = IconType.Text(text = "SA"),
                    trailingIcon = ibanLeadingIcon,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    errorText = uiData.billingIbanError,
                    label = LanguageManager.currentStrings.iBANNumber,
                    modifier = /*if (showBankName)*/ Modifier.weight(weight) /*else Modifier*/,
                    outlinedBoxModifier = Modifier.fillMaxWidth(),
                )

                if (showBankName) {
                    CustomOutlinedTextField(
                        enabled = false,
                        value = uiData.billingIbanBank.toString(),
                        onValueChange = {},
                        singleLine = true,
                        label = LanguageManager.currentStrings.bankName,
                        modifier = Modifier.weight(weight),
                        outlinedBoxModifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

}