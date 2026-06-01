package presentation.screen.payment_status

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.annotation.InternalVoyagerApi
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.internal.BackHandler
import isKioskDevice
import kotlinx.coroutines.delay
import logOutDialog
import models.enums.PaymentMethods
import navigator
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.bottom_sheets.create_ticket_sheet.CreateTicket
import presentation.components.CustomButton
import presentation.components.CustomCard
import presentation.components.CustomFlowLayout
import presentation.components.CustomScaffold
import presentation.components.InActivityDetector
import presentation.components.InActivityDetector.setInactivityTimeout
import presentation.fragments.feed_back.FeedbackForm
import presentation.screen.ad_screen.AdvertisementScreen
import presentation.screen.home_screen.HomeScreen
import presentation.screen.home_screen.moveToInsuranceType
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.launch
import utils.Utils.openInWebView
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds

class PaymentStatusScreen(
    private val checkoutId: String = "",
    private val selectedPaymentMethod: PaymentMethods = PaymentMethods.VISA
) : Screen {

    @OptIn(InternalVoyagerApi::class)
    @Composable
    override fun Content() {
        val paymentScreenViewModel = remember { PaymentStatusViewModel(checkoutId) }

        println("selected payment method : $selectedPaymentMethod")

        BackHandler(true) {}

        PaymentScreenContent(
            selectedPaymentMethod = selectedPaymentMethod,
            paymentStatusViewModel = paymentScreenViewModel,
            apiFinishedChecking = paymentScreenViewModel.apiFinishedChecking,
            onNavigateHome = {
                if (isKioskDevice) AdvertisementScreen().launch(replaceAll = true)
                else HomeScreen().launch(replaceAll = true)
            }
        )

        if (paymentScreenViewModel.showDialog) {

            CreateTicket(
                onDismissRequest = {
                    paymentScreenViewModel.showDialog = false
                },
                onSubmit = { _, _, _, _ ->
                    paymentScreenViewModel.showDialog = false
                }
            )
        }

    }
}

@Composable
private fun PaymentScreenContent(
    paymentStatusViewModel: PaymentStatusViewModel,
    apiFinishedChecking: Boolean,
    onNavigateHome: () -> Unit,
    selectedPaymentMethod: PaymentMethods
) {

    LaunchedEffect(apiFinishedChecking) {
        if (apiFinishedChecking) setInactivityTimeout(10.seconds.inWholeMilliseconds)
        else setInactivityTimeout(AppConstants.OtpDialogTimeOut)
    }

    CustomScaffold(
        navigationIcon = /*if (selectedPaymentMethod == PAYMENT_METHOD.SADAD)
            Icons.AutoMirrored.Filled.KeyboardArrowLeft else*/ null,
        title = LanguageManager.currentStrings.payment,
        content = { paddingValues ->
            Column(
                modifier = Modifier.fillMaxSize().padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 15.dp,
                    end = 15.dp,
                    bottom = paddingValues.calculateBottomPadding()
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                    if (apiFinishedChecking) {
                        SuccessCard(
                            paymentStatusViewModel = paymentStatusViewModel,
                            onNavigateHome = onNavigateHome,
                            modifier = Modifier.matchParentSize()
                                .verticalScroll(rememberScrollState())
                                .imePadding()
                        )
                    } else {
                        if (selectedPaymentMethod == PaymentMethods.SADAD) {
                            SadadInvoiceScreen(
                                paymentId = paymentStatusViewModel.checkOutId,
                                amount = paymentStatusViewModel.paymentStatusCheckResponse.amount,
                                date = paymentStatusViewModel.paymentStatusCheckResponse.validUntil
                            )
                        } else {
                            LoadingState(
                                displayDescription = paymentStatusViewModel.displayDescription,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }
                }

                val modifier = Modifier.then(
                    if (!isMobile) {
                        Modifier.padding(vertical = 8.dp, horizontal = 50.dp)
                    } else {
                        Modifier.padding(vertical = 8.dp)
                    }
                )
                val txtModifier = Modifier.padding(horizontal = 30.dp)


                Box(modifier = modifier.fillMaxWidth()) {

                    /*if (!isMobile) {
                        CustomButton(
                            textModifier = txtModifier,
                            text = LanguageManager.currentStrings.previous,
                            onClick = { navigator.pop() },
                            modifier = Modifier.align(Alignment.CenterStart)
                                .padding(vertical = 8.dp, horizontal = 50.dp)
                        )
                    }*/

                    if (isKioskDevice) {
                        CustomButton(
                            bgColor = Color.Transparent,
                            textColor = AppColors.myTextColor,
                            textModifier = txtModifier,
                            text = LanguageManager.currentStrings.logout,
                            onClick = { logOutDialog = true },
                            modifier = Modifier.align(Alignment.CenterEnd)
                                .padding(vertical = 8.dp, horizontal = 50.dp)
                        )
                    }


                }

            }

        }
    )
}

@Preview
@Composable
private fun LoadingStatePreview() {
    LoadingState("Loading...")
}

@Composable
fun LoadingState(
    displayDescription: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = displayDescription,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomButton(
            onClick = {
                HomeScreen().launch(replaceAll = true)
            },
            text = LanguageManager.currentStrings.goToHome,
        )

    }
}

@Composable
fun GetContainer(
    modifier: Modifier = Modifier,
    isDesktop: Boolean,
    content: @Composable () -> Unit
) {
    if (isDesktop) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) { content() }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { content() }
    }
}
@Preview
@Composable
fun SuccessCardPreview() {
    SuccessCard(
        paymentStatusViewModel = PaymentStatusViewModel(""),
        onNavigateHome = {}
    )
}

