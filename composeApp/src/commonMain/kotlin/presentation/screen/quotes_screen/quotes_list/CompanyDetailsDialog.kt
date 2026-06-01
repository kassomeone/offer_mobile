package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import models.ResponseTPL
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.MyCoilImage
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun CompanyDetailsDialog(
    quote: ResponseTPL,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = interactionModifier,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {

                MyCoilImage(
                    modifier = Modifier
                        .padding(5.dp)
                        .size(100.dp),
                    imageUrl =  quote.header.companyImage ,
                    contentDescription = "A picture of ${quote.header.companyName}",
                )

                Text(
                    modifier = Modifier.padding(5.dp),
                    text = if (LanguageManager.isEnglishLanguage())
                        quote.header.companyName
                    else
                        quote.header.companyNameAr.toString(),

                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.AppColor
                )

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth().padding(5.dp),
                    thickness = 2.dp
                )

                Item(quote.header.address.toString(), Icons.Default.LocationOn)
                Item(quote.header.email.toString(), Icons.Default.Email)
                Item(quote.header.helpLineNumber.toString(), Icons.Default.Phone)
                Item(quote.header.websiteLink.toString(), Icons.Default.MailOutline)

            }
        }
    }
}

@Composable
private fun Item(title: String, icon: ImageVector) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.padding(5.dp),
            imageVector = icon,
            contentDescription = "Location Icon",
            tint = AppColors.AppColor
        )

        Text(
            modifier = Modifier.padding(5.dp),
            text = title,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}