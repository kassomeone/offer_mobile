package presentation.screen.referral

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import models.InsuranceTypeCodeModel

data class ReferralUiData(

    var customCard: String = "",
    var customCardError: String? = null,

    var dobMonth: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    var dobMonthError: String? = null,

    var isArabicMonths : Boolean = false,

    var dobYear: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    var dobYearError: String? = null,

    var insuranceEffectiveDate: String = formatDateWithOneDayForward(),
    var insuranceEffectiveDateError: String? = null,
    var insuranceType: String = "",

    var manufactureYear: InsuranceTypeCodeModel = InsuranceTypeCodeModel(),
    var manufactureYearError: String? = null,

    var nationalId: String = "",
    var nationalIDError: String? = null,

    var mobile: String = "",
    var mobileError: String? = null,

    var yourMobile: String = "",
    var yourMobileError: String? = null,

    var email: String = "",
    var emailError: String? = null,

    var iban: String = "",
    var ibanError: String? = null,

    var sellerNationalId: String = "",
    var sellerNationalIdError: String? = null,

    var sequenceNumber: String = "",
    var sequenceNumberError: String? = null,

    var cityId: Int? = null
)

fun formatDateWithOneDayForward(): String {
    val currentDate = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val nextDate = currentDate.plus(1, DateTimeUnit.DAY)
    val formattedDate = "${nextDate.year}-${nextDate.month.number.toString().padStart(2, '0')}-${nextDate.day.toString().padStart(2, '0')}"
    return formattedDate
}