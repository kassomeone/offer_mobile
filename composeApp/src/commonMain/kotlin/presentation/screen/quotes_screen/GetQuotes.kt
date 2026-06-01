package presentation.screen.quotes_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.internal.BackHandler
import dropDownValues
import isKioskDevice
import logOutDialog
import models.enums.InsuranceType
import presentation.components.CustomButton
import presentation.components.CustomScaffold
import presentation.components.verticalColumnScrollbar
import presentation.screen.login.LoginScreen
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.client_info_form.IqamaFormScreen
import presentation.screen.quotes_screen.driver_list.DriversScreen
import presentation.screen.quotes_screen.payment_form.PaymentForm
import presentation.screen.quotes_screen.quotes_list.CompanyDetailsDialog
import presentation.screen.quotes_screen.quotes_list.QuoteScreen
import presentation.screen.quotes_screen.quotes_list.getNewQuotes
import presentation.screen.quotes_screen.vehicles.VehicleDetailsForm
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.LogInManager
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.launch
import utils.language.language_manager.LanguageManager


lateinit var mainQuoteViewModel: QuotesViewModel

enum class BottomSheetCaller {
    MONTH, YEAR, PURPOSE, MANUFACTURING_YEAR, VEHICLE_MAKE, VEHICLE_MODEL , INSURANCE_TYPE
}

val spaceBwFields = 10.dp

