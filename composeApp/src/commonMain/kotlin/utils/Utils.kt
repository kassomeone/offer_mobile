package utils

import SharedHelper
import androidx.annotation.IntRange
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import currency
import currentDeviceInfo
import dropDownValues
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.compressImage
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.write
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.utils.io.core.String
import isKioskDevice
import json
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import models.Benefit
import models.ErrorResponse
import models.GeneralResponse
import models.InsuranceTypeCodeModel
import models.LoggedUser
import models.Product
import models.ProductsResponse
import models.ui_models.AddLicenseUiData
import navigator
import network.getRefreshToken
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.eye
import offer.composeapp.generated.resources.eye_slash_fill
import offer.composeapp.generated.resources.riyal_symbol
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import presentation.BioMatricAuth.FingerprintAuth
import presentation.screen.WebViewScreen
import presentation.screen.bioMatricAuth.BioMatricAuth
import presentation.screen.login.LoginScreen
import presentation.screen.quotes_screen.models.PromoData
import presentation.screen.quotes_screen.models.Vehicle
import presentation.screen.signup_screen.RegistrationScreen
import showSuccessMessage
import uriHandler
import utils.LogInManager.saveUser
import utils.language.language_manager.LanguageManager
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.round
import kotlin.random.Random


object Utils {

    fun String.parseDateTime(): Pair<String, String>? {
        return try {
            val parts = this.split("T")
            if (parts.size != 2) return Pair(this, "")

            val date = parts[0]
            val timeWithMs = parts[1]
            val time = if (timeWithMs.contains(".")) timeWithMs.substringBefore(".") else timeWithMs

            val timeComponents = time.split(":")
            if (timeComponents.size != 3) return Pair(this, "")

            val hour = timeComponents[0].toInt()
            val minute = timeComponents[1]
            val second = timeComponents[2]

            val (hour12, amPm) = convertTo12Hour(hour)

            Pair(date, "${hour12.toString().padStart(2, '0')}:$minute:$second $amPm")
        } catch (_: Exception) {
            null
        }
    }

    fun Screen.launch(replaceCurrent: Boolean = false, replaceAll: Boolean = false) {
        navigate(this, replaceAll, replaceCurrent)
    }

    fun navigate(
        screen: Screen,
        replaceAll: Boolean = false,
        replaceCurrent: Boolean = false,
    ) {

        navigator?.let { navigator ->
            if (replaceAll) {
                navigator.replaceAll(screen)
            } else if (replaceCurrent) {
                navigator.replace(screen)
            } else
                navigator.push(screen)
        }

    }

    fun Modifier.conditionalFillMaxWidth(isMobile: Boolean): Modifier {
        return this.then(
            if (isMobile) Modifier.fillMaxWidth() else Modifier
        )
    }

    fun getList(driverLicenses: ArrayList<AddLicenseUiData>): ArrayList<String> {
        return ArrayList(
            driverLicenses.map {
                if (LanguageManager.isArabicLanguage()) {
                    it.licenseCountryCode.description.ar
                } else
                    it.licenseCountryCode.description.en
            }
        )
    }

    fun changeLanguage(selectedOption: Int) {
        val selectedLanguage = if (selectedOption == 1) {
            AppConstants.LANGUAGE.ARABIC
        } else
            AppConstants.LANGUAGE.ENGLISH

        SharedHelper.put(
            AppConstants.SharedPreferenceKeys.LANGUAGE,
            selectedLanguage
        )
        LanguageManager.switchLanguage(selectedLanguage)
    }

    fun isRefreshTokenValid(refreshToken: String?): Boolean {
        if (refreshToken.isNullOrEmpty()) return false

        return try {
            // JWT format: header.payload.signature
            val parts = refreshToken.split(".")
            if (parts.size != 3) return false

            // Decode payload (second part)
            val payload = parts[1]
            val jsonString = base64Decode(payload)
            val json = Json.parseToJsonElement(jsonString).jsonObject

            // Check expiration
            val exp = json["exp"]?.jsonPrimitive?.long
            val currentTime = kotlin.time.Clock.System.now().toEpochMilliseconds() / 1000

            exp != null && exp > currentTime
        } catch (_: Exception) {
            false
        }
    }

    fun isBioMatricAvailable(): Boolean {
        val fingerprintAuth = FingerprintAuth()
        return fingerprintAuth.isFingerprintAvailable()
    }

