package presentation.screen.quotes_screen.quotes_list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import models.QuotesListResponse
import models.ResponseTPL
import models.body_models.CreateInvoiceBody
import models.ui_models.CreateInvoiceUiModel
import network.Ktor
import network.getPaymentReview
import network.getQuotesEndPoint
import network.getSelectedQuoteDetails
import network.handleApiCall
import network.saveSelectedQuote
import network.shareQuoteWithClient
import presentation.components.UiStates
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.InvoiceData
import presentation.screen.quotes_screen.models.PromoData
import presentation.screen.quotes_screen.models.SurplusResponse
import presentation.screen.quotes_screen.models.Vehicle
import showLoading
import showSuccessMessage
import utils.Utils.fromJson
import utils.Utils.getSelectedIds
import utils.Utils.getTotalPrice
import utils.language.language_manager.LanguageManager
import utils.language.languages.ArabicStrings
import utils.language.languages.EnglishStrings

enum class Tab(val titleEn: String, val titleAr: String) {
    ThirdParty(titleEn = EnglishStrings.thirdParty, titleAr = ArabicStrings.thirdParty),
    Comprehensive(titleEn = EnglishStrings.comprehensive, titleAr = ArabicStrings.comprehensive)
}

//const val TAG = "api call"

data class QuotesListUiState(val apiStatus: UiStates = UiStates.Loading)