data class GetQuotes(
    private val selectedTab: InsuranceType? = null,
    var currentStep: Int = 1,
    val refNo: String? = ""
) : Screen {

    @OptIn(InternalVoyagerApi::class)
    @Composable
    override fun Content() {

        val snackBarHostState = remember { SnackbarHostState() }

        BackHandler(enabled = true) {
            mainQuoteViewModel.onBackPressed()
        }

        mainQuoteViewModel = koinScreenModel<QuotesViewModel>()
        //mainQuoteViewModel = remember{ QuotesViewModel() }

        LaunchedEffect(Unit){
            selectedTab?.let {
                mainQuoteViewModel.selectedInsuranceType.value = selectedTab
                if (selectedTab == InsuranceType.CUSTOM_CARD){
                    mainQuoteViewModel.vehiclesViewModel.getVehicleBrands()
                }
            }
        }

        if (currentStep == 4) {
            currentStep = -1
            mainQuoteViewModel.showPolicyHolderByRefNo(refNo= refNo.toString())
        }


        CustomScaffold(
            title = LanguageManager.currentStrings.getQuotes,
            onBackPressed = { mainQuoteViewModel.onBackPressed() },
            snackBarHostState = snackBarHostState,
            content = { padding ->

                val horizontalPadding = if (isMobile) 10.dp else 50.dp
                Column(
                    modifier = Modifier.fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(
                            start = 5.dp, end = 5.dp,
                            bottom = padding.calculateBottomPadding(),
                            top = padding.calculateTopPadding()
                        )
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                ) {
                    val scrollState = rememberScrollState()


                    Column( // for scrollbars to show on most right side
                        Modifier
                            .verticalColumnScrollbar(scrollState)
                            .verticalScroll(scrollState)
                            .padding(horizontal = horizontalPadding)
                            .weight(1f)
                    ) {
                        val space = if (isMobile) 10.dp else 20.dp
                        Spacer(modifier = Modifier.height(space))

                        StepIndicator(mainQuoteViewModel.currentStep)

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (!isMobile) {
                                Spacer(modifier = Modifier.height(20.dp))
                            }

                            GetQuoteForm(mainQuoteViewModel)
                        }
                    }


                    if (mainQuoteViewModel.currentStep <= 4 || !mainQuoteViewModel.reviewInsurancePolicyViewModel.userDataValidate) {
                        FooterSection(horizontalPadding)
                    }
                }
            }
        )

        CreatePolicyHolderBottomSheets(clientFormViewModel = mainQuoteViewModel.clientFormViewModel)
        if (mainQuoteViewModel.companyDetails) {

            val selectedQuote = mainQuoteViewModel.quotesListViewModel.selectedQuote

            CompanyDetailsDialog(
                quote = selectedQuote,
                onDismiss = {
                    mainQuoteViewModel.companyDetails = false
                })
        }

        selectedTab?.let { mainQuoteViewModel.isButtonEnabled(insuranceType = it) }
    }

    @Composable
    fun FooterSection(horizontalPadding: Dp) {
        Column(
            Modifier.fillMaxWidth()
                .padding(
                    horizontal = horizontalPadding
                )
        ) {

            if (mainQuoteViewModel.currentStep <= 3) {
                var message = LanguageManager.currentStrings.byClickingNext

                if (mainQuoteViewModel.currentStep <= 2) {
                    message =
                        LanguageManager.currentStrings.byClickingNextIAuthorize
                }
                val textAlign = if (isMobile) TextAlign.Start else TextAlign.Center
                val textSize = if (isMobile) 12.sp else 20.sp

                /*val vehicle = policyHolderData.data?.vehicle
                vehicle?.let {
                    if (mainQuoteViewModel.currentStep == 2 &&
                        it.vehicleMaker == null && it.vehicleModel == null) {

                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = LanguageManager.currentStrings.makeModelDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = textAlign,
                            fontSize = textSize
                        )

                        Spacer(Modifier.height(spaceBwFields))
                    }
                }*/


                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = textAlign,
                    fontSize = textSize
                )
            }


            Box(modifier = Modifier.fillMaxWidth()) {

                val modifier = Modifier.then(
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
                        modifier = Modifier.align(Alignment.CenterStart)
                            .padding(vertical = 8.dp, horizontal = 50.dp)
                    )

                    if (isKioskDevice){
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


                val isPaymentPage =
                    !mainQuoteViewModel.reviewInsurancePolicyViewModel.userDataValidate
                            && mainQuoteViewModel.currentStep > 4 && !isMobile

                if (mainQuoteViewModel.currentStep <= 3 || isPaymentPage) {
                    CustomButton(
                        textModifier = txtModifier,
                        text = if (isPaymentPage)
                            LanguageManager.currentStrings.proceedToPay
                        else LanguageManager.currentStrings.next,
                        onClick = {
                            if (LogInManager.loggedIn) {
                                handleCurrentStep()
                            } else {
                                if (!isKioskDevice)
                                    LoginScreen().launch()
                                else {
                                    mainQuoteViewModel.clientFormViewModel.sendOtpBasedOnUserStatus()
                                }
                            }
                        },
                        enabled = mainQuoteViewModel.buttonEnabled,
                        modifier = modifier.conditionalFillMaxWidth(isMobile)
                    )
                }
            }
        }
    }


    private fun handleCurrentStep() {

        when (mainQuoteViewModel.currentStep) {
            1 -> {
                mainQuoteViewModel.clientFormViewModel.createPolicyHolder()
            }

            2 -> {
                mainQuoteViewModel.vehiclesViewModel.updateVehicle()
            }

            3 -> {
                mainQuoteViewModel.quotesListViewModel.setLoading()
                mainQuoteViewModel.currentStep = 4
            }

            5 -> {
                mainQuoteViewModel.reviewInsurancePolicyViewModel
                    .validatePolicyholderDetailAndGetFinalPaymentReview(
                        refNo = policyHolderData.data?.referenceNo.toString(),
                        onSuccess = {
                            mainQuoteViewModel.reviewInsurancePolicyViewModel.userDataValidate =
                                true
                        }
                    )
            }

            else -> {
                mainQuoteViewModel.currentStep++
            }
        }

    }


}

