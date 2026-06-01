package presentation.screen.motorInsuranceHome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import isClient
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.dashboard_icon
import offer.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource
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
import presentation.screen.home_screen.DrawerItem
import presentation.screen.home_screen.NavigationItem
import presentation.screen.home_screen.SingleNavItem
import utils.language.language_manager.LanguageManager

enum class CarInsuranceScreens : NavigationItem {
    MOTOR,
    DASHBOARD,
    POLICY_HOLDERS,
    POLICY_HOLDER,
    VEHICLE,
    DRIVER_PROFILES,
    QUOTES,
    ORDERS,
    PURCHASED_POLICIES;

    override
    fun getItem(): SingleNavItem {
        return when (this) {
            MOTOR -> {
                SingleNavItem(
                    icon = Res.drawable.dashboard_icon,
                    title = LanguageManager.currentStrings.motor,
                    content = { InsuranceTypeScreen() }
                )
            }

            DASHBOARD -> {
                SingleNavItem(
                    icon = Res.drawable.dashboard_icon,
                    title = LanguageManager.currentStrings.dashboard,
                    content = { if (isClient) Dashboard() else AgentDashboard() }
                )
            }

            POLICY_HOLDERS -> {
                SingleNavItem(
                    title = if (isClient)
                        LanguageManager.currentStrings.authorizedPolicyHolders
                    else
                        LanguageManager.currentStrings.addedPolicyHolders,
                    content = { AddedPolicyHolders() }
                )
            }

            POLICY_HOLDER -> {
                SingleNavItem(
                    title = LanguageManager.currentStrings.policyHolder,
                    content = { PolicyHolderCompose() }
                )
            }

            VEHICLE -> {
                SingleNavItem(
                    title = LanguageManager.currentStrings.vehicle,
                    content = { VehiclesCompose() }
                )
            }

            DRIVER_PROFILES -> {
               SingleNavItem(
                    title = LanguageManager.currentStrings.driverProfiles,
                    content = { driverProfile() }
                )
            }

            QUOTES -> {
               SingleNavItem(
                    title = LanguageManager.currentStrings.quotes,
                    content = { if (isClient) Quotes() else AgentQuotes() }
                )
            }

            ORDERS -> {
               SingleNavItem(
                    title = LanguageManager.currentStrings.orders,
                    content = { Orders() }
                )
            }

            PURCHASED_POLICIES -> {
               SingleNavItem(
                    title = LanguageManager.currentStrings.purchasedPolicies,
                    content = { if (isClient) PurchasedPolicies() else AgentPurchasedPolicies() }
                )
            }

        }
    }
}

val clientScreens = listOf(
    CarInsuranceScreens.MOTOR,
    CarInsuranceScreens.DASHBOARD,
    CarInsuranceScreens.POLICY_HOLDERS,
    CarInsuranceScreens.POLICY_HOLDER,
    CarInsuranceScreens.VEHICLE,
    CarInsuranceScreens.DRIVER_PROFILES,
    CarInsuranceScreens.QUOTES,
    CarInsuranceScreens.ORDERS,
    CarInsuranceScreens.PURCHASED_POLICIES
)

val agentScreens = listOf(
    CarInsuranceScreens.MOTOR,
    CarInsuranceScreens.DASHBOARD,
    CarInsuranceScreens.POLICY_HOLDERS,
    CarInsuranceScreens.VEHICLE,
    CarInsuranceScreens.DRIVER_PROFILES,
    CarInsuranceScreens.QUOTES,
    CarInsuranceScreens.ORDERS,
    CarInsuranceScreens.PURCHASED_POLICIES
)

val CarNavigationScreenSaver = Saver<CarInsuranceScreens, String>(
    save = { it.name },
    restore = { value ->
        CarInsuranceScreens.entries.find { it.name == value }
            ?: CarInsuranceScreens.MOTOR
    }
)

@Composable
fun CarInsuranceHomeDrawerContent(onItemSelected: (CarInsuranceScreens) -> Unit) {


    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(15.dp))

        Image(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .align(Alignment.CenterHorizontally)
                .background(Color.White)
                .size(70.dp),
            painter = painterResource(Res.drawable.logo),
            contentDescription = ""
        )

        Spacer(modifier = Modifier.height(5.dp))

        val screensToShow = if (isClient) clientScreens else agentScreens
        screensToShow.forEach { screen ->
            DrawerItem(
                navItem = screen.getItem(),
                onClick = { onItemSelected(screen) }
            )
        }
    }


}
