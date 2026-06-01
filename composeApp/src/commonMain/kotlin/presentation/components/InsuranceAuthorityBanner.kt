package presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.insurance_authority_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun InsuranceAuthorityBannerPreview() {
    InsuranceAuthorityBanner(modifier = Modifier)
}


@Composable
fun InsuranceAuthorityBanner(
    softLaunchEnabled : Boolean = false,
    modifier: Modifier
) {
    Column {

        if (softLaunchEnabled){
            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                text = LanguageManager.currentStrings.softLaunchMessage
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            Image(
                modifier = Modifier.width(100.dp).aspectRatio(2f),
                painter = painterResource(Res.drawable.insurance_authority_logo),
                contentDescription = null
            )

            Text(
                fontSize = if (isMobile) 12.sp else 15.sp,
                text = LanguageManager.currentStrings.insuranceAuthorityDesc
            )
        }
    }


}