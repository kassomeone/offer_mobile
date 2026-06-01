package presentation.screen.payment_status

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import models.PaymentPolicyStatusResponse
import network.Ktor
import network.downloadErpPdf
import network.downloadIssuedPolicy
import network.handleApiCall
import network.policyStatusEndPoint
import showError
import utils.AppConstants
import utils.Utils
import utils.Utils.fromJson
import utils.Utils.getNewToken
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds


class PaymentStatusViewModel(val checkOutId: String) : ScreenModel {

    var showDialog by mutableStateOf(false)

    // State variables
    var displayTitle by mutableStateOf(LanguageManager.currentStrings.error)
        private set
    var displayDescription by mutableStateOf(LanguageManager.currentStrings.paymentInProgressCheckingPaymentStatus)
        private set

    var downloadingPolicy by mutableStateOf(false)
    var downloadingReceipt by mutableStateOf(false)
    var paymentStatusCheckResponse by mutableStateOf(PaymentPolicyStatusResponse())

    var apiFinishedChecking by mutableStateOf(false)
    var feedBackSubmitted by mutableStateOf(false)

    // Performance optimizations
    private var paymentCheckJob: Job? = null
    private var retryCount = 0
    private val maxRetries = 100 // Prevent infinite loops

    init { checkPaymentStatus(checkOutId) }

    override fun onDispose() {
        super.onDispose()
        cleanup()
    }

    private fun cleanup() {
        paymentCheckJob?.cancel()
        feedBackSubmitted = false
        reset()
    }

    fun checkPaymentStatus(checkoutId: String) {
        if (checkoutId.isBlank()) {
            handleInvalidCheckOutId(true)
            return
        }

        paymentCheckJob?.cancel() // Cancel previous job if exists

        paymentCheckJob = screenModelScope.launch {
            try {
                val paymentId = extractPaymentId(checkoutId)
                println("paymentID while checking $paymentId")

                if (paymentId == null) {
                    handleInvalidCheckOutId()
                    return@launch
                }

                while (retryCount < maxRetries && !apiFinishedChecking) {
                    val success = fetchPaymentStatus(paymentId)
                    apiFinishedChecking = success

                    if (!success && retryCount < maxRetries - 1) {
                        delay(3.seconds)
                        retryCount++
                    } else {
                        break
                    }
                }

                if (retryCount >= maxRetries) {
                    displayTitle = LanguageManager.currentStrings.error
                    displayDescription = LanguageManager.currentStrings.apiTimeOut
                    apiFinishedChecking = true
                }

            } catch (e: Exception) {
                println(e.message)
            }
        }
    }

    private fun handleInvalidCheckOutId(isEmpty: Boolean = false) {
        displayTitle = LanguageManager.currentStrings.error
        displayDescription = if (isEmpty) LanguageManager.currentStrings.invalidCheckoutId
        else LanguageManager.currentStrings.invalidCheckoutIdFormate

        apiFinishedChecking = true
    }

    private suspend fun fetchPaymentStatus(paymentId: String): Boolean {
        return try {
            val response = Ktor.client.get(policyStatusEndPoint(paymentId))

            if (response.status.isSuccess()) {
                paymentStatusCheckResponse = response.fromJson()
                processPaymentResponse(paymentStatusCheckResponse)

                val paymentStatus = paymentStatusCheckResponse.paymentStatus
                val issuePolicyStatus = paymentStatusCheckResponse.issuePolicyStatus

                if (paymentStatus.toString() == "FAILED") { return true }
                else paymentStatus.isDone() && issuePolicyStatus.isDone()

                // !purchaseStatus.isDone()

            } else {
                if (response.status.value == 401) {
                    getNewToken { fetchPaymentStatus(paymentId) }
                } else
                    AppConstants.onError(response)
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun processPaymentResponse(data: PaymentPolicyStatusResponse) {
        when (data.paymentStatus?.uppercase()) {
            "SUCCESS" -> {
                displayDescription =
                    LanguageManager.currentStrings.paymentReceivedHangTightWhileWeFinalizeYourPolicy

                if (data.issuePolicyStatus.equals("SUCCESS", true)) {
                    updatePaymentSuccess(LanguageManager.currentStrings.policyCreatedSuccessfully)
                } else if (data.issuePolicyStatus.equals("FAILED", true)) {
                    updatePurchaseFailed(LanguageManager.currentStrings.yourPolicyIsBeingGeneratedDes)
                }
            }

            "FAILED" -> {
                handlePaymentFailed(data)
            }
        }
    }

    private fun handlePaymentFailed(data: PaymentPolicyStatusResponse) {
        displayTitle = LanguageManager.currentStrings.oopsSorry
        displayDescription = data.message ?: LanguageManager.currentStrings.paymentFailed
        paymentCheckJob?.cancel()
    }


    private fun updatePaymentSuccess(message: String?) {
        displayTitle = LanguageManager.currentStrings.thankYou
        displayDescription = message ?: LanguageManager.currentStrings.policyCreatedSuccessfully
        paymentCheckJob?.cancel()
    }

    private fun updatePurchaseFailed(message: String) {
        displayTitle = LanguageManager.currentStrings.thankYou
        displayDescription = message
        paymentCheckJob?.cancel()
    }

    private fun extractPaymentId(checkoutId: String): String? {
        return checkoutId.substringAfter("PaymentID=").takeIf { it.isNotBlank() }
    }

    private fun reset() {
        displayDescription = LanguageManager.currentStrings.paymentInProgressCheckingPaymentStatus
        retryCount = 0
        paymentCheckJob = null
    }

    fun download(refNo: String) {
        screenModelScope.launch {
            try {
                downloadingPolicy = true
                handleApiCall(
                    request = { Ktor.client.get("$downloadIssuedPolicy${refNo}") },
                    onSuccess = { response ->
                        val bytes = response.body<ByteArray>()
                        Utils.saveFile(bytes, "Policy_${kotlin.time.Clock.System.now()}")
                    }
                )
            } catch (e: Exception) {
                showError(e.message.toString())
            } finally {
                downloadingPolicy = false
            }
        }
    }


    fun downloadErp(refNo: String) {
        screenModelScope.launch {
            try {
                downloadingReceipt = true

                handleApiCall(
                    request = { Ktor.client.get("$downloadErpPdf${refNo}") },
                    onSuccess = { response ->
                        val bytes = response.body<ByteArray>()
                        Utils.saveFile(bytes, "Policy_Receipt_${kotlin.time.Clock.System.now()}")
                    }
                )
            } catch (e: Exception) {
                showError(e.message.toString())
            } finally {
                downloadingReceipt = false
            }
        }
    }

    fun String?.isDone() = !this.isNullOrEmpty() && !this.equals("INPROGRESS", true)

}