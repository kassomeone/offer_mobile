package presentation.screen.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import globalCoroutineScope
import kotlinx.coroutines.launch
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.account
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomCard
import presentation.components.CustomScaffold
import presentation.components.LoadingScreen
import presentation.components.NoDataFound
import presentation.components.OtpDialog
import presentation.fragments.DeactivateAccountDialog
import presentation.fragments.change_mobile_dialog.ChangePhoneNumber
import presentation.screen.profile.sealed_classes.ProfileDialog
import presentation.screen.profile.sealed_classes.ProfileUiState
import presentation.screen.quotes_screen.spaceBwFields
import showSuccessMessage
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.LogInManager
import utils.Utils
import utils.language.language_manager.LanguageManager

class ProfileNew : Screen {

    @Composable
    override fun Content() {
        val vm: ProfileVM = rememberScreenModel { ProfileVM() }

        LaunchedEffect(Unit) {
            val userId = LogInManager.getLoggedInUser()?.user?.id?.toString().orEmpty()
            if (userId.isNotBlank()) vm.loadProfile(userId)
            else vm.setErrorState("User not found")
        }

        CustomScaffold(title = LanguageManager.currentStrings.profile) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        start = 5.dp, end = 5.dp,
                        bottom = WindowInsets.navigationBars.asPaddingValues()
                            .calculateBottomPadding()
                    )
                    .imePadding()
            ) {
                when (val state = vm.profileUiState) {
                    ProfileUiState.Idle -> Unit
                    ProfileUiState.Loading -> LoadingScreen()

                    is ProfileUiState.Error -> {
                        NoDataFound()
                    }

                    is ProfileUiState.Success -> {
                        val data = state.data
                        val userProfile = data.userProfile

                        val fullName = if (LanguageManager.isEnglishLanguage())
                            userProfile?.fullNameEn
                        else userProfile?.fullNameAr
                        val maxContentWidth = if (!isMobile) 1000.dp else 600.dp

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {

                            if (!isMobile) {

                                // 💻 Desktop / Tablet Layout
                                Row(
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                        .padding(top = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                                ) {

                                    PersonalInfoSection(
                                        fullName = fullName,
                                        vm = vm,
                                        modifier = Modifier.weight(1f)
                                    )

                                    AccountSettingsScreen(
                                        modifier = Modifier.weight(1f),
                                        onChangeEmail = { vm.activeDialog = ProfileDialog.ChangeEmail },
                                        onChangePassword = { vm.activeDialog = ProfileDialog.ChangePassword },
                                        onChangePhone = { vm.activeDialog = ProfileDialog.ChangePhone },
                                        onTwoFactor = { vm.start2faAndShowDialog() },
                                        onDeleteAccount = { vm.activeDialog = ProfileDialog.DeactivateAccount }
                                    )
                                }

                            } else {

                                // 📱 Mobile Layout
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(spaceBwFields)
                                ) {

                                    PersonalInfoSection(
                                        fullName = fullName,
                                        vm = vm
                                    )

                                    AccountSettingsScreen(
                                        onChangeEmail = { vm.activeDialog = ProfileDialog.ChangeEmail },
                                        onChangePassword = { vm.activeDialog = ProfileDialog.ChangePassword },
                                        onChangePhone = { vm.activeDialog = ProfileDialog.ChangePhone },
                                        onTwoFactor = { vm.start2faAndShowDialog() },
                                        onDeleteAccount = { vm.activeDialog = ProfileDialog.DeactivateAccount }
                                    )
                                }
                            }
                        }
                    }
                }

                // Dialog host (replaces your BottomSheetSection if/else chain)
                ProfileDialogs(vm)
            }
        }
    }

    @Preview
    @Composable
    fun PersonalInfoSectionPreview(){
        PersonalInfoSection("Navid bashir" , ProfileVM())
    }

    @Composable
    fun PersonalInfoSection(
        fullName: String? = null ,
        vm: ProfileVM ,
        modifier: Modifier = Modifier
    ) {
        Box(modifier = modifier){

            if (!isMobile){
                CustomCard(modifier = Modifier
                    .matchParentSize()
                    .padding(top = 35.dp)
                    .background(
                        color = Color.White ,
                        shape = RoundedCornerShape(10.dp)
                    )
                ){}
            }

            val cModifier = if (!isMobile)
                Modifier.padding(start = 15.dp , end = 15.dp , bottom = 20.dp)
            else
                Modifier

            Column(
                modifier = cModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    contentAlignment =  Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )

                    Image(
                        modifier = Modifier.size(75.dp),
                        painter = painterResource(Res.drawable.account),
                        contentDescription = "profile pic avatar"
                    )
                }




                Spacer(modifier = Modifier.height(spaceBwFields))

                Text(
                    text = if (fullName.isNullOrEmpty())
                        LanguageManager.currentStrings.userProfile
                    else fullName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(spaceBwFields))

                ProfileInfoView(vm.profileData) {
                    vm.profileData.data?.email?.let {
                        vm.sendEmailVerification(onSuccess = {}, onError = {})
                    }
                }
            }

        }
    }
}

