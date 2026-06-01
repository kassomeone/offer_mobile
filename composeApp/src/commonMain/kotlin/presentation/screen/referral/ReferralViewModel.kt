package presentation.screen.referral

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dropDownValues
import hideLoading
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import models.SequenceResponse
import network.Ktor
import network.getPolicyholderListByUser
import network.handleApiCall
import network.sendReferralVerificationCodeSMS
import presentation.components.UiState
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem
import presentation.screen.quotes_screen.BottomSheetCaller
import showLoading
import utils.Utils.isValidNationalId
import utils.Utils.isValidSequenceNumber

class ReferralViewModel : ScreenModel {

    var policyHolderUiData by mutableStateOf(ReferralUiData())
    var datePickerSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var sequenceResponse = mutableListOf<SequenceResponse>()
    var isSheetVisible by mutableStateOf(false)  // State for dropdown menu
    var selectedSheet by mutableStateOf(BottomSheetCaller.MONTH)

    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState
    var policyHoldersList: MutableList<PolicyHolderResponseItem> = mutableListOf()

    init {
        getPolicyholderListByUser()
    }

    private fun getPolicyholderListByUser() {

        screenModelScope.launch {
            handleApiCall(
                handleErrorLocally = true,
                request = { Ktor.client.get(getPolicyholderListByUser) },
                onSuccess = { response ->
                    policyHoldersList = json.decodeFromString(
                        ListSerializer(PolicyHolderResponseItem.serializer()),
                        response.bodyAsText()
                    ).toMutableList()
                },
                onError = {
                    policyHoldersList = arrayListOf()
                    print(it.bodyAsText())
                }
            )
        }
    }

    fun onNationalIdChange(nationalId: String) {
        policyHolderUiData = policyHolderUiData.copy(
            nationalId = nationalId,
            nationalIDError = nationalId.isValidNationalId()
        )

        //checkButtonEnabled(InsuranceType.CUSTOM_CARD)

        handleNationalIdChange(nationalId)
    }

    fun onSeqNoChange(seq: String) {
        policyHolderUiData =
            policyHolderUiData.copy(
                sequenceNumber = seq,
                sequenceNumberError = seq.isValidSequenceNumber()
            )

        /*checkButtonEnabled(
            InsuranceType.INSURE_YOUR_VEHICLE
        )*/
    }

    fun sendVerificationCode(mobile: String, nationalId: String) {
        screenModelScope.launch {

            showLoading()
            handleApiCall(
                request = {
                    Ktor.client.get(sendReferralVerificationCodeSMS) {
                        setBody(
                            mapOf(
                                "mobile" to mobile,
                                "nationalId" to nationalId
                            )
                        )
                    }
                },
                onSuccess = {

                },
                finally = {
                    hideLoading()
                }
            )
        }
    }

    fun handleNationalIdChange(it: String) {

        var shouldReset = false

        if (it.startsWith("1")) {
            if (!policyHolderUiData.isArabicMonths) {
                shouldReset = true
            }
        } else {
            if (policyHolderUiData.isArabicMonths) {
                shouldReset = true
            }
        }

        if (shouldReset) {
            policyHolderUiData =
                policyHolderUiData.copy(
                    dobMonth = if (policyHolderUiData.nationalId.startsWith(
                            "1"
                        )
                    ) {
                        dropDownValues.monthsArabic.insuranceTypeCodeModels[0]
                    } else {
                        dropDownValues.monthsEnglish.insuranceTypeCodeModels[0]
                    },
                    isArabicMonths = policyHolderUiData.nationalId.startsWith("1"),
                    dobYear = if (policyHolderUiData.nationalId.startsWith("1"))
                        dropDownValues.arabicYears.insuranceTypeCodeModels[0]
                    else dropDownValues.englishYears.insuranceTypeCodeModels[0]
                )
        }
    }

}