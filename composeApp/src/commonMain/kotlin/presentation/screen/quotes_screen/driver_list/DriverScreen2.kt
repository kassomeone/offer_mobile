package presentation.screen.quotes_screen.driver_list


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import navigator
import presentation.components.CustomToggleSwitch
import presentation.components.DeleteDialog
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.driver_list.add_new_driver.AddNewDriverScreen
import presentation.screen.quotes_screen.driver_list.updateDriver.UpdateDriverCompose
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.launch
import utils.language.language_manager.LanguageManager


@Composable
fun DriversScreen(driverListModel: DriverListViewModel) {

    // Keep reference in remember to ensure it survives recompositions locally
    val viewModel = remember { driverListModel }

    // Use remember for data to avoid constant null-checks and re-assignments
    val data = remember(policyHolderData) { policyHolderData.data } ?: return

    // Initialize logic inside LaunchedEffect or remember, not naked in Composable
    LaunchedEffect(data) {
        val drivers = data.vehicle.drivers?.toList().orEmpty()
        viewModel.setDrivers(drivers)
    }

    DriversListContent(
        driverViewModel = viewModel,
        onDeleteDriver = { id -> viewModel.deleteDriver(driverId = id) },
        updatePercentage = { viewModel.updateDriverPercentage(data.referenceNo) },
        onAddNewDriver = { AddNewDriverScreen().launch() }
    )
}

@Composable
fun DriversListContent(
    driverViewModel: DriverListViewModel,
    onDeleteDriver: (Int) -> Unit,
    updatePercentage: () -> Unit,
    onAddNewDriver: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var driverIdToDelete by remember { mutableStateOf(0) }

    val driverList by driverViewModel.driverList.collectAsState()
    val totalPercentage by driverViewModel.totalPercentage.collectAsState()

    val isHundredPercent = totalPercentage == 100

    val firstDriver = driverList.firstOrNull()
    var isFirstDriverNotDriving by remember(firstDriver) { mutableStateOf(firstDriver?.driverDrivingPercentage == 0) }
    val disableToggle = firstDriver?.driverLicenses?.firstOrNull()?.driverLicenseExpiryDate == null // if policy holder doesn't have a driver license e.g PH is not driver so we should disable him/her

    LaunchedEffect(totalPercentage){
        mainQuoteViewModel.isButtonEnabled(mainQuoteViewModel.selectedInsuranceType.value)
    }

    LaunchedEffect(disableToggle) {
        if (disableToggle) {
            isFirstDriverNotDriving = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 20.dp)
        //.verticalScroll(rememberScrollState())
        //.imePadding()
    ) {
        Text(
            text = LanguageManager.currentStrings.driversList,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Subtitle for the Drivers List
        Text(
            text = LanguageManager.currentStrings.youCanAddEditOrRemove,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(spaceBwFields))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CustomToggleSwitch(
                enabled = !disableToggle,
                checked = isFirstDriverNotDriving,
                onCheckedChange = { isChecked ->
                    isFirstDriverNotDriving = isChecked
                    driverViewModel.updatePolicyHolderNotDriver(isChecked)
                }
            )

            Text(
                style = MaterialTheme.typography.bodyMedium,
                text = LanguageManager.currentStrings.policyHolderIsNotADriver
            )
        }

        Spacer(modifier = Modifier.height(spaceBwFields))

        val text = LanguageManager.currentStrings.maximumDriversFor100Percent(
            noOfDrivers = driverList.size,
            pHNotDriverAndSizeOne = isFirstDriverNotDriving && driverList.size == 1,
            totalPercentage = driverViewModel.totalPercentage.value
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (isMobile) 10.sp else 13.sp
            ),
            color = if (isHundredPercent) Color.White else Color.Red,
            modifier = Modifier.conditionalFillMaxWidth(isMobile)
                .background(
                    if (isHundredPercent) AppColors.ToastSuccess else AppColors.lightBlue,
                    RoundedCornerShape(10.dp)
                ).padding(10.dp).then(
                    other = if (isFirstDriverNotDriving && driverList.size == 1)
                        Modifier.clickable { onAddNewDriver() }
                    else Modifier
                )
        )

        val maxDrivers = if (isFirstDriverNotDriving) 5 else 4
        val placeholdersCount = maxDrivers - driverList.size
        val maxCardHeightPx = remember { mutableStateOf(0) }
        val density = LocalDensity.current

        Spacer(modifier = Modifier.height(spaceBwFields))

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isMobile) 1 else if (isTablet) 2 else 4),
            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            verticalArrangement = Arrangement.spacedBy(spaceBwFields),
            modifier = Modifier.fillMaxWidth().heightIn(max = 1000.dp)
        ) {
            itemsIndexed(
                items = driverList,
                key = { _, driver -> driver.id } // make sure id is unique
            ) { index, driver ->
                DriverCardNew(
                    policyHolderIsNotADriver = isFirstDriverNotDriving,
                    driver = driver,
                    index = index,
                    isOnlyDriver = driverList.size == 1,
                    onPercentageClick = { percentage ->
                        driverViewModel.updateDriverPercentageByIndex(index, percentage.code)
                    },
                    onDeleteDriver = {
                        driverIdToDelete = driver.id
                        showDeleteDialog = true
                    },
                    onMeasured = { hPx ->
                        //if (hPx > maxCardHeightPx.value) {
                        maxCardHeightPx.value = hPx
                        //}
                    },
                    onEditClick = {
                        UpdateDriverCompose(driver.id).launch()
                    }
                )
            }

            // placeHolders for adding driver
            items(if (isMobile && placeholdersCount > 0) 1 else placeholdersCount) {
                val heightDp =
                    if (isMobile) 40.dp else with(density) { maxCardHeightPx.value.toDp() }

                Spacer(modifier = Modifier.height(spaceBwFields * 4))

                AddDriverPlaceholder(
                    onAddClick = { Utils.navigate(AddNewDriverScreen()) },
                    modifier = if (maxCardHeightPx.value > 0) Modifier.fillMaxWidth()
                        .padding(top = 5.dp)
                        .height(heightDp)
                    else Modifier.fillMaxWidth()
                )
            }
        }
    }


    LaunchedEffect(totalPercentage) {
        if (isHundredPercent) updatePercentage()
    }

    if (showDeleteDialog) {
        DeleteDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onDeleteDriver(driverIdToDelete)
            }
        )
    }
}

fun onDriverUpdatedSuccessfully(referenceNo: String) {
    mainQuoteViewModel.driverListViewModel
        .showPolicyHolderByRefNo(
            refNo = referenceNo,
            onSuccess = { navigator?.pop() })

}

fun onDriverSuccessfullyAdded(referenceNo: String) {
    mainQuoteViewModel.driverListViewModel.showPolicyHolderByRefNo(
        referenceNo,
        onSuccess = {
            navigator?.pop()
            //viewModel.driverListSheetVisible = true
        }
    )
}
