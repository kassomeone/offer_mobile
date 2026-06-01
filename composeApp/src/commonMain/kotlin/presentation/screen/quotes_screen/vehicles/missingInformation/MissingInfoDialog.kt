package presentation.screen.quotes_screen.vehicles.missingInformation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import presentation.components.CustomOutlinedTextField
import presentation.components.DropdownField
import presentation.components.SearchableMenuBox
import presentation.screen.quotes_screen.BottomSheetCaller
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.models.VehicleBrandsModel
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicles.VehiclesViewModel
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Composable
fun MissingInfoDialog(
    onDismissRequest: () -> Unit,
    quoteViewModel: VehiclesViewModel,
    onSubmitted: () -> Unit
) {

    var chassis by remember { mutableStateOf("") }
    var chassisError by remember { mutableStateOf<String?>(LanguageManager.currentStrings.fieldIsRequired) }

    val make = quoteViewModel.vehicleUiData.vehicleMake
    //var makeError by remember { mutableStateOf<String?>(LanguageManager.currentStrings.fieldIsRequired) }

    val model = quoteViewModel.vehicleUiData.vehicleModel
    //var modelError by remember { mutableStateOf<String?>(LanguageManager.currentStrings.fieldIsRequired) }

    val buttonEnabled = make != null && model != null && chassisError == null


    Dialog(onDismissRequest = { }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp)
        ) {


            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = LanguageManager.currentStrings.missingVehicleData,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(5.dp))


                val filteredMakeList = quoteViewModel.filteredMakeList
                //val filteredModelList = quoteViewModel.filteredModelList

                if (isMobile) {

                    DropdownField(
                        label = LanguageManager.currentStrings.vehicleMake,
                        onClick = {
                            quoteViewModel.selectedSheet = BottomSheetCaller.VEHICLE_MAKE
                            quoteViewModel.makeModelSheetVisible = true
                        },
                        modifier = Modifier,
                        value = quoteViewModel.vehicleUiData.vehicleMake?.elmMake ?: ""
                    )

                    DropdownField(
                        label = LanguageManager.currentStrings.vehicleModel,
                        onClick = {
                            quoteViewModel.selectedSheet = BottomSheetCaller.VEHICLE_MODEL
                            quoteViewModel.makeModelSheetVisible = true
                        },
                        modifier = Modifier,
                        value = quoteViewModel.vehicleUiData.vehicleModel?.elmModel ?: ""
                    )

                } else {

                    val modifier = if (isMobile) Modifier.fillMaxWidth() else Modifier.weight(1f)

                    GetContainer(!isMobile) {
                        SearchableMenuBox(
                            modifier = modifier,
                            label = LanguageManager.currentStrings.vehicleMake,
                            items = filteredMakeList.distinctBy { it.elmMakeId },
                            selectedItem = quoteViewModel.vehicleUiData.vehicleMake,
                            itemLabel = { it.elmMake.toString() },
                            onItemSelected = { onItemSelect(quoteViewModel, filteredMakeList, it) },
                            onValueChanged = {
                                quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                    vehicleModel = null
                                )
                            },
                            onSearch = { query ->
                                quoteViewModel.searchVehicleBrands(query)
                            }
                        )

                        SearchableMenuBox(
                            modifier = modifier,
                            enabled = quoteViewModel.vehicleUiData.vehicleMake != null,
                            label = LanguageManager.currentStrings.vehicleModel,
                            items = quoteViewModel.filteredModelList,
                            selectedItem = quoteViewModel.vehicleUiData.vehicleModel,
                            itemLabel = { it.elmModel ?: "" },
                            onItemSelected = {
                                quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                                    vehicleModel = it
                                )
                                // Reset after selection
                                quoteViewModel.filteredModelList =
                                    quoteViewModel.vehicleOriginalModelList
                            },
                            onSearch = { query ->
                                quoteViewModel.filteredModelList =
                                    quoteViewModel.vehicleOriginalModelList.filter {
                                        query.isEmpty() ||
                                                it.elmModel?.contains(
                                                    query,
                                                    ignoreCase = true
                                                ) == true
                                    }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                CustomOutlinedTextField(
                    value = chassis,
                    singleLine = true,
                    label = LanguageManager.currentStrings.vehicleChassis,
                    placeholder = LanguageManager.currentStrings.vehicleChassis,
                    onValueChange = {

                        chassis = it
                        chassisError = if(it.isEmpty()) LanguageManager.currentStrings.fieldIsRequired else null

                        quoteViewModel.vehicleUiData =
                            quoteViewModel.vehicleUiData.copy(vehicleChassis = chassis)
                    },
                    errorText = chassisError,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(10.dp))

                val textAlign = if (isMobile) TextAlign.Start else TextAlign.Center
                val textSize = if (isMobile) 12.sp else 18.sp

                val vehicle = policyHolderData.data?.vehicle
                vehicle?.let {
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

                Spacer(modifier = Modifier.height(5.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSubmitted() },
                    enabled = buttonEnabled,
                    colors = AppConstants.getButtonColors()
                ) {
                    Text(
                        text = LanguageManager.currentStrings.next,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onDismissRequest() }
                ) {
                    Text(
                        text = LanguageManager.currentStrings.cancel,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

        }
    }


    if (quoteViewModel.makeModelSheetVisible){

        val filteredMakeList = quoteViewModel.filteredMakeList
        val filteredModelList = quoteViewModel.filteredModelList

        val isMakeSheet = quoteViewModel.selectedSheet == BottomSheetCaller.VEHICLE_MAKE

        val title = when (quoteViewModel.selectedSheet) {
            BottomSheetCaller.VEHICLE_MAKE -> {
                LanguageManager.currentStrings.vehicleMake
            }

            else -> {
                LanguageManager.currentStrings.vehicleModel
            }
        }

        MissingInformationSheet(
            title = title,
            onDismiss = { quoteViewModel.makeModelSheetVisible = false },
            items = if (isMakeSheet)
                filteredMakeList.distinctBy { it.elmMakeId }
            else
                filteredModelList,
            onItemSelected = {
                quoteViewModel.makeModelSheetVisible = false
                if (isMakeSheet){
                    onItemSelect(quoteViewModel, filteredMakeList, it)
                }else{
                    quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
                        vehicleModel = it
                    )
                    quoteViewModel.filteredModelList =
                        quoteViewModel.vehicleOriginalModelList
                }
            },

            onSearch = { query ->
                if (isMakeSheet){
                    quoteViewModel.searchVehicleBrands(query)
                }else{
                    quoteViewModel.filteredModelList =
                        quoteViewModel.vehicleOriginalModelList.filter {
                            query.isEmpty() ||
                                    it.elmModel?.contains(
                                        query,
                                        ignoreCase = true
                                    ) == true
                        }
                }

            },
            itemLabel = { if (isMakeSheet) it.elmMake.toString() else it.elmModel.toString() },
        )
    }

}

fun onItemSelect(
    quoteViewModel: VehiclesViewModel,
    filteredMakeList: List<VehicleBrandsModel>,
    model: VehicleBrandsModel
) {
    quoteViewModel.vehicleUiData = quoteViewModel.vehicleUiData.copy(
        vehicleMake = model,
        vehicleModel = null
    )
    quoteViewModel.vehicleOriginalModelList =
        filteredMakeList.filter { model -> model.elmMakeId == model.elmMakeId }
            .toList()

    quoteViewModel.filteredModelList =
        filteredMakeList.filter { model -> model.elmMakeId == model.elmMakeId }
            .toList()

    quoteViewModel.filteredMakeList = quoteViewModel.orignalBrandsList
}

@Composable
fun GetContainer(row: Boolean = false, content: @Composable () -> Unit) {
    if (row) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) { content() }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) { content() }
    }
}