package presentation.fragments.services

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.mvvm.compose.getViewModel
import dev.icerock.moko.mvvm.compose.viewModelFactory
import isKioskDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import logOutDialog
import models.OfferProducts
import navigator
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_health_icon
import offer.composeapp.generated.resources.ic_motor_icon
import offer.composeapp.generated.resources.mal_practice_icon
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomButton
import presentation.components.InsuranceAuthorityBanner
import presentation.components.LoadingScreen
import presentation.components.RetryScreen
import presentation.components.UiStates
import presentation.fragments.InsuranceTypeScreen
import presentation.screen.login.LoginScreen
import presentation.screen.motorInsuranceHome.MotorInsuranceHome
import presentation.screen.quotes_screen.spaceBwFields
import showInfoMessage
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.LogInManager
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.launch
import utils.language.language_manager.LanguageManager

lateinit var viewModel: ServicesViewModel

@Composable
fun ServicesScreen() {
    if (!::viewModel.isInitialized)
        viewModel = getViewModel(Unit, viewModelFactory { ServicesViewModel() })

    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsState()
    var softLaunchEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 5.dp, vertical = 5.dp)
    ) {

        if (!LogInManager.loggedIn && !isKioskDevice) {
            LoginCompose()
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = LanguageManager.currentStrings.selectYourInsurance,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (state.apiStatus) {
                UiStates.None -> {}

                UiStates.Loading -> LoadingScreen()

                UiStates.Success -> {
                    softLaunchEnabled = viewModel.products.softLaunchMessage == true

                    viewModel.products.products?.let { list ->

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(if (isMobile) 1 else if (isTablet) 3 else 4),
                            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
                            verticalArrangement = Arrangement.spacedBy(spaceBwFields),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(list) { product ->
                                InsuranceCard(product, scope)
                            }
                        }
                    }
                }

                UiStates.Error -> {
                    RetryScreen(
                        message = LanguageManager.currentStrings.retry,
                        onRetry = { viewModel.getProducts() }
                    )
                }
            }
        }

        if (!isMobile) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (isKioskDevice) {

                    CustomButton(
                        textModifier = Modifier.padding(horizontal = 30.dp),
                        text = LanguageManager.currentStrings.previous,
                        onClick = { navigator?.pop() },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(vertical = 8.dp, horizontal = 50.dp)
                    )


                    CustomButton(
                        bgColor = Color.Transparent,
                        textColor = AppColors.myTextColor,
                        textModifier = Modifier.padding(horizontal = 30.dp),
                        text = LanguageManager.currentStrings.logout,
                        onClick = { logOutDialog = true },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(vertical = 8.dp, horizontal = 50.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        InsuranceAuthorityBanner(
            softLaunchEnabled = softLaunchEnabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}


@Composable
fun LoginCompose() {

    Row(
        modifier = Modifier.conditionalFillMaxWidth(isMobile).clip(CircleShape)
            .background(AppColors.AppColor)
            .clickable { LoginScreen().launch() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Person, // Use a relevant icon
            contentDescription = "Login icon",
            modifier = Modifier.size(24.dp),
            tint = AppColors.IconTintColorOnAppColor
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = LanguageManager.currentStrings.loginOrSignUp,
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.TextColorOnAppColor
        )
        if (isMobile)
            Spacer(modifier = Modifier.weight(1f))
        Text(
            text = LanguageManager.currentStrings.startNow,
            style = MaterialTheme.typography.bodyMedium.copy(color = AppColors.AppColor),
            color = AppColors.TextColorOnAppColor
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Arrow",
            tint = AppColors.TextColorOnAppColor,
            modifier = Modifier.size(24.dp)
        )
    }

}

@Composable
fun InsuranceCard(service: OfferProducts, scope: CoroutineScope) {

    var optionsVisible by remember { mutableStateOf(false) }
    val enabled = service.isDisable == false

    val backgroundColor = when {
        !enabled -> AppColors.AppColor
        else -> AppColors.AppColor
    }

    val contentColor = when {
        !enabled -> Color.White.copy(alpha = 0.6f)
        else -> Color.White
    }

    val modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(backgroundColor)
        .then(
            if (enabled)
                Modifier.clickable {
                    if (!isKioskDevice) {
                        if (service.productId == "motor")
                            MotorInsuranceHome().launch()
                    } else {
                        optionsVisible = !optionsVisible
                    }
                }
            else if (enabled) {
                Modifier.clickable(
                    enabled = true,
                    onClick = {
                        scope.launch { showInfoMessage("coming soon") }
                    }
                )
            } else Modifier
        )
        .padding(16.dp)

    Column {
        Box(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
            ) {
                val name = if (LanguageManager.isEnglishLanguage())
                    service.name.toString()
                else
                    service.nameAr.toString()

                Column(modifier = Modifier.weight(1.5f)) {


                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        color = contentColor,
                        text = name,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = name,
                        modifier = Modifier
                            .clip(CircleShape)
                            .size(30.dp)
                            .border(2.dp, contentColor, CircleShape)
                            .padding(5.dp),
                        tint = contentColor
                    )
                }

                Icon(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .alpha(if (!enabled) 0.5f else 1f),
                    tint = AppColors.IconTintColorOnAppColor,
                    painter = painterResource(
                        when (service.productId) {
                            "motor" -> Res.drawable.ic_motor_icon
                            "health" -> Res.drawable.ic_health_icon
                            else -> Res.drawable.mal_practice_icon
                        }
                    ),
                    contentDescription = name
                )
            }
        }

        if (optionsVisible && !isMobile) {
            if (service.productId == "motor")
                InsuranceTypeScreen(true)
        }
    }

}
