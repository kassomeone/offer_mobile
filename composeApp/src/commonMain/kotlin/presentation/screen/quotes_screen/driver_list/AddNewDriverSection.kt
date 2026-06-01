package presentation.screen.quotes_screen.driver_list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dropDownValues
import models.InsuranceTypeCodeModel
import models.ui_models.AddLicenseUiData
import presentation.bottom_sheets.BottomSheet
import presentation.components.CustomButton
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.screen.quotes_screen.client_info_form.getTitle
import presentation.screen.quotes_screen.spaceBwFields
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.language.language_manager.LanguageManager

@Composable
fun AddNewDriverSection(
    onAddNewLicenseClick: (AddLicenseUiData) -> Unit,
    alreadySelected: ArrayList<String>? = null,
) {

    Spacer(modifier = Modifier.height(spaceBwFields))

    if (isMobile) {
        Column {
            Content(
                buttonModifier = Modifier.align(Alignment.End),
                inputModifier = Modifier,
                alreadySelected = alreadySelected,
                onAddNewLicenseClick = { licenseCountryCode, driverLicense ->
                    onAddNewLicenseClick(
                        AddLicenseUiData(
                            licenseCountryCode = licenseCountryCode,
                            licenseNumberYears = driverLicense
                        )
                    )
                }
            )
        }
    } else {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Content(
                buttonModifier = Modifier.align(Alignment.Bottom),
                alreadySelected = alreadySelected,
                onAddNewLicenseClick = { licenseCountryCode, driverLicense ->
                    onAddNewLicenseClick(
                        AddLicenseUiData(
                            licenseCountryCode = licenseCountryCode,
                            licenseNumberYears = driverLicense
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun Content(
    onAddNewLicenseClick: (InsuranceTypeCodeModel, String) -> Unit,
    alreadySelected: ArrayList<String>?,
    buttonModifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
) {

    val modifier = inputModifier.then(
        other = if (isMobile) {
            Modifier
        } else
            Modifier.width(220.dp)
    )
    val modifier2 = inputModifier.then(
        other = if (isMobile) {
            Modifier
        } else
            Modifier.width(200.dp)
    )

    var licenseCountryCode by remember { mutableStateOf(InsuranceTypeCodeModel()) }
    var driverLicense by remember { mutableStateOf("") }
    var vehicleSpecificationsFieldsSheetVisible by remember { mutableStateOf(false) }

    DropdownField(
        modifier = modifier,
        label = LanguageManager.currentStrings.drivingLicenceCountry,
        value = getTitle(licenseCountryCode),
        onClick = { vehicleSpecificationsFieldsSheetVisible = true }
    )

    CustomOutlinedTextField(
        value = driverLicense,
        onValueChange = Utils.withMaxLength(1) {
            driverLicense = it
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        label = LanguageManager.currentStrings.licenceValidFor,
        modifier = modifier2,
    )

    val enabled = licenseCountryCode.description.en.isNotEmpty() && driverLicense.isNotEmpty()
    if (isMobile)
        Spacer(modifier = Modifier.height(spaceBwFields))


    CustomButton(
        modifier = buttonModifier,
        enabled = enabled,
        onClick = {
            if (enabled) {
                onAddNewLicenseClick(licenseCountryCode, driverLicense)

                driverLicense = ""
                licenseCountryCode = InsuranceTypeCodeModel()
            }
        },
        text = LanguageManager.currentStrings.addLicence
    )


    if (vehicleSpecificationsFieldsSheetVisible) {
        val saudi = dropDownValues.getSaudiArabia()
        val title = if (LanguageManager.isEnglishLanguage())
            saudi.description.en
        else saudi.description.ar

        BottomSheet(
            alreadySelected = alreadySelected?.let {
                ArrayList(it).apply {
                    if (title !in this) add(title)
                }
            },
            title = LanguageManager.currentStrings.vehicleSpecification,
            data = dropDownValues.drivingLicenceCountryList,
            onDismiss = { vehicleSpecificationsFieldsSheetVisible = false },
            onSelected = {
                licenseCountryCode = it
                vehicleSpecificationsFieldsSheetVisible = false
            }
        )
    }

}