@Composable
private fun SuccessCard(
    paymentStatusViewModel: PaymentStatusViewModel,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CustomCard(
            modifier = Modifier
                .background(Color.Transparent)
                .align(Alignment.Center),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            GetContainer(
                modifier = Modifier.background(AppColors.cardBackgroundColor)
                    .padding(24.dp),
                isDesktop = false
            ) {

                SuccessCardContent(
                    modifier = Modifier,
                    viewModel = paymentStatusViewModel,
                    continueClick = onNavigateHome,
                    downloadReceipt = {
                        if (!paymentStatusViewModel.downloadingReceipt) {
                            paymentStatusViewModel.paymentStatusCheckResponse.referenceNo?.let {
                                paymentStatusViewModel.downloadErp(it)
                            }
                        }
                    },
                    onCreateTicket = { paymentStatusViewModel.showDialog = true },
                    onClose = onNavigateHome,
                    onGetQuote = {
                        moveToInsuranceType()
                        navigator?.popUntil { it is HomeScreen }
                    },
                    downloadPolicy = {
                        if (!paymentStatusViewModel.downloadingPolicy) {
                            paymentStatusViewModel.paymentStatusCheckResponse.referenceNo?.let {
                                paymentStatusViewModel.download(it)
                            }
                        }
                    }
                )
                val paymentSuccess =
                    paymentStatusViewModel.paymentStatusCheckResponse.paymentStatus == "SUCCESS"

                if (paymentSuccess && !paymentStatusViewModel.feedBackSubmitted) {
                    paymentStatusViewModel.paymentStatusCheckResponse.referenceNo?.let {
                        FeedbackForm(
                            modifier = InActivityDetector.interactionModifier,
                            refNo = it
                        ) { paymentStatusViewModel.feedBackSubmitted = true }
                    }
                }
            }
        }
    }
}



@Composable
private fun SuccessCardContent(
    continueClick: () -> Unit,
    onGetQuote: () -> Unit,
    downloadReceipt: () -> Unit,
    downloadPolicy: () -> Unit,
    onCreateTicket: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PaymentStatusViewModel
) {

    Column(
        modifier = modifier
            .padding(all = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spaceBwFields)
    ) {

        var issuePolicyDelay by remember { mutableStateOf(true) }

        LaunchedEffect(Unit){
            delay(20.seconds)
            issuePolicyDelay = false
        }

        val paymentSuccess = viewModel.paymentStatusCheckResponse.paymentStatus == "SUCCESS"
        val issuePolicy = viewModel.paymentStatusCheckResponse.issuePolicyStatus == "SUCCESS"
        val iconColor = if (paymentSuccess) AppColors.ToastSuccess else Color.Red

        Box(
            modifier = Modifier
                .size(50.dp)
                .align(Alignment.CenterHorizontally)
                .background(iconColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (paymentSuccess) Icons.Default.Check else Icons.Default.Close,
                contentDescription = "Success",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = viewModel.displayTitle,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        // Description
        Text(
            text = viewModel.displayDescription,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        CustomFlowLayout {

            CustomButton(
                onClick = onGetQuote,
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                text = LanguageManager.currentStrings.getAnotherGuote
            )

            if (!paymentSuccess) {
                CustomButton(
                    onClick = onCreateTicket,
                    modifier = Modifier.conditionalFillMaxWidth(isMobile),
                    text = LanguageManager.currentStrings.createTicket
                )
            } else {
                if (!isKioskDevice && issuePolicy) {

                    CustomButton(
                        loading = viewModel.downloadingPolicy,
                        onClick = downloadPolicy,
                        modifier = Modifier.conditionalFillMaxWidth(isMobile),
                        text = LanguageManager.currentStrings.downloadIssuePolicy
                    )

                    CustomButton(
                        loading = issuePolicyDelay || viewModel.downloadingReceipt,
                        onClick = downloadReceipt,
                        modifier = Modifier.conditionalFillMaxWidth(isMobile),
                        text = LanguageManager.currentStrings.downloadReceipt
                    )

                }
            }

            CustomButton(
                onClick = if (isKioskDevice) onClose else continueClick,
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                text = if (isKioskDevice)
                    LanguageManager.currentStrings.close
                else
                    LanguageManager.currentStrings.continue_
            )
        }

        if (!isKioskDevice) {
            Text(
                modifier = Modifier.clickable {
                    AppConstants.CONTACT_US.openInWebView(
                        title = LanguageManager.currentStrings.contactUs
                    )
                },
                text = LanguageManager.currentStrings.contactUs,
                color = AppColors.AppColor,
                style = TextStyle(
                    color = AppColors.AppColor,
                    fontWeight = FontWeight.Normal,
                    textDecoration = TextDecoration.Underline
                )
            )
        }
    }
}

@Composable
private fun ErrorCardContent(
    iconColor: Color,
    title: String,
    message: String,
    onGetQuote: () -> Unit,
    onClose: () -> Unit,
    onCreateTicket: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spaceBwFields)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(iconColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Error",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        // Description
        Text(
            text = message,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))


        CustomFlowLayout {
            CustomButton(
                onClick = onGetQuote,
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                text = LanguageManager.currentStrings.getAnotherGuote
            )

            CustomButton(
                onClick = onCreateTicket,
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                text = LanguageManager.currentStrings.createTicket
            )

            CustomButton(
                onClick = onClose,
                modifier = Modifier.conditionalFillMaxWidth(isMobile),
                text = LanguageManager.currentStrings.close
            )
        }

    }
}