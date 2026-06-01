package presentation.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import presentation.components.CustomCard
import utils.AppColors
import utils.language.language_manager.LanguageManager


@Preview
@Composable
fun Preview(){ AccountSettingsScreen() }

@Composable
fun AccountSettingsScreen(
    modifier: Modifier = Modifier,
    onChangeEmail: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onChangePhone: () -> Unit = {},
    onTwoFactor: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
) {
    val pageBg = MaterialTheme.colorScheme.surface
    val divider = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
    val chevronTint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(pageBg)
            //.padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Text(
            text = LanguageManager.currentStrings.accountSettings,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            ),
            modifier = Modifier.padding(start = 4.dp, bottom = 5.dp , top = 10.dp)
        )

        SettingsCard {
            SettingsRow(
                icon = Icons.Default.Email,
                iconBg = Color(0xFFEAF2FF),
                iconTint = AppColors.AppColor,
                title = LanguageManager.currentStrings.changeEmail,
                onClick = onChangeEmail,
                chevronTint = chevronTint
            )
            HorizontalDivider(color = divider, thickness = 1.dp, modifier = Modifier.padding(start = 58.dp))
            SettingsRow(
                icon = Icons.Default.Lock,
                iconBg = Color(0xFFEAF2FF),
                iconTint = AppColors.AppColor,
                title = LanguageManager.currentStrings.changePassword,
                onClick = onChangePassword,
                chevronTint = chevronTint
            )
            HorizontalDivider(color = divider, thickness = 1.dp, modifier = Modifier.padding(start = 58.dp))
            SettingsRow(
                icon = Icons.Default.Smartphone,
                iconBg = Color(0xFFE9FBF4),
                iconTint = Color(0xFF1FA971),
                title = LanguageManager.currentStrings.changePhone,
                onClick = onChangePhone,
                chevronTint = chevronTint
            )
            HorizontalDivider(color = divider, thickness = 1.dp, modifier = Modifier.padding(start = 58.dp))
            SettingsRow(
                icon = Icons.Default.VerifiedUser,
                iconBg = Color(0xFFFFF1E6),
                iconTint = Color(0xFFFF8A2A),
                title = LanguageManager.currentStrings.twoFAuthentication,
                onClick = onTwoFactor,
                chevronTint = chevronTint
            )
        }

        Spacer(Modifier.height(14.dp))

        SettingsCard {
            SettingsRow(
                icon = Icons.Default.DeleteOutline,
                iconBg = Color(0xFFFFE9EA),
                iconTint = Color(0xFFE53935),
                title = LanguageManager.currentStrings.deleteAccount,
                titleColor = Color(0xFFE53935),
                onClick = onDeleteAccount,
                chevronTint = chevronTint
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = LanguageManager.currentStrings.deleteAccountDes,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
        )
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    CustomCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }

    /*Surface(
        modifier = modifier.fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.background),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }*/
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    chevronTint: Color,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    // Row height + padding tuned to resemble your screenshot
    val rowHeight = 56.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(rowHeight),
        color = Color.Transparent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = titleColor
                ),
                modifier = Modifier.weight(1f)
            )

            Icon(
                modifier = Modifier.rotate(if (LanguageManager.isEnglishLanguage()) 0f else 180f),
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = chevronTint
            )
        }
    }
}