package presentation.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import models.user.ProfileResponse
import presentation.components.CustomCard
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun ProfileInfoViewPreview() {
    val profileViewModel: ProfileVM = remember { ProfileVM() }

    ProfileInfoView(profileViewModel.profileData)
}

@Composable
fun ProfileInfoView(profileData: ProfileResponse, onVerifyEmail: () -> Unit = {}) {

    CustomCard(
        elevation = CardDefaults.cardElevation(if (isMobile) 4.dp else 1.dp)
    ) {
        Column(
            Modifier.fillMaxWidth()
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.padding(10.dp)) {

                Text(
                    text = LanguageManager.currentStrings.personalInfo,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.weight(1f).padding(vertical = 5.dp)
                )

                val isVerified = profileData.data?.activeEmail == true
                val title = if (isVerified) LanguageManager.currentStrings.verifiedMember
                else LanguageManager.currentStrings.verifyEmail

                val bgColor = if (isVerified) AppColors.AppColor.copy(alpha = 0.3f)
                else Color.Red.copy(alpha = 0.3f)

                val textColor = if (isVerified) AppColors.AppColor
                else Color.Red

                Text(
                    text = title,
                    modifier = Modifier.background(
                        color = bgColor,
                        shape = CircleShape
                    ).clickable(enabled = !isVerified) {
                        onVerifyEmail()
                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    textAlign = TextAlign.End
                )
            }

            HorizontalDivider(Modifier.fillMaxWidth())
            ProfileItem(
                rowModifier = Modifier.weight(1f),
                title = LanguageManager.currentStrings.email,
                value = profileData.data?.email ?: "-"
            )

            HorizontalDivider(Modifier.fillMaxWidth())
            ProfileItem(
                rowModifier = Modifier.weight(1f),
                title = LanguageManager.currentStrings.mobile,
                value = profileData.data?.userProfile?.mobileNumber ?: "-"
            )

            HorizontalDivider(Modifier.fillMaxWidth())
            ProfileItem(
                rowModifier = Modifier.weight(1f),
                title = LanguageManager.currentStrings.nationalId,
                value = profileData.data?.userProfile?.nationalId ?: "-"
            )

            val active = if (profileData.data?.userProfile?.active == true) {
                LanguageManager.currentStrings.active
            } else {
                LanguageManager.currentStrings.inactive
            }

            HorizontalDivider(Modifier.fillMaxWidth())
            ProfileItem(
                rowModifier = Modifier.weight(1f),
                title = LanguageManager.currentStrings.status,
                value = active,
                statusRow = true
            )

        }
    }


}

@Composable
private fun ProfileItem(
    rowModifier: Modifier = Modifier,
    title: String,
    value: String,
    statusRow: Boolean = false
) {
    Row(Modifier.padding(10.dp)) {

        Text(
            text = title,
            color = Color.Gray
        )

        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            if (statusRow) {
                val bgColor = if (value == LanguageManager.currentStrings.active) {
                    AppColors.ToastSuccess
                } else Color.Red

                Text(
                    text = "",
                    modifier = Modifier.size(10.dp)
                        .background(color = bgColor, shape = CircleShape),
                    textAlign = TextAlign.End
                )

                Spacer(Modifier.width(5.dp))

            }


            Text(
                text = value,
                modifier = Modifier,
                textAlign = TextAlign.End
            )
        }


    }
}
