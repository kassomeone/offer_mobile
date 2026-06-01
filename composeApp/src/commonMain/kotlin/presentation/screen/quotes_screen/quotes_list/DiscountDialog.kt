package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import expect_actual.copyToClipboard
import kotlinx.coroutines.delay
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.baseline_content_copy_24
import offer.composeapp.generated.resources.checked_tick_svgrepo_com
import offer.composeapp.generated.resources.ic_reward
import org.jetbrains.compose.resources.painterResource
import utils.AppColors
import utils.Utils.roundToTwoDecimals
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds

@Composable
fun DiscountDialog(
    promoCode: QuotesListViewModel.PromoResponse?,
    onDismiss: () -> Unit,
    onCopyClick: () -> Unit
) {

    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        delay(2.seconds)
        copied = false
    }
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {

            // Close icon
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.Black,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clickable { onDismiss() }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {

                Spacer(Modifier.height(8.dp))

                // Icon circle
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEFF4FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_reward),
                        colorFilter = ColorFilter.tint(AppColors.AppColor),
                        contentDescription = "Copy",
                        modifier = Modifier
                            .size(30.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = LanguageManager.currentStrings.congratulations,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = LanguageManager.currentStrings.youHaveReceivedASpecialDiscount,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))

                val thirdPartyPercentage = 2.0
                val comprehensivePercentage = 15.0
                promoCode?.data?.forEach { promoCode ->

                    val isPercentage = promoCode.discountType == "percentage"
                    val promoValue = promoCode.discountValue

                    val amountOrPercent = when(promoCode.insuranceType){
                        "1"->{
                            if (isPercentage) "${thirdPartyPercentage.calCalculatePercentage(promoValue)}%"
                                else promoCode.discountValue.roundToTwoDecimals().toString()
                        }
                        else->{
                            if (isPercentage) "${comprehensivePercentage.calCalculatePercentage(promoValue)}%"
                            else promoCode.discountValue.roundToTwoDecimals().toString()
                        }
                        /*else ->{
                            if (isPercent) "${Utils.calculatePercentage(50.0,2.0)} %"
                            else promoCode.discountValue.roundToTwoDecimals().toString()
                        }*/
                    }

                    val label = when(promoCode.insuranceType){
                        "1"->{ LanguageManager.currentStrings.thirdParty }
                        "2"->{ LanguageManager.currentStrings.comprehensive }
                        else ->{ "Third party plus" }
                    }

                    if (promoCode.insuranceType in listOf("1" , "2")){
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = amountOrPercent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = " (${label})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = LanguageManager.currentStrings.offOnYourNextOrder,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.AppColor
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = LanguageManager.currentStrings.commissionDescription,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))

                // Promo code box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF5F7FB))
                        .padding(12.dp)
                ) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        text = LanguageManager.currentStrings.promoCode,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = promoCode?.data?.get(0)?.promoCode.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )

                        val icon = if (copied)
                            Res.drawable.checked_tick_svgrepo_com
                        else
                            Res.drawable.baseline_content_copy_24

                        Image(
                            painter = painterResource(icon),
                            colorFilter = ColorFilter.tint(AppColors.AppColor),
                            contentDescription = "Copy",
                            modifier = Modifier
                                .size(20.dp)
                                .clickable {
                                    copied = true
                                    copyToClipboard(promoCode?.data?.get(0)?.promoCode.toString())
                                    onCopyClick()
                                }
                        )
                    }
                }
            }
        }
    }
}

private fun Double.calCalculatePercentage(percentageToCalculate : Double) = ((percentageToCalculate/this)*100f).roundToTwoDecimals()
