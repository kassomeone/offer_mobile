package presentation.screen.quotes_screen.payment_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import presentation.components.CustomButton
import presentation.components.CustomFlowLayout
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.spaceBwFields
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

@Composable
fun DetailsAndVoiceScreen(
    reviewInsuranceViewModel: ReviewInsurancePolicyViewModel,
    onVerified: () -> Unit,
    onAddressMissMatch: () -> Unit
) {

    val horizontalPadding = if (isMobile) 0.dp else 50.dp

    Column(
        modifier = Modifier.widthIn(max = 1000.dp).padding(horizontal = horizontalPadding)
            //.verticalScroll(rememberScrollState())
            //.imePadding(),
        ,verticalArrangement = Arrangement.Center,
        horizontalAlignment = CenterHorizontally
    ) {
        CustomFlowLayout(maxItemsInEachRow = if (isMobile) 1 else 2) {

            PolicyDetails(
                reviewInsuranceViewModel = reviewInsuranceViewModel,
                modifier = Modifier.weight(0.6f)
            )


            Column(Modifier.padding(2.dp).weight(0.4f)) {

                Invoice(
                    modifier = Modifier.fillMaxWidth(),
                    reviewInsuranceViewModel = reviewInsuranceViewModel
                )

                if (isMobile){
                    Spacer(modifier = Modifier.height(spaceBwFields))
                    CustomButton(
                        text = LanguageManager.currentStrings.proceedToPay,
                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                            .align(alignment = androidx.compose.ui.Alignment.End),
                        onClick = {
                            reviewInsuranceViewModel
                                .validatePolicyholderDetailAndGetFinalPaymentReview(
                                    refNo = policyHolderData.data?.referenceNo.toString(),
                                    onSuccess = onVerified
                                )
                        }
                    )
                }

            }
        }
    }



    if (reviewInsuranceViewModel.addressNotMatch) {
        AddressNotMatchDialog(
            onDismiss = {},
            onConfirm = {
                reviewInsuranceViewModel.addressNotMatch = false
                onAddressMissMatch()
            }
        )
    }

}