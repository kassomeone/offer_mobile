package presentation.screen.motorInsuranceHome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import isClient
import presentation.components.CustomScaffold
import presentation.fragments.InsuranceTypeScreen
import presentation.fragments.added_policy_holders.AddedPolicyHolders
import presentation.fragments.agent_dashboard.AgentDashboard
import presentation.fragments.agent_purchased_policies.AgentPurchasedPolicies
import presentation.fragments.agent_quotes.AgentQuotes
import presentation.fragments.dashboard.Dashboard
import presentation.fragments.driver_profile.driverProfile
import presentation.fragments.orders.Orders
import presentation.fragments.policy_holder.PolicyHolderCompose
import presentation.fragments.purchased_policies.PurchasedPolicies
import presentation.fragments.user_quotes.Quotes
import presentation.fragments.vehicles.VehiclesCompose
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Composable
fun CarMainContent(currentScreen: CarInsuranceScreens, onOpenDrawer: () -> Unit) {

    val title = remember(currentScreen) {
        when (currentScreen) {
            CarInsuranceScreens.MOTOR -> LanguageManager.currentStrings.insuranceType
            CarInsuranceScreens.DASHBOARD -> LanguageManager.currentStrings.dashboard

            CarInsuranceScreens.POLICY_HOLDERS -> if (isClient)
                LanguageManager.currentStrings.authorizedPolicyHolders
            else
                LanguageManager.currentStrings.addedPolicyHolders

            CarInsuranceScreens.POLICY_HOLDER -> LanguageManager.currentStrings.policyHolder
            CarInsuranceScreens.VEHICLE -> LanguageManager.currentStrings.vehicle
            CarInsuranceScreens.DRIVER_PROFILES -> LanguageManager.currentStrings.driverProfiles
            CarInsuranceScreens.QUOTES -> LanguageManager.currentStrings.quotes
            CarInsuranceScreens.ORDERS -> LanguageManager.currentStrings.orders
            CarInsuranceScreens.PURCHASED_POLICIES -> LanguageManager.currentStrings.purchasedPolicies
        }
    }

    CustomScaffold(
        title = title,
        navigationIcon = if (isMobile) Icons.Default.Menu else null,
        onBackPressed = if (isMobile) onOpenDrawer else null,
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 10.dp,
                    end = 10.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                )
                .imePadding()
        ) {
            // Extract screen content to avoid large when statement in main composable
            ScreenContent(currentScreen = currentScreen)
        }

    }
}

@Composable
private fun ScreenContent(currentScreen: CarInsuranceScreens) {
    when (currentScreen) {
        CarInsuranceScreens.MOTOR -> InsuranceTypeScreen()
        CarInsuranceScreens.DASHBOARD -> if (isClient) Dashboard() else AgentDashboard()
        CarInsuranceScreens.POLICY_HOLDERS -> AddedPolicyHolders()
        CarInsuranceScreens.POLICY_HOLDER -> PolicyHolderCompose()
        CarInsuranceScreens.VEHICLE -> VehiclesCompose()
        CarInsuranceScreens.DRIVER_PROFILES -> driverProfile()
        CarInsuranceScreens.QUOTES -> if (isClient) Quotes() else AgentQuotes()
        CarInsuranceScreens.ORDERS -> Orders()
        CarInsuranceScreens.PURCHASED_POLICIES -> if (isClient) PurchasedPolicies() else AgentPurchasedPolicies()
    }
}