@Composable
fun StepIndicator(progress: Int) {

    val currentLanguageString = LanguageManager.currentStrings

    val steps = listOf(
        currentLanguageString.policyHolder,
        currentLanguageString.vehicle,
        currentLanguageString.drivers,
        currentLanguageString.quotes,
        currentLanguageString.payment
    )

    val activeColor = AppColors.AppColor
    val inactiveColor = Color.LightGray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        steps.forEachIndexed { index, title ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Connector line (half for first & last)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                when (index) {
                                    0, steps.lastIndex -> 0.5f
                                    else -> 1f
                                }
                            )
                            .align(
                                when (index) {
                                    steps.lastIndex -> Alignment.CenterStart
                                    else -> Alignment.CenterEnd
                                }
                            )
                            .height(2.dp)
                            .background(
                                color = if (index < progress) activeColor else inactiveColor,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )

                    // Step circle
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(
                                width = 2.dp,
                                color = if (index < progress) activeColor else inactiveColor,
                                shape = CircleShape
                            )
                            .background(
                                if (index < progress) activeColor else inactiveColor,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontWeight = FontWeight.Bold,
                            color = if (index < progress) Color.White else Color.Black,
                            fontSize = 8.sp
                        )
                    }
                }

                Spacer(Modifier.height(5.dp))

                // Step title
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    fontSize = if (isMobile) {
                        if (index == 4) 8.sp else 9.sp
                    } else {
                        15.sp
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


@Composable
fun GetQuoteForm(quoteViewModel: QuotesViewModel) {

    val progress = quoteViewModel.currentStep

    when (progress) {
        1 -> { PolicyHolderCompose() }

        2 -> { VehicleDetailsForm(quoteViewModel.vehiclesViewModel) }

        3 -> {
            DriversScreen(
                driverListModel = quoteViewModel.driverListViewModel
            )
        }

        4 -> {
            val data = policyHolderData.data
            data?.let {
                QuoteScreen(
                    quoteViewModel.quotesListViewModel,
                    it.referenceNo
                )
            }
        }

        else -> {

            quoteViewModel.reviewInsurancePolicyViewModel.userDataValidate = false
            PaymentForm(
                quoteViewModel.reviewInsurancePolicyViewModel,
                quoteViewModel.quotesListViewModel.selectedQuote,
                quoteViewModel.quotesListViewModel.createInvoiceUiModel,
                quoteViewModel.quotesListViewModel.selectedProductIndex,
                quoteViewModel.quotesListViewModel.invoiceResponse,
                onAddressMissMatch = {
                    mainQuoteViewModel.currentStep--
                    getNewQuotes(quoteViewModel.quotesListViewModel)
                }
            )

        }
    }
}

@Composable
fun PolicyHolderCompose() {
    IqamaFormScreen(
        viewModel = mainQuoteViewModel.clientFormViewModel,
        selectedTab = mainQuoteViewModel.selectedInsuranceType.value
    )

    /*    when (selectedInsuranceType) {
            InsuranceType.INSURE_YOUR_VEHICLE -> {
                IqamaFormScreen(mainQuoteViewModel.clientFormViewModel)
            }

            InsuranceType.OWNER_TRANSFER -> {
                OwnerTransferFormScreen(mainQuoteViewModel.clientFormViewModel)
            }

            InsuranceType.CUSTOM_CARD -> {
                CustomerTransferFormScreen(mainQuoteViewModel.clientFormViewModel)
            }
        }*/
}

fun handleNationalIdChange(it: String) {
    if (::mainQuoteViewModel.isInitialized) {
        var shouldReset = false

        if (it.startsWith("1")) {
            if (!mainQuoteViewModel.clientFormViewModel.policyHolderUiData.isArabicMonths) {
                shouldReset = true
            }
        } else {
            if (mainQuoteViewModel.clientFormViewModel.policyHolderUiData.isArabicMonths) {
                shouldReset = true
            }
        }

        if (shouldReset) {
            mainQuoteViewModel.clientFormViewModel.policyHolderUiData =
                mainQuoteViewModel.clientFormViewModel.policyHolderUiData.copy(
                    dobMonth = if (mainQuoteViewModel.clientFormViewModel.policyHolderUiData.nationalId.startsWith(
                            "1"
                        )
                    ) {
                        dropDownValues.monthsArabic.insuranceTypeCodeModels[0]
                    } else {
                        dropDownValues.monthsEnglish.insuranceTypeCodeModels[0]
                    },
                    isArabicMonths = mainQuoteViewModel.clientFormViewModel.policyHolderUiData.nationalId.startsWith(
                        "1"
                    ),
                    dobYear = if (mainQuoteViewModel.clientFormViewModel.policyHolderUiData.nationalId.startsWith(
                            "1"
                        )
                    )
                        dropDownValues.arabicYears.insuranceTypeCodeModels[0]
                    else dropDownValues.englishYears.insuranceTypeCodeModels[0]
                )
        }
    }

}