package presentation.screen.payment_status

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.ic_sadad_icon
import org.jetbrains.compose.resources.painterResource
import utils.AppColors.sadadColor
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.Utils
import utils.Utils.parseDateTime
import utils.language.language_manager.LanguageManager

@Composable
fun SadadInvoiceScreen(
    paymentId: String ,
    amount: Double?,
    date: String?,
    billerName : String = "Edaat",
    billerCode : String = "903"
) {
    val gray = Color(0xFF6E6E6E)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header / Logo
        Image(
            painter = painterResource(Res.drawable.ic_sadad_icon),
            contentDescription = null,
            modifier = Modifier.size(if (isMobile) 70.dp else 90.dp).padding(5.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = LanguageManager.currentStrings.sadadBillerDetails,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        val expireDate = date?.let {
            val dateTime = it.parseDateTime()
            "${dateTime?.first} ${dateTime?.second}"
        } ?: ""

        DetailRow(LanguageManager.currentStrings.billerName, billerName)
        DetailRow(LanguageManager.currentStrings.billerCode, billerCode)
        DetailRow(LanguageManager.currentStrings.sadadNumber, paymentId)
        DetailRow(LanguageManager.currentStrings.billAmount,
            amount?.toString() ?: LanguageManager.currentStrings.loading, true)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = buildAnnotatedString {
                append(LanguageManager.currentStrings.invoiceValidUntil)
                append(" ")
                withStyle(style = ParagraphStyle(textDirection = TextDirection.Ltr)) {
                    append(expireDate)
                }
            },
            color = sadadColor,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = LanguageManager.currentStrings.howToPayDescription,
            color = gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        PaymentStep(LanguageManager.currentStrings.sadadStep1)
        PaymentStep(LanguageManager.currentStrings.sadadStep2)
        PaymentStep(LanguageManager.currentStrings.sadadStep3)
        PaymentStep(LanguageManager.currentStrings.sadadStep4)
        PaymentStep(LanguageManager.currentStrings.sadadStep5)
    }
}

@Composable
fun DetailRow(label: String, value: String, isCurrency: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(30.dp)
    ) {

        Text(
            text = label,
            fontSize = 14.sp,
            modifier = Modifier.weight(weight = if (isMobile) 1f else if (isTablet) 0.3f else 0.2f)
        )

        val modifier = Modifier.weight(weight = if (isMobile) 1f else if (isTablet) 0.7f else 0.8f)
        if (isCurrency) {
            Utils.GetFormatedAmountCompose(
                input = value,
                fontWeight = FontWeight.Bold,
                contentAlignment = Alignment.CenterStart,
                amountTextSize = 18.sp,
                parentModifier = modifier
            )
        } else
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = modifier
            )

    }

    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun PaymentStep(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        color = sadadColor
    )

    Spacer(modifier = Modifier.height(6.dp))
}
