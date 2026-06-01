package presentation.fragments.agent_settings

import kotlinx.serialization.Serializable

@Serializable
data class AgentSettingsModel(
    val accountClosed: Boolean? = false,
    val activation: Boolean? = false,
    val active: Boolean? = false,
    val agentClass: String? = "",
    val agentCommissionSettings: ArrayList<AgentCommissionSetting?> = arrayListOf(),
    val agentCompanyName: String? = "",
    val agentContract: String? = "",
    val approveByAgency: Boolean? = false,
    val approved: Boolean? = false,
    val autoProcessQuote: Boolean?= false,
    val companyUnifiedNo: String? = "",
    val createdDate: String? = "",
    val defaultAgent: Boolean? = false,
    val disableAbsherOtp: Boolean? = false,
    val disablePaymentOtp: Boolean? = false,
    val email: String?="",
    val erpId: String? = "",
    val iban: String? = "",
    val id: Int? = 0,
    val nationalId: String? = "",
    val ourEmployeeStatus: Boolean?=false,
    val phoneNumber: String? = "",
    val transactionPerDay: Int? = 0,
    val userId: Int? = 0
)