@Composable
private fun ProfileDialogs(vm: ProfileVM) {
    when (vm.activeDialog) {
        ProfileDialog.ChangeEmail -> {
            ChangeEmailDialog(
                email = vm.profileData.data?.email.orEmpty(),
                emailError = vm.emailError,
                onDismissRequest = { vm.activeDialog = null },
                onSubmitEmail = { email ->
                    vm.changeEmail(
                        email = email,
                        onSuccess = {
                            vm.profileData = vm.profileData.copy(
                                data = vm.profileData.data?.copy(email = email)
                            )
                            Utils.changeUserEmailLocally(email)
                            vm.activeDialog = null
                        }
                    )

                }
            )
        }

        ProfileDialog.ChangePassword -> {
            ChangePasswordDialogUI(
                onDismiss = { vm.activeDialog = null },
                onUpdateClick = { current, new, _ ->
                    vm.changePassword(current, new) {
                        vm.activeDialog = null
                    }
                }
            )

            /*ChangePasswordDialog(
                onDismissRequest = { vm.activeDialog = null },
                onSaveClick = { oldPassword, newPassword, _ ->
                    vm.changePassword(oldPassword, newPassword) {
                        vm.activeDialog = null
                    }
                }
            )*/
        }

        ProfileDialog.ChangePhone -> {
            vm.profileData.data?.userProfile?.nationalId?.let { nationalId ->
                ChangePhoneNumber(
                    errorText = null,
                    nationalId = nationalId,
                    onDismissRequest = { vm.activeDialog = null },
                    onMobileNumberChanged = { _ ->
                        vm.activeDialog = null
                        // refresh profile
                        val userId = LogInManager.getLoggedInUser()?.user?.id?.toString().orEmpty()
                        if (userId.isNotBlank()) vm.loadProfile(userId)

                        globalCoroutineScope.launch {
                            showSuccessMessage(LanguageManager.currentStrings.phoneNumberChangedSuccessfully)
                        }
                    }
                )
            } ?: run { vm.activeDialog = null }
        }

        ProfileDialog.SmsOtp -> {
            OtpDialog(
                phoneNumber = vm.smsMaskedPhone,
                onOtpEntered = { otp -> vm.verifySmsOtpAndOpenQr(otp) },
                onResendOtp = { vm.start2faAndShowDialog() },
                onClose = { vm.activeDialog = null },
                timeRemaining = vm.smsExpirySec,
                errorText = vm.otpError
            )
        }

        ProfileDialog.QrSetup -> {
            QrCodeDialog(
                otpError = vm.otpError,
                otpVerificationResponse = vm.otpVerificationResponse,
                onDismissRequest = { vm.activeDialog = null },
                onConfirm = { otp ->
                    vm.verifyTotpQrOtp(
                        otp = otp,
                        onSuccess = { vm.activeDialog = null }
                    )
                }
            )
        }

        ProfileDialog.DeactivateAccount -> {
            DeactivateAccountDialog(
                onDismiss = { vm.activeDialog = null },
                onConfirmDeactivate = {
                    vm.deActivateAccount(
                        userId = LogInManager.getLoggedInUser()?.user?.id.toString(),
                        onSuccess = {
                            vm.activeDialog = null
                            AppConstants.logoutAndNavigateToLoginScreen()
                        },
                        onError = {}
                    )
                }
            )
        }

        null -> Unit
    }
}