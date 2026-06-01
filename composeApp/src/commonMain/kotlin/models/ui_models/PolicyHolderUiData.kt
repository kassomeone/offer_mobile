package models.ui_models

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import models.InsuranceTypeCodeModel
import kotlin.time.Clock

data class PolicyHolderUiData(

    var customCard: String = "",
    var customCardError: String? = null,

    var dobMonth: InsuranceTypeCodeModel? = null,
    var dobMonthError: String? = null,

    var isArabicMonths : Boolean = false,

    var dobYear: InsuranceTypeCodeModel? = null,
    var dobYearError: String? = null,

    var insuranceEffectiveDate: String = formatDateWithOneDayForward(),
    var insuranceEffectiveDateError: String? = null,
    var insuranceType: String = "",

    var manufactureYear: InsuranceTypeCodeModel? = null,
    var manufactureYearError: String? = null,

    var nationalId: String = "",
    var nationalIDError: String? = null,

    var selectedTab: String = "",

    var sellerNationalId: String = "",
    var sellerNationalIdError: String? = null,

    var sequenceNumber: String = "",
    var sequenceNumberError: String? = null,

    var iban: String? = "",

    var userId: Int = 0,

    var cityId: Int? = null,
    var selectedCity: String? = null
)

fun formatDateWithOneDayForward(): String {
    val currentDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val nextDate = currentDate.plus(1, DateTimeUnit.DAY)
    val formattedDate = "${nextDate.year}-${nextDate.month.number.toString().padStart(2, '0')}-${nextDate.day.toString().padStart(2, '0')}"
    return formattedDate
}