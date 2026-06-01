package presentation.screen.quotes_screen.payment_form

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dropDownValues
import isKioskDevice
import logOutDialog
import models.InsuranceTypeCodeModel
import models.enums.PaymentMethods
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_mada
import offer.composeapp.generated.resources.ic_mastercard
import offer.composeapp.generated.resources.ic_sadad_icon
import offer.composeapp.generated.resources.ic_visa
import offer.composeapp.generated.resources.riyal_symbol
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomButton
import presentation.components.CustomFlowLayout
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.quotes_list.CoverageType
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@Composable
fun ReviewInsurancePolicy(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {

    Column(
        modifier = Modifier.fillMaxSize()
        //.verticalScroll(rememberScrollState())
        //.imePadding()
    ) {

        Column(
            modifier = Modifier.imePadding()
        ) {

            if (!isMobile) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(Modifier.weight(0.7f)) {

                        BillingDetailsForm(
                            reviewInsuranceViewModel = reviewInsuranceViewModel,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(spaceBwFields * 2))

                        PolicyDetails(
                            reviewInsuranceViewModel,
                            modifier = Modifier.fillMaxWidth()
                        )

                    }

                    Invoice(
                        reviewInsuranceViewModel = reviewInsuranceViewModel,
                        modifier = Modifier.weight(0.3f)
                    )
                }

            } else {
                Spacer(modifier = Modifier.height(spaceBwFields))

                BillingDetailsForm(
                    reviewInsuranceViewModel = reviewInsuranceViewModel,
                    modifier = Modifier
                )
                Spacer(modifier = Modifier.height(spaceBwFields * 2))


                PolicyDetails(
                    reviewInsuranceViewModel,
                    modifier = Modifier
                )

                Spacer(modifier = Modifier.height(spaceBwFields))

                Invoice(
                    reviewInsuranceViewModel = reviewInsuranceViewModel,
                    modifier = Modifier
                )

            }

            Spacer(modifier = Modifier.height(spaceBwFields * 2))
            PaymentSection(reviewInsuranceViewModel)

            Spacer(modifier = Modifier.height(spaceBwFields * 2))
            TermsAndConditionsCompose(reviewInsuranceViewModel)

        }

        Spacer(modifier = Modifier.height(spaceBwFields * 2))


        Box(modifier = Modifier.fillMaxWidth()) {

            val modifier = Modifier
                .conditionalFillMaxWidth(isMobile)
                .then(
                    if (!isMobile) {
                        Modifier.padding(vertical = 8.dp, horizontal = 50.dp)
                    } else {
                        Modifier.padding(vertical = 8.dp)
                    }
                ).align(Alignment.CenterEnd)
            val txtModifier = Modifier.padding(horizontal = 30.dp)

            if (!isMobile) {
                CustomButton(
                    textModifier = txtModifier,
                    text = LanguageManager.currentStrings.previous,
                    onClick = { mainQuoteViewModel.onBackPressed() },
                    enabled = mainQuoteViewModel.currentStep > 1,
                    modifier = Modifier.align(Alignment.CenterStart)
                        .padding(vertical = 8.dp, horizontal = 50.dp)
                )

                if (isKioskDevice) {
                    CustomButton(
                        bgColor = Color.Transparent,
                        textColor = AppColors.myTextColor,
                        textModifier = txtModifier,
                        text = LanguageManager.currentStrings.logout,
                        onClick = { logOutDialog = true },
                        modifier = Modifier.align(Alignment.Center)
                            .padding(vertical = 8.dp, horizontal = 50.dp)
                    )
                }
            }

            // Next Button
            CustomButton(
                textModifier = txtModifier,
                enabled = reviewInsuranceViewModel.isGetPaymentOtpButtonEnabled(
                    reviewInsuranceViewModel.billingDetailsUIData
                ),
                onClick = { reviewInsuranceViewModel.sendPaymentOTP() },
                modifier = modifier,
                text = LanguageManager.currentStrings.next
            )

        }
    }

}