class QuotesListViewModel(
    val moveNext: () -> Unit
) : ScreenModel {
    private var gettingQuotesJob: Job? = null
    var quotes by mutableStateOf(QuotesListResponse())
    var surplusResponse by mutableStateOf(SurplusResponse())

    private val _apiStates: MutableStateFlow<QuotesListUiState> =
        MutableStateFlow(QuotesListUiState())
    val quotesListApiStates: StateFlow<QuotesListUiState> = _apiStates

    var selectedTab by mutableStateOf(Tab.ThirdParty)
    var selectedQuote = ResponseTPL()
    var selectedProductIndex = 0

    var policyDetailsSheetVisible by mutableStateOf(false)  // State for dropdown menu
    val tabs = listOf(Tab.ThirdParty, Tab.Comprehensive)
    var uploadImageSheet by mutableStateOf(false)  // State for dropdown menu
    var shareQuoteDialogVisible by mutableStateOf(false)  // State for dropdown menu
    var compareList by mutableStateOf(false)  // State for dropdown menu
    var listOfAllCompanies by mutableStateOf(false)  // State for dropdown menu
    var createInvoiceUiModel by mutableStateOf(CreateInvoiceUiModel())

    var quotesListToCompare = mutableStateOf(mutableListOf<ResponseTPL>())
    var sharedQuotesData by mutableStateOf<SharedCodeResponse?>(null)

    //var changeReferenceNoApiCallInProgress = false

    var selectedVehicle: Vehicle? = null
    var policyHolderId: Int = 0
    lateinit var refNo: String

    var invoiceResponse by mutableStateOf(InvoiceData())
    var surplusApplied by mutableStateOf(true)
    var alreadyShowed by mutableStateOf(false)
    var promoCodeDialogVisible by mutableStateOf(false)

    //filter
    fun getFilterList() = mapOf(
        LanguageManager.currentStrings.bestValue to "",
        LanguageManager.currentStrings.lowPrice to "",
        LanguageManager.currentStrings.highPrice to "",
    )

    var selectedFilter by mutableStateOf(
        if (LanguageManager.isEnglishLanguage())
            EnglishStrings.bestValue to ""
        else
            ArabicStrings.bestValue to ""
    )


    override fun onDispose() {
        super.onDispose()
        gettingQuotesJob?.cancel()
        policyDetailsSheetVisible = false
        selectedTab = Tab.ThirdParty
        createInvoiceUiModel = CreateInvoiceUiModel()
        quotes = QuotesListResponse()
        selectedQuote = ResponseTPL()
        surplusResponse = SurplusResponse()
        surplusApplied = false
        promoCodeDialogVisible = false
        mainQuoteViewModel.promoCodeResponse = null
    }

    /*fun changeReferenceNoOnQuotation(referenceNo: String, policyHolderId: Int) {
        screenModelScope.launch {
            try {
                // showLoading()
                changeReferenceNoApiCallInProgress = true
                val response =
                    Ktor.client.get(getChangeReferenceNumEndPoint(referenceNo, policyHolderId))

                if (response.status.isSuccess()) {

                    val data = json.decodeFromString(
                        ChangeReferenceNoResponse.serializer(),
                        response.bodyAsText()
                    )
                    if (data.success) {
                        if (!data.code.equals("FIRST_ATTEMPT_UPDATED")) {
                            onReferenceNoChange(data.data?.policyHolder?.referenceNo!!)
                            refNo = data.data.policyHolder.referenceNo
                        }

                        getQuotesList(refNo, false)
                    } else {
                        showError(data.message)
                    }

                } else {
                    AppConstants.onError(response)
                    _apiStates.value = QuotesListUiState(apiStatus = UiStates.Error)
                }

            } catch (e: Exception) {
                println(TAG + " " + e.message)
                _apiStates.value = QuotesListUiState(apiStatus = UiStates.Error)
            } finally {
                hideLoading()
                changeReferenceNoApiCallInProgress = false
            }
        }
    }*/


    fun applyFilter(selectedFilter: Pair<String, String>) {
        // We update the quotes state by sorting the three main lists
        quotes = quotes.copy(
            responseTPL = sortCompanies(quotes.responseTPL, selectedFilter.first),
            responseComp = sortCompanies(quotes.responseComp, selectedFilter.first),
            responseTPLP = sortCompanies(quotes.responseTPLP, selectedFilter.first)
        )
    }

    fun sortCompanies(list: List<ResponseTPL?>, filter: String): List<ResponseTPL?> {
        return list.sortedWith { company1, company2 ->
            if (company1 == null || company2 == null) return@sortedWith 0

            // Get the specific product currently selected for each company
            val product1 = company1.products.getOrNull(company1.selectedProductIndex)
            val product2 = company2.products.getOrNull(company2.selectedProductIndex)

            when (filter) {
                LanguageManager.currentStrings.lowPrice -> {
                    val price1 = getTotalPrice(product1, surplusResponse.value?.surplusAmount)
                    val price2 = getTotalPrice(product2, surplusResponse.value?.surplusAmount)
                    price1.compareTo(price2)
                }

                LanguageManager.currentStrings.highPrice -> {
                    val price1 = getTotalPrice(product1, surplusResponse.value?.surplusAmount)
                    val price2 = getTotalPrice(product2, surplusResponse.value?.surplusAmount)
                    price2.compareTo(price1) // Descending
                }

                LanguageManager.currentStrings.bestValue -> {
                    // Best Value uses the score from the header
                    val score1 = company1.header.totalScore ?: 0.0
                    val score2 = company2.header.totalScore ?: 0.0
                    score2.compareTo(score1) // Higher score comes first
                }

                else -> 0
            }
        }
    }


    fun mergeNewResponse(newResponse: QuotesListResponse): QuotesListResponse {
        val responseTPL = newResponse.responseTPL
        val responseComp = newResponse.responseComp

        // Optional: Filter out duplicates by productId
        val newTPLProducts = responseTPL.filter { new ->
            quotes.responseTPL.none { existing -> existing?.header?.companyCode == new?.header?.companyCode }
        }

        // Optional: Filter out duplicates by productId
        val newCompProducts = responseComp.filter { new ->
            quotes.responseComp.none { existing -> existing?.header?.companyCode == new?.header?.companyCode }
        }

        return quotes.copy(
            completed = newResponse.completed,
            responseTPL = quotes.responseTPL + newTPLProducts,
            responseComp = quotes.responseComp + newCompProducts
        )
    }

    fun getSurplus(referenceNo: String) {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(network.getSurplus(referenceNo)) },
                onSuccess = {
                    val body = it.bodyAsText()
                    surplusResponse = if (body.isNotBlank()) {
                        val parsed = body.fromJson<SurplusResponse>()
                        val amount = parsed.value?.surplusAmount ?: 0.0

                        if (amount > 0) {
                            parsed
                        } else {
                            surplusApplied = false
                            SurplusResponse()
                        }
                    } else {
                        surplusApplied = false
                        SurplusResponse()
                    }
                }
            )
        }
    }

    @Serializable
    class PromoResponse(
        val message: String? = null,
        val success: Boolean? = null,
        val data: List<PromoData>? = null
    )

    fun getPromoCode(referenceNo: String) {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { network.getPromoCode(refNo = referenceNo) },
                onSuccess = {
                    val promoCode = it.fromJson<PromoResponse>()
                    mainQuoteViewModel.promoCodeResponse = if (promoCode.success == true) {
                        promoCode
                    } else {
                        null
                    }

                    promoCodeDialogVisible = mainQuoteViewModel.promoCodeResponse != null
                },
                onError = {
                    mainQuoteViewModel.promoCodeResponse = null
                    promoCodeDialogVisible = false
                }
            )
        }
    }

    fun getQuotesList(referenceNo: String, isRecursiveCall: Boolean = false) {
        gettingQuotesJob = screenModelScope.launch {

            if (!isRecursiveCall) {
                _apiStates.value = QuotesListUiState(apiStatus = UiStates.Loading)
            }

            handleApiCall(
                request = { Ktor.client.get(getQuotesEndPoint(referenceNo)) },
                onSuccess = { response ->
                    var newData = json.decodeFromString(
                        QuotesListResponse.serializer(),
                        response.bodyAsText()
                    )

                    newData = newData.addInsuranceTypes()

                    quotes = if (!isRecursiveCall) {
                        newData
                    } else {
                        mergeNewResponse(newData)
                    }

                    if (!newData.completed) {
                        delay(3000)
                        getQuotesList(referenceNo, true)
                    }

                    if (!isRecursiveCall)
                        _apiStates.value = QuotesListUiState(apiStatus = UiStates.Success)

                },
                onError = {
                    if (quotes.responseTPL.size + quotes.responseComp.size == 0) {
                        _apiStates.value = QuotesListUiState(apiStatus = UiStates.Error)
                    }
                },
                finally = {
                    hideLoading()
                }
            )
        }
    }

    fun saveSelectedQuoteAndGetPaymentReview(
        companyCode: String?,
        deductibleValue: Int?,
        insuranceTypeId: Int,
        surplusUsed: Boolean,
        onSuccess: () -> Unit
    ) {

        val createInvoiceModel = CreateInvoiceBody(
            surplusUsed = surplusUsed,
            companyCode = companyCode.toString(),
            deductibleValue = deductibleValue.toString(),
            insuranceTypeId = insuranceTypeId,
            quotationNo = selectedQuote.responseMetaData?.quotationNo ?: "0",
            referenceNo = policyHolderData.data?.referenceNo.toString(),
            selectedBenifitIds =
                selectedQuote.products[selectedProductIndex]?.benefits?.getSelectedIds()
                    ?: arrayListOf(),
        )

        screenModelScope.launch {

            showLoading()
            handleApiCall(
                request = { Ktor.client.post(saveSelectedQuote) { setBody(createInvoiceModel) } },
                onSuccess = {
                    getPaymentReview(
                        refNumber = refNo,
                        onSuccess = { invoiceData ->
                            invoiceResponse = invoiceData

                            hideLoading()
                            onSuccess()
                        }
                    )
                },
                onError = { hideLoading() }
            )
        }
    }

    fun getPaymentReview(
        refNumber: String,
        onSuccess: (invoiceData: InvoiceData) -> Unit
    ) {
        screenModelScope.launch {

            showLoading()
            handleApiCall(
                request = { Ktor.client.get("${getPaymentReview}$refNumber") },
                onSuccess = {
                    onSuccess(
                        json.decodeFromString(
                            InvoiceData.serializer(),
                            it.bodyAsText()
                        )
                    )
                    hideLoading()
                },
                onError = {
                    hideLoading()

                }
            )
        }
    }

    /*    fun QuotesListResponse.addInsuranceTypes(): QuotesListResponse {
            return this.copy(
                responseTPL = this.responseTPL.map { response ->
                    response?.copy(
                        insuranceType = CoverageType.THIRD_PARTY, // TPL
                        isExpended = mutableStateOf(false)
                    )

                },
                responseComp = this.responseComp.map { response ->
                    response?.copy(
                        insuranceType = CoverageType.COMPREHENSIVE, // COMP
                        isExpended = mutableStateOf(false)
                    )
                },
                responseTPLP = this.responseTPLP.map { response ->
                    response?.copy(
                        insuranceType = CoverageType.THIRD_PARTY_PLUS, // TPLP
                        isExpended = mutableStateOf(false)
                    )
                }
            )
        }*/

    fun QuotesListResponse.addInsuranceTypes(): QuotesListResponse {
        val updatedTPL = responseTPL.map { response ->
            response?.copy(
                insuranceType = CoverageType.THIRD_PARTY,
                isExpended = mutableStateOf(false)
            )
        }

        val updatedTPLP = responseTPLP.map { response ->
            response?.copy(
                insuranceType = CoverageType.THIRD_PARTY_PLUS,
                isExpended = mutableStateOf(false)
            )
        }

        val mergedtplTplp = (updatedTPL + updatedTPLP).filterNotNull()

        return this.copy(
            responseTPL = mergedtplTplp,
            responseComp = responseComp.map { response ->
                response?.copy(
                    insuranceType = CoverageType.COMPREHENSIVE,
                    isExpended = mutableStateOf(false)
                )
            },
            responseTPLP = mergedtplTplp
        )
    }


    fun shareLink(refNo: String) {
        screenModelScope.launch {
            handleApiCall(
                request = { Ktor.client.post(shareQuoteWithClient(refNo)) },
                onSuccess = { showSuccessMessage(LanguageManager.currentStrings.quotesSharedSuccessFully) },
                onError = { println(it) },
                onException = {}
            )
        }
    }

    @Serializable
    data class SharedCodeResponse(
        val companyCode: String = "",
        val deductibleValue: Int? = null,
        val insuranceTypeId: Int? = null,
        val referenceNo: String = "",
        val selectedBenifitIds: ArrayList<String> = arrayListOf(),
    )

    fun getSelectedQuoteDetail(refNo: String) {
        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(getSelectedQuoteDetails(refNo)) },
                onSuccess = {
                    sharedQuotesData = try {
                        json.decodeFromString(
                            SharedCodeResponse.serializer(),
                            it.bodyAsText()
                        )
                    } catch (_: Exception) {
                        null
                    }

                    println(it.bodyAsText())
                },
                onError = { println(it) },
                onException = {}
            )
        }
    }

    fun setLoading() {
        _apiStates.value = QuotesListUiState(apiStatus = UiStates.Loading)
    }
}