    fun isBioMatricEnabled(): Boolean {
        return SharedHelper.getBool(
            key = AppConstants.SharedPreferenceKeys.BIOMETRIC_LOGIN_ENABLED,
            default = false
        )
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun base64Decode(input: String): String {
        // Add padding if needed
        var base64 = input.replace('-', '+').replace('_', '/')
        when (base64.length % 4) {
            2 -> base64 += "=="
            3 -> base64 += "="
        }
        return String(Base64.decode(base64))
    }

    fun handleLoginSuccess(loggedUser: LoggedUser) {
        loggedUser.saveUser()
        LogInManager.setLoggedInValue(true)
        LogInManager.setUserRole()
        //if (loggedUser.user?.changePassword != true) navigator.pop()
    }

    fun String.parseDateTimeTicketList(): Pair<String, String>? {
        return try {
            val parts = this.split("T")
            if (parts.size != 2) return Pair(this, "")

            val date = parts[0]
            val timeWithOffset = parts[1]

            // Extract time part (before the + or - offset)
            val timePart = if (timeWithOffset.contains("+")) {
                timeWithOffset.substringBefore("+")
            } else if (timeWithOffset.contains("-")) {
                timeWithOffset.substringBefore("-")
            } else {
                timeWithOffset
            }

            // Remove milliseconds if present
            val time = if (timePart.contains(".")) timePart.substringBefore(".") else timePart

            val timeComponents = time.split(":")
            if (timeComponents.size != 3) return null

            val utcHour = timeComponents[0].toInt()
            val minute = timeComponents[1]
            val second = timeComponents[2]

            // Convert UTC to Saudi Arabia time (UTC+3)
            val saudiHour = (utcHour + 3) % 24

            val (hour12, amPm) = convertTo12Hour(saudiHour)

            Pair(date, "${hour12.toString().padStart(2, '0')}:$minute:$second $amPm")

        } catch (_: Exception) {
            null
        }
    }

    private fun convertTo12Hour(hour24: Int): Pair<Int, String> {
        return when {
            hour24 == 0 -> Pair(12, "AM") // 00:00 -> 12:00 AM
            hour24 < 12 -> Pair(hour24, "AM") // 01-11 -> 1-11 AM
            hour24 == 12 -> Pair(12, "PM") // 12:00 -> 12:00 PM
            else -> Pair(hour24 - 12, "PM") // 13-23 -> 1-11 PM
        }
    }

    fun String.verifyCustomCard(): String? {

        val customCardError = if (this.isEmpty()) {
            LanguageManager.currentStrings.fieldIsRequired
        } else if (this.length < 9) {
            LanguageManager.currentStrings.invalidCustomCard
        } else {
            null
        }

        return customCardError
    }

    fun String.getMonthFromMonthNumber(dobMonth: Int?): InsuranceTypeCodeModel? {
        var months = dropDownValues.monthsEnglish.insuranceTypeCodeModels
        if (this.startsWith("1")) {
            months = dropDownValues.monthsArabic.insuranceTypeCodeModels
        }

        return months.find { it.code == dobMonth } /*?: months.first()*/
    }

    fun String.getYearFromYearNumber(dobYear: String): InsuranceTypeCodeModel? {
        var years = dropDownValues.englishYears.insuranceTypeCodeModels
        if (this.startsWith("1")) {
            years = dropDownValues.arabicYears.insuranceTypeCodeModels
        }
        return years.find { it.description.en == dobYear } /*?: years.first()*/
    }

    fun getManufactureYearFromYearNumber(dobYear: String?): InsuranceTypeCodeModel? {
        val years = dropDownValues.manufactureYear.insuranceTypeCodeModels
        return years.find { it.description.en == dobYear }
    }

    fun getInsuranceTypeValue(
        codeId: Int?,
        insuranceTypeCodeModels: List<InsuranceTypeCodeModel>
    ): InsuranceTypeCodeModel {
        return insuranceTypeCodeModels.find { it.code == codeId } ?: insuranceTypeCodeModels.first()
    }

    fun String.isValidSequenceNumber(): String? {
        val sequenceNumberError = if (this.isEmpty()) {
            LanguageManager.currentStrings.sequenceNumberIsRequired
        } else if (this.length < 8) {
            LanguageManager.currentStrings.invalidSequenceNumber
        } else {
            null
        }
        return sequenceNumberError
    }

    fun withMaxLength(
        maxLength: Int = 10,
        isNationalId: Boolean = false,
        onValueChange: (String) -> Unit
    ): (String) -> Unit {

        var previousValue = ""

        return { newValue ->

            run {

                val isDeleting = newValue.length < previousValue.length

                // Always allow deletion
                if (isDeleting) {
                    previousValue = newValue
                    onValueChange(newValue)
                    return@run
                }

                // Max length check
                if (newValue.length > maxLength) return@run

                if (isNationalId) {
                    // Validate first digit only when typing
                    if (newValue.length == 1 &&
                        newValue.first() !in listOf('1', '2', '7')
                    ) {
                        return@run
                    }
                }

                previousValue = newValue
                onValueChange(newValue)
            }
        }
    }


    fun String.isValidMobile(): String? {

        return when {
            this.isBlank() -> LanguageManager.currentStrings.mobileNumberIsRequired
            !Regex("^(05\\d{8}|5\\d{8})$").matches(this) -> {
                if (!this.startsWith("05") && !this.startsWith("5")) {
                    LanguageManager.currentStrings.mobileNumberShouldStartWith05Or5
                } else {
                    LanguageManager.currentStrings.invalidMobileNumber
                }
            }

            else -> null
        }

        /*return if (this.isBlank()) {
            LanguageManager.currentStrings.mobileNumberIsRequired
        } else if (this.length !in 9..10) {
            LanguageManager.currentStrings.invalidMobileNumber
        } else if (this.startsWith("05") || this.startsWith("5")) {
            null
        } else LanguageManager.currentStrings.mobileNumberShouldStartWith05Or5*/
    }

    fun String.isMainDriver(policyHolderId: String?): Boolean {
        return policyHolderId == this
    }

    fun getFormatedAmount(input: Any): String {
        val text = input.toString()
        // Start by filtering out unwanted characters like commas and multiple decimals
        val filteredChars = text.filterIndexed { index, c ->
            c in "0123456789" ||                      // Take all digits
                    (c == '.' && text.indexOf('.') == index)  // Take only the first decimal
        }
        // Now we need to remove extra digits from the input
        return if (filteredChars.contains('.')) {
            val beforeDecimal = filteredChars.substringBefore('.')
            val afterDecimal = filteredChars.substringAfter('.')
            beforeDecimal + "." + afterDecimal.take(2) + " " + currency    // If decimal is present, take first 3 digits before decimal and first 2 digits after decimal
        } else {
            "$filteredChars $currency"                    // If there is no decimal, just take the first 3 digits
        }
    }

    fun Double.roundToTwoDecimals(): Double {
        return (round(this * 100) / 100)
    }

    @Composable
    fun GetFormatedAmountCompose(
        input: Any,
        contentAlignment: Alignment = Alignment.CenterEnd,
        amountTextSize: TextUnit = TextUnit.Unspecified,
        fontWeight: FontWeight = FontWeight.Normal,
        parentModifier: Modifier = Modifier,
        iconTint: Color = Color.Unspecified,
        textColor: Color = Color.Unspecified,
        lineThrough: Boolean = false
    ) {
        val inputValue = input.toString()

        val amountWith2dec = try {
            if (input == "null") ""
            val amount = (round(inputValue.toDouble() * 100) / 100)
            amount.toString()
        } catch (_: Exception) {
            ""
        }

        Box(modifier = parentModifier) {
            Row(
                modifier = Modifier.align(contentAlignment),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.riyal_symbol),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(horizontal = 2.dp),
                    tint = if (lineThrough) Color.Gray else iconTint
                )

                Spacer(Modifier.width(4.dp))
                Text(
                    style = TextStyle(
                        textDecoration = if (lineThrough) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (lineThrough) Color.Gray else textColor,
                        fontSize = amountTextSize
                    ),
                    textAlign = TextAlign.End,
                    text = amountWith2dec,
                    fontWeight = fontWeight
                )
            }
        }


    }


    val countryMap = mapOf(
        "Afghanistan" to "AF",
        "Aland Islands" to "AX",
        "Albania" to "AL",
        "Algeria" to "DZ",
        "American Samoa" to "AS",
        "Andorra" to "AD",
        "Angola" to "AO",
        "Anguilla" to "AI",
        "Antarctica" to "AQ",
        "Antigua and Barbuda" to "AG",
        "Argentina" to "AR",
        "Armenia" to "AM",
        "Aruba" to "AW",
        "Australia" to "AU",
        "Austria" to "AT",
        "Azerbaijan" to "AZ",
        "Bahamas" to "BS",
        "Bahrain" to "BH",
        "Bangladesh" to "BD",
        "Barbados" to "BB",
        "Belarus" to "BY",
        "Belgium" to "BE",
        "Belize" to "BZ",
        "Benin" to "BJ",
        "Bermuda" to "BM",
        "Bhutan" to "BT",
        "Bolivia" to "BO",
        "Bonaire, Sint Eustatius and Saba" to "BQ",
        "Bosnia and Herzegovina" to "BA",
        "Botswana" to "BW",
        "Bouvet Island" to "BV",
        "Brazil" to "BR",
        "British Indian Ocean Territory" to "IO",
        "Brunei Darussalam" to "BN",
        "Bulgaria" to "BG",
        "Burkina Faso" to "BF",
        "Burundi" to "BI",
        "Cambodia" to "KH",
        "Cameroon" to "CM",
        "Canada" to "CA",
        "Cape Verde" to "CV",
        "Cayman Islands" to "KY",
        "Central African Republic" to "CF",
        "Chad" to "TD",
        "Chile" to "CL",
        "China" to "CN",
        "Christmas Island" to "CX",
        "Cocos (Keeling) Islands" to "CC",
        "Colombia" to "CO",
        "Comoros" to "KM",
        "Congo" to "CG",
        "Congo, Democratic Republic of the Congo" to "CD",
        "Cook Islands" to "CK",
        "Costa Rica" to "CR",
        "Cote D'Ivoire" to "CI",
        "Croatia" to "HR",
        "Cuba" to "CU",
        "Curacao" to "CW",
        "Cyprus" to "CY",
        "Czech Republic" to "CZ",
        "Denmark" to "DK",
        "Djibouti" to "DJ",
        "Dominica" to "DM",
        "Dominican Republic" to "DO",
        "Ecuador" to "EC",
        "Egypt" to "EG",
        "El Salvador" to "SV",
        "Equatorial Guinea" to "GQ",
        "Eritrea" to "ER",
        "Estonia" to "EE",
        "Ethiopia" to "ET",
        "Falkland Islands (Malvinas)" to "FK",
        "Faroe Islands" to "FO",
        "Fiji" to "FJ",
        "Finland" to "FI",
        "France" to "FR",
        "French Guiana" to "GF",
        "French Polynesia" to "PF",
        "French Southern Territories" to "TF",
        "Gabon" to "GA",
        "Gambia" to "GM",
        "Georgia" to "GE",
        "Germany" to "DE",
        "Ghana" to "GH",
        "Gibraltar" to "GI",
        "Greece" to "GR",
        "Greenland" to "GL",
        "Grenada" to "GD",
        "Guadeloupe" to "GP",
        "Guam" to "GU",
        "Guatemala" to "GT",
        "Guernsey" to "GG",
        "Guinea" to "GN",
        "Guinea-Bissau" to "GW",
        "Guyana" to "GY",
        "Haiti" to "HT",
        "Heard Island and Mcdonald Islands" to "HM",
        "Holy See (Vatican City State)" to "VA",
        "Honduras" to "HN",
        "Hong Kong" to "HK",
        "Hungary" to "HU",
        "Iceland" to "IS",
        "India" to "IN",
        "Indonesia" to "ID",
        "Iran, Islamic Republic of" to "IR",
        "Iraq" to "IQ",
        "Ireland" to "IE",
        "Isle of Man" to "IM",
        "Israel" to "IL",
        "Italy" to "IT",
        "Jamaica" to "JM",
        "Japan" to "JP",
        "Jersey" to "JE",
        "Jordan" to "JO",
        "Kazakhstan" to "KZ",
        "Kenya" to "KE",
        "Kiribati" to "KI",
        "Korea, Democratic People's Republic of" to "KP",
        "Korea, Republic of" to "KR",
        "Kosovo" to "XK",
        "Kuwait" to "KW",
        "Kyrgyzstan" to "KG",
        "Lao People's Democratic Republic" to "LA",
        "Latvia" to "LV",
        "Lebanon" to "LB",
        "Lesotho" to "LS",
        "Liberia" to "LR",
        "Libyan Arab Jamahiriya" to "LY",
        "Liechtenstein" to "LI",
        "Lithuania" to "LT",
        "Luxembourg" to "LU",
        "Macao" to "MO",
        "Macedonia, the Former Yugoslav Republic of" to "MK",
        "Madagascar" to "MG",
        "Malawi" to "MW",
        "Malaysia" to "MY",
        "Maldives" to "MV",
        "Mali" to "ML",
        "Malta" to "MT",
        "Marshall Islands" to "MH",
        "Martinique" to "MQ",
        "Mauritania" to "MR",
        "Mauritius" to "MU",
        "Mayotte" to "YT",
        "Mexico" to "MX",
        "Micronesia, Federated States of" to "FM",
        "Moldova, Republic of" to "MD",
        "Monaco" to "MC",
        "Mongolia" to "MN",
        "Montenegro" to "ME",
        "Montserrat" to "MS",
        "Morocco" to "MA",
        "Mozambique" to "MZ",
        "Myanmar" to "MM",
        "Namibia" to "NA",
        "Nauru" to "NR",
        "Nepal" to "NP",
        "Netherlands" to "NL",
        "Netherlands Antilles" to "AN",
        "New Caledonia" to "NC",
        "New Zealand" to "NZ",
        "Nicaragua" to "NI",
        "Niger" to "NE",
        "Nigeria" to "NG",
        "Niue" to "NU",
        "Norfolk Island" to "NF",
        "Northern Mariana Islands" to "MP",
        "Norway" to "NO",
        "Oman" to "OM",
        "Pakistan" to "PK",
        "Palau" to "PW",
        "Palestinian Territory, Occupied" to "PS",
        "Panama" to "PA",
        "Papua New Guinea" to "PG",
        "Paraguay" to "PY",
        "Peru" to "PE",
        "Philippines" to "PH",
        "Pitcairn" to "PN",
        "Poland" to "PL",
        "Portugal" to "PT",
        "Puerto Rico" to "PR",
        "Qatar" to "QA",
        "Reunion" to "RE",
        "Romania" to "RO",
        "Russian Federation" to "RU",
        "Rwanda" to "RW",
        "Saint Barthelemy" to "BL",
        "Saint Helena" to "SH",
        "Saint Kitts and Nevis" to "KN",
        "Saint Lucia" to "LC",
        "Saint Martin" to "MF",
        "Saint Pierre and Miquelon" to "PM",
        "Saint Vincent and the Grenadines" to "VC",
        "Samoa" to "WS",
        "San Marino" to "SM",
        "Sao Tome and Principe" to "ST",
        "Saudi Arabia" to "SA",
        "Senegal" to "SN",
        "Serbia" to "RS",
        "Serbia and Montenegro" to "CS",
        "Seychelles" to "SC",
        "Sierra Leone" to "SL",
        "Singapore" to "SG",
        "Sint Maarten" to "SX",
        "Slovakia" to "SK",
        "Slovenia" to "SI",
        "Solomon Islands" to "SB",
        "Somalia" to "SO",
        "South Africa" to "ZA",
        "South Georgia and the South Sandwich Islands" to "GS",
        "South Sudan" to "SS",
        "Spain" to "ES",
        "Sri Lanka" to "LK",
        "Sudan" to "SD",
        "Suriname" to "SR",
        "Svalbard and Jan Mayen" to "SJ",
        "Swaziland" to "SZ",
        "Sweden" to "SE",
        "Switzerland" to "CH",
        "Syrian Arab Republic" to "SY",
        "Taiwan, Province of China" to "TW",
        "Tajikistan" to "TJ",
        "Tanzania, United Republic of" to "TZ",
        "Thailand" to "TH",
        "Timor-Leste" to "TL",
        "Togo" to "TG",
        "Tokelau" to "TK",
        "Tonga" to "TO",
        "Trinidad and Tobago" to "TT",
        "Tunisia" to "TN",
        "Turkey" to "TR",
        "Turkmenistan" to "TM",
        "Turks and Caicos Islands" to "TC",
        "Tuvalu" to "TV",
        "Uganda" to "UG",
        "Ukraine" to "UA",
        "United Arab Emirates" to "AE",
        "United Kingdom" to "GB",
        "United States" to "US",
        "United States Minor Outlying Islands" to "UM",
        "Uruguay" to "UY",
        "Uzbekistan" to "UZ",
        "Vanuatu" to "VU",
        "Venezuela" to "VE",
        "Viet Nam" to "VN",
        "Virgin Islands, British" to "VG",
        "Virgin Islands, U.s." to "VI",
        "Wallis and Futuna" to "WF",
        "Western Sahara" to "EH",
        "Yemen" to "YE",
        "Zambia" to "ZM",
        "Zimbabwe" to "ZW"
    )

    fun getCountryCode(countryName: String): String? {
        return countryMap[countryName]
    }


    suspend fun compressImage(
        imageBytes: ByteArray,
        @IntRange(from = 0, to = 100) quality: Int = 90,
    ): ByteArray {

        val compressedBytes = FileKit.compressImage(
            bytes = imageBytes,
            quality = quality
        )

        return compressedBytes
    }

    fun extractBase64(dataUrl: String): String =
        dataUrl.substringAfter("base64,")

    @OptIn(ExperimentalEncodingApi::class)
    fun base64ToByteArray(dataUrl: String?): ByteArray? {
        val base64 = dataUrl?.substringAfter("base64,")
        return base64?.let { Base64.decode(base64) }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun resolveImage(imgBase64: String?): ByteArray? {
        try {
            return imgBase64?.let {
                if (it.startsWith(PNG_BASE64_HEADER)) {
                    Base64.Default.decode(extractBase64Data(it))
                } else {
                    //log.debug { "Unknown image format: '${imgBase64.take(20)}'" }
                    null
                }
            }
        } catch (e: Exception) {
            throw Exception("Could not resolve image from base 64 string.", e)
        }
    }

    const val PNG_BASE64_HEADER = "paymentStatusCheckResponse:image"
    private fun extractBase64Data(imageString: String): String {
        return imageString.replace(Regex("^paymentStatusCheckResponse:image/.*;base64,"), "")
    }


    suspend fun saveFile(
        bytes: ByteArray,
        name: String,
        onSuccess: suspend (PlatformFile) -> Unit = {}
    ) {

        // FileKit Core
        val file = FileKit.openFileSaver(
            suggestedName = name,
            extension = "pdf"
        )

        file?.let {
            it.write(bytes)
            onSuccess(it)
            showSuccessMessage("File saved at ${it.path}")
        }

    }

    fun Boolean.passwordIcon(): DrawableResource =
        if (this) Res.drawable.eye else Res.drawable.eye_slash_fill

    fun String.isValidEmail(): String? {
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return when {
            this.isBlank() -> LanguageManager.currentStrings.emailIsRequired
            emailRegex.matches(this) -> null
            else -> LanguageManager.currentStrings.invalidEmailFormat
        }
    }

    fun validateUsernameOrEmail(email: String): Pair<Boolean, String?> {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

        val error = when {
            email.isBlank() -> LanguageManager.currentStrings.emailIsRequired
            //emailRegex.matches(email) -> null
            //(email.length in 9..10) && (email.startsWith("05") || email.startsWith("5")) -> null
            //else -> LanguageManager.currentStrings.invalidUserName
            else -> null
        }

        return Pair(error == null, error)
    }

    fun validatePassword(password: String): Pair<Boolean, String?> {
        val error = when {
            password.isBlank() -> LanguageManager.currentStrings.passwordIsRequired
            password.length < 8 -> LanguageManager.currentStrings.passwordValidationMessage
            else -> null
        }

        return Pair(error == null, error)
    }


    fun validateConfirmPassword(password: String, confirmPassword: String): Pair<Boolean, String?> {
        val error = if (confirmPassword != password) {
            LanguageManager.currentStrings.passwordsDoNotMatch
        } else {
            null
        }
        return Pair(error == null, error)
    }


    @OptIn(ExperimentalEncodingApi::class)
    fun decodeJwtPayload(token: String): Map<String, Any?>? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null

            val payload = parts[1]
            val decoded = Base64.UrlSafe.decode(payload).decodeToString()

            val json = Json.parseToJsonElement(decoded).jsonObject
            json.mapValues { it.value.jsonPrimitive.contentOrNull }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getErrorMessage(response: HttpResponse, show401Message: Boolean = false): String {
        println("onError ${response.bodyAsText()}")

        if (response.status.value == 401 && !show401Message) {
            return LanguageManager.currentStrings.unauthenticated
        } else {
            try {
                val errorResponse =
                    json.decodeFromString(ErrorResponse.serializer(), response.bodyAsText())
                return errorResponse.errorMessage.toString()
            } catch (ex: SerializationException) {
                try {
                    val errorResponse =
                        json.decodeFromString(
                            GeneralResponse.serializer(),
                            response.bodyAsText()
                        )
                    return errorResponse.message.toString()

                } catch (ex: SerializationException) {
                    return LanguageManager.currentStrings.unknownErrorOccurred
                }
            }
        }
    }

    fun List<Benefit?>.getSelectedIds(): ArrayList<String> {
        return this.filterNotNull()
            .filter { it.isSelected.value }
            .map { it.benefitId }
            .let { ArrayList(it) }
    }


    fun validateSaudiIban(ibanInput: String): Int {
        val LETTERS = ('A'..'Z').map { it.toString() }
        val DIGITS = (10..35).map { it.toString() }

        val SA_ILEN = 24
        val SA_CTRY = "SA"
        val SA_BBAN = Regex("\\d{2}[A-Za-z0-9]{18}")

        var iban = ibanInput.trim()

        // Must not contain non-alphanumeric characters
        if (Regex("\\W|_").containsMatchIn(iban)) return -1

        // Must start with LLDD (Letter Letter Digit Digit)
        if (!Regex("^\\D\\D\\d\\d.+").containsMatchIn(iban)) return -2

        // Check digits cannot be 00, 01, or 99
        if (Regex("^\\D\\D00.+|^\\D\\D01.+|^\\D\\D99.+").containsMatchIn(iban)) return -3

        // Must start with SA
        val ctry = iban.substring(0, 2)
        if (ctry != SA_CTRY) return -4

        // Must be 24 characters long
        if (iban.length != SA_ILEN) return -5

        // Validate BBAN structure
        if (!SA_BBAN.containsMatchIn(iban.substring(4, SA_ILEN))) return -6

        // Normalize
        iban = iban.uppercase()

        // Move country code and check digits to the end
        iban = iban.substring(4) + iban.substring(0, 4)

        // Replace letters with digits
        for (i in LETTERS.indices) {
            iban = iban.replace(LETTERS[i], DIGITS[i])
        }

        // ---- Compute modulo 97 ----
        var remainder = 0
        var temp = ""

        for (ch in iban) {
            temp += ch
            // To avoid overflow, compute mod whenever number gets big
            if (temp.length > 9) {
                remainder = (temp.toLong() % 97).toInt()
                temp = remainder.toString()
            }
        }

        if (temp.isNotEmpty()) {
            remainder = (temp.toLong() % 97).toInt()
        }

        return if (remainder == 1) 0 else -7
    }

    fun String.isValidNationalId(): String? {

        val nationalIDError = if (this.isEmpty()) {
            LanguageManager.currentStrings.nationalIdIsRequired
        } else if (!this.startsWith("1")
            && !this.startsWith("2")
        ) {
            LanguageManager.currentStrings.invalidNationalId
        } else if (this.length < 10) {
            LanguageManager.currentStrings.idShouldBe10CharacterLong
        } else {
            null
        }

        return nationalIDError
    }

    fun String.isValidIBAN(): String? {

        return if (this.isEmpty())
            LanguageManager.currentStrings.ibanIsRequired
        else if (validateSaudiIban(this.attachSA()) != 0) {
            LanguageManager.currentStrings.invalidIban
        } else
            null
    }

    fun String.attachSA(): String {
        return "SA$this"
    }

    fun String.getOnlyDigits(): String {
        return this.filter { it.isDigit() }
    }

    fun changeUserEmailLocally(email: String) {

        var loggedUser = LogInManager.getLoggedInUser()
        loggedUser = loggedUser?.copy(
            user = loggedUser.user?.copy(email = email)
        )

        loggedUser?.saveUser()
    }

    suspend fun getNewToken(
        onSuccess: suspend () -> Unit
    ) {

        val user = LogInManager.getLoggedInUser()
        user?.let {
            getRefreshToken(
                loggedInUser = it,
                onSuccess = onSuccess
            )
        }
    }

    fun getTotalPrice(
        product: Product?,
        surplusAmount: Double?
    ): Double {
        var vat = 0.0
        var total = 0.0

        product?.productPrice?.let {
            total = it
        }

        product?.benefits?.forEach {
            it?.benefitPrice?.let { price ->
                val isSelectedByUser = price >= 0.0 && it.isSelected.value
                if (isSelectedByUser) {
                    total += price
                }
            }
        }

        vat = calculatePercentage(15.0, total)
        total += vat

        surplusAmount?.let { total -= it }

        return (round(total * 100) / 100)
    }

    fun calculatePercentage(percentage: Double, total: Double): Double {
        if (total == 0.0) return 0.0
        val result = (percentage / 100) * total
        return (round(result * 100) / 100)  // keeps 2 decimal places
    }

    fun PromoData.getDiscountValue(totalValue: Double): Double {

        return this?.let { coupon ->

            if (coupon.discountType == "percentage") {
                val promoAmount = calculatePercentage(coupon.discountValue, totalValue)
                val vatOnPercentage = calculatePercentage(
                    percentage = 15.0,
                    total = promoAmount
                )

                promoAmount /*+ vatOnPercentage*/ // munib said
            } else
                coupon.discountValue

        } ?: 0.0

    }

    @Composable
    fun VehicleNumberPlate(
        vehicle: Vehicle,
        modifier: Modifier = Modifier
    ) {

        if (vehicle.vehiclePlateNumber == null) {
            return
        } else {
            val plateNumber = vehicle.vehiclePlateNumber.toString()
            // Convert digits to Arabic numerals
            val arabicDigits = mapOf(
                '0' to '٠', '1' to '١', '2' to '٢', '3' to '٣', '4' to '٤',
                '5' to '٥', '6' to '٦', '7' to '٧', '8' to '٨', '9' to '٩'
            )

            val numberArabic = plateNumber.map { arabicDigits[it] ?: it }.joinToString("")

            // Arabic to English transliteration
            val arabicToEnglish = mapOf(
                "أ" to "A", "ب" to "B", "ح" to "H", "د" to "D", "ر" to "R",
                "س" to "S", "ص" to "S", "ط" to "T", "ع" to "E", "ق" to "Q",
                "ك" to "K", "ل" to "L", "م" to "M", "ن" to "N", "ه" to "H",
                "و" to "W", "ي" to "Y", "ج" to "J"
            )

            val plateText1 = vehicle.vehiclePlateText1.toString()
            val plateText2 = vehicle.vehiclePlateText2.toString()
            val plateText3 = vehicle.vehiclePlateText3.toString()

            val eng1 = arabicToEnglish[plateText1] ?: plateText1
            val eng2 = arabicToEnglish[plateText2] ?: plateText2
            val eng3 = arabicToEnglish[plateText3] ?: plateText3

            CompositionLocalProvider(value = LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = modifier
                        .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                        .padding(8.dp)
                ) {

                    //HorizontalDivider(modifier = Modifier.fillMaxWidth().align(Alignment.Center),thickness = 2.dp)
                    //VerticalDivider(modifier = Modifier.fillMaxHeight().align(Alignment.Center),thickness = 2.dp)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = modifier
                    ) {


                        // Left side (number)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {

                            Text(
                                text = numberArabic,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = plateNumber,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )

                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(Color.Gray)
                        )

                        // Right side (letters)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(plateText1, style = MaterialTheme.typography.bodySmall)
                                Text(plateText2, style = MaterialTheme.typography.bodySmall)
                                Text(plateText3, style = MaterialTheme.typography.bodySmall)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(eng1, style = MaterialTheme.typography.bodySmall)
                                Text(eng2, style = MaterialTheme.typography.bodySmall)
                                Text(eng3, style = MaterialTheme.typography.bodySmall)
                            }

                        }


                    }
                }
            }

        }

    }

    fun generateMobileCorrelationId(): String {
        return "m-${generateUUID()}"
    }


    private fun generateUUID(): String {
        // Generate a UUID v4 (random) - format: xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx
        val random = Random.Default

        return StringBuilder().apply {
            // 8 characters
            append(generateRandomHexString(8))
            append("-")
            // 4 characters
            append(generateRandomHexString(4))
            append("-")
            // 4 characters - version 4 identifier
            append("4").append(generateRandomHexString(3))
            append("-")
            // 4 characters - variant identifier (8, 9, A, or B)
            append((8 + random.nextInt(4)).toString(16)).append(generateRandomHexString(3))
            append("-")
            // 12 characters
            append(generateRandomHexString(12))
        }.toString()
    }

    private fun generateRandomHexString(length: Int): String {
        val random = Random.Default
        return StringBuilder().apply {
            repeat(length) {
                append(random.nextInt(16).toString(16))
            }
        }.toString()
    }


    fun String.openInWebView(
        title: String,
        showLogo: Boolean = false
    ) {
        if (!isKioskDevice) {
            uriHandler.openUri(this)
        } else {
            var url = this

            if (this.endsWith(".pdf") && currentDeviceInfo?.isAndroid == true) {
                url = "https://docs.google.com/gview?embedded=true&url=$url"
            }

            WebViewScreen(link = url, title = title, showLogo)
                .launch()
        }
    }

    inline fun <reified T> String.getMutableList(): MutableList<T> {
        return json.decodeFromString(
            deserializer = kotlinx.serialization.builtins.ListSerializer(
                elementSerializer = kotlinx.serialization.serializer<T>()
            ),
            string = this
        ).toMutableList()
    }

    suspend inline fun <reified T> HttpResponse.getMutableList(): MutableList<T> {
        return json.decodeFromString(
            deserializer = kotlinx.serialization.builtins.ListSerializer(
                elementSerializer = kotlinx.serialization.serializer<T>()
            ),
            string = this.bodyAsText()
        ).toMutableList()
    }

    inline fun <reified T> String.fromJson(): T {
        return json.decodeFromString(string = this)
    }

    suspend inline fun <reified T> HttpResponse.fromJson(): T {
        return json.decodeFromString(string = this.bodyAsText())
    }

    fun saveSettings(products: ProductsResponse) {
        val jsonString = json.encodeToString(ProductsResponse.serializer(), products)
        SharedHelper.put(AppConstants.SharedPreferenceKeys.SETTINGS, jsonString)
    }

    fun getSettings(): ProductsResponse? {
        val jsonString = SharedHelper.getString(AppConstants.SharedPreferenceKeys.SETTINGS)

        return if (!jsonString.isNullOrEmpty()) {
            try {
                json.decodeFromString<ProductsResponse>(jsonString)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun saveInUserProfile(billingIban: String) {
        val user = LogInManager.getLoggedInUser()
        user?.let {
            it.user?.userProfile?.iban = billingIban
            it.saveUser()
        }
    }

    fun Double.removeZeroAfterDecimalIfExist(): String {
        return if (this % 1.0 == 0.0) {
            this.toInt().toString()
        } else {
            this.toString()
        }
    }

    fun finishAndGoBackBehindAuth() {
        navigator?.popUntil { screen ->
            screen !is LoginScreen && screen !is RegistrationScreen && screen !is BioMatricAuth
        }
    }
}