@Composable
private fun PaymentSection(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {

    var selectedOption by remember { mutableStateOf(InsuranceTypeCodeModel()) }

    CustomFlowLayout(
        horizontalArrangement = Arrangement.spacedBy(if (isMobile) 0.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (isMobile) 0.dp else 10.dp)
    ) {
        dropDownValues.paymentMethodsList.insuranceTypeCodeModels.forEach {

            val isComprehensive = reviewInsuranceViewModel.selectedQuote.insuranceType == CoverageType.COMPREHENSIVE
            val isVisa = it.description.en.uppercase() == PaymentMethods.VISA.toString()
            val isVisaNotAllowed = isComprehensive && isVisa // fahad ask me to remove visa in case of comp coz it takes more percentage from us


            if (isVisaNotAllowed) {
                println("VISA not allowed for comprehensive")
            } else {
                if (it.description.en == reviewInsuranceViewModel.billingDetailsUIData.cardType) {
                    selectedOption = it
                }

                CustomRadioButton(
                    modifier = Modifier,
                    text = getTitle(it),
                    icon = getPaymentIcon(it),
                    isSelected = selectedOption == it
                ) {
                    reviewInsuranceViewModel.billingDetailsUIData =
                        reviewInsuranceViewModel.billingDetailsUIData.copy(
                            cardType = it.description.en
                        )
                    selectedOption = it
                }
                Spacer(modifier = Modifier.height(spaceBwFields))
            }
        }
    }


}

fun getPaymentIcon(it: InsuranceTypeCodeModel): DrawableResource {
    return when (it.description.en.uppercase()) {
        PaymentMethods.SADAD.toString() -> Res.drawable.ic_sadad_icon
        PaymentMethods.VISA.toString() -> Res.drawable.ic_visa
        PaymentMethods.MASTER.toString() -> Res.drawable.ic_mastercard
        else -> Res.drawable.ic_mada
    }
}


@Composable
fun CustomRadioButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: DrawableResource,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .border(
                shape = RoundedCornerShape(10.dp),
                width = 2.dp,
                color = if (isSelected) AppColors.AppColor else Color.LightGray.copy(alpha = 0.2f)
            )
            /*.background(
                color = if (isSelected) AppColors.AppColor else Color.LightGray.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            )*/
            .clickable { onClick() }
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Radio Button
        RadioButton(
            selected = isSelected,
            onClick = { onClick() }, colors = RadioButtonColors(
                selectedColor = AppColors.AppColor,
                unselectedColor = Color.Gray,
                disabledSelectedColor = Color.Gray,
                disabledUnselectedColor = Color.Gray
            )
        )

        // Text
        Text(
            text = text,
            fontSize = if (isMobile) 12.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier
                .then(
                    other = if (isMobile) Modifier.weight(1f)
                    else Modifier
                )
                .padding(start = 8.dp, end = 8.dp),
            textAlign = TextAlign.Start
        )

        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(if (isMobile) 70.dp else 90.dp).padding(5.dp)
        )
    }
}

@Composable
fun TermsAndConditionsCompose(reviewInsuranceViewModel: ReviewInsurancePolicyViewModel) {

    Row(
        modifier = Modifier.fillMaxWidth().clickable {
            reviewInsuranceViewModel.billingDetailsUIData =
                reviewInsuranceViewModel.billingDetailsUIData.copy(
                    termsAndConditionsAccepted = !reviewInsuranceViewModel.billingDetailsUIData.termsAndConditionsAccepted
                )
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = reviewInsuranceViewModel.billingDetailsUIData.termsAndConditionsAccepted,
            onCheckedChange = {
                reviewInsuranceViewModel.billingDetailsUIData =
                    reviewInsuranceViewModel.billingDetailsUIData.copy(
                        termsAndConditionsAccepted = !reviewInsuranceViewModel.billingDetailsUIData.termsAndConditionsAccepted
                    )
            },
            colors = AppConstants.getCheckBoxColors()
        )

        Text(
            text = LanguageManager.currentStrings.iAcceptAllOfTheBelow,
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(start = 8.dp),
            textAlign = TextAlign.Start
        )
    }

    Column(modifier = Modifier.padding(horizontal = 10.dp)) {
        TermsText(text = LanguageManager.currentStrings.iHaveReadAndAcceptAllTheDetailsWrittenInQuotePageAndThisPage)
        Spacer(modifier = Modifier.height(spaceBwFields))
        //TermsTextWithCurrency(text = LanguageManager.currentStrings.iAgreeThatTheEstimatedValueForThisVehicleIs, amount =  quoteViewModel.selectedVehicle.vehicleValue.toString())
        AgreementText(
            title = LanguageManager.currentStrings.iAgreeThatTheEstimatedValueForThisVehicleIs,
            amount = reviewInsuranceViewModel.selectedVehicle.vehicleValue.toString()
        )
        Spacer(modifier = Modifier.height(spaceBwFields))
        TermsText(text = LanguageManager.currentStrings.iAcceptTheTermsAndConditionsAndTheInsuranceCompanysTermsAndConditions)
    }
}

@Composable
fun AgreementText(
    title: String,
    amount: String
) {
    val textBefore = title
    val amount = amount
    val textAfter = "."

    Text(
        modifier = Modifier
            .padding(start = 8.dp),
        text = buildAnnotatedString {
            append(textBefore)
            appendInlineContent("riyalIcon", "[SAR]")
            append(amount)
            append(textAfter)
        },
        inlineContent = mapOf(
            "riyalIcon" to InlineTextContent(
                Placeholder(
                    width = 20.sp,
                    height = 20.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Icon(
                    painter = painterResource(resource = Res.drawable.riyal_symbol),
                    contentDescription = "Riyal Symbol",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp).padding(5.dp)
                )
            }
        ),
        fontSize = 12.sp,
        color = Color.Black,
        textAlign = TextAlign.Start,
        lineHeight = 20.sp
    )
}

@Composable
fun TermsText(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        //  fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier
            .padding(start = 8.dp),
        textAlign = TextAlign.Start
    )
}