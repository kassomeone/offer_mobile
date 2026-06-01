package presentation.screen.quotes_screen.payment_form

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.hand_point_up
import org.jetbrains.compose.resources.painterResource
import presentation.components.AddErrorText
import presentation.components.CustomOutlinedTextField
import presentation.components.DashedBorderCard
import presentation.components.IconType
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.PromoResponse
import presentation.screen.quotes_screen.quotes_list.CoverageType
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.getDiscountValue
import utils.Utils.roundToTwoDecimals
import utils.language.language_manager.LanguageManager

@Composable
fun Invoice(
    reviewInsuranceViewModel: ReviewInsurancePolicyViewModel,
    modifier: Modifier = Modifier
) {

    LaunchedEffect(Unit) {
        mainQuoteViewModel.promoCodeResponse?.let {
            reviewInsuranceViewModel.couponValue = it.data?.get(0)?.promoCode.toString()
            reviewInsuranceViewModel.couponValueError = null
            reviewInsuranceViewModel.promoCodeResponse = PromoResponse(
                success = it.success,
                message = it.message,
                data = it.data?.get(0)
            )
        }
    }


    Column(modifier) {

/*
        val modifier = if (isMobile)
            Modifier.fillMaxWidth()
        else Modifier
*/

        DashedBorderCard(
            modifier = Modifier,
            bgColor = Color.White
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                /*Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = modifier
                ) {
                    Card(
                        modifier = Modifier.padding(4.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        KamelImage(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            resource = asyncPainterResource(data = reviewInsuranceViewModel.selectedQuote.header.companyImage),
                            contentScale = ContentScale.Crop,
                            contentDescription = "A picture of ${reviewInsuranceViewModel.selectedQuote.header.companyName}",
                            onLoading = { CircularProgressIndicator() }
                        )
                    }

                    Utils.GetFormatedAmountCompose(
                        input = reviewInsuranceViewModel.invoiceResponse.preInvoice?.subTotal
                            ?: 0.0,
                        fontWeight = FontWeight.Bold
                    )
                }*/

                Text(
                    text = LanguageManager.currentStrings.summeryDetails,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))
                reviewInsuranceViewModel.invoiceResponse.preInvoice?.let {

                    val promoDiscount =
                        reviewInsuranceViewModel.promoCodeResponse?.data?.getDiscountValue(it.subTotal)
                            ?: 0.0

                    if (promoDiscount > 0) {
                        reviewInsuranceViewModel.couponValueSuccessMessage =
                            LanguageManager.currentStrings.promoCodeSuccessMessage(
                                promoDiscount.roundToTwoDecimals().toString()
                            )
                    } else
                        reviewInsuranceViewModel.couponValueSuccessMessage = null

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                    ) {

                        Text(
                            text = LanguageManager.currentStrings.policyPriceAmount,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )


                        Utils.GetFormatedAmountCompose(
                            input = it.subTotal,
                            fontWeight = FontWeight.Bold,
                            amountTextSize = 18.sp,
                            parentModifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)

                    PolicyRow(
                        LanguageManager.currentStrings.basicPremium,
                        it.basicPremium.toString()
                    )

                    if (!it.benefitsObject.isNullOrEmpty()) {
                        it.benefitsObject.forEach { it2 ->
                            if (it2.benefitPrice > 0.0) {
                                PolicyRow(
                                    if (LanguageManager.isEnglishLanguage()) it2.benefitNameEn.toString() else it2.benefitNameAr.toString(),
                                    it2.benefitPrice.toString()
                                )
                            }
                        }
                    }

                    it.discountsObject?.let { discountsObjects ->

                        discountsObjects.forEach { discount ->
                            if (discount.priceValue > 0.0) {
                                PolicyRow(
                                    if (LanguageManager.isEnglishLanguage()) discount.priceNameEn.toString() else discount.priceNameAr.toString(),
                                    discount.priceValue.toString()
                                )
                            }
                        }

                    }

                    if (promoDiscount > 0) {
                        PolicyRow(
                            LanguageManager.currentStrings.offerDiscount,
                            promoDiscount.toString()
                        )
                    }


                    val subTotal = if (promoDiscount > 0.0) {
                        it.subTotal - promoDiscount
                    } else
                        it.subTotal

                    if (subTotal > 0.0) {
                        PolicyRow(
                            LanguageManager.currentStrings.subTotal,
                            subTotal.toString()
                        )
                    }

                    val vat = if (promoDiscount > 0) {
                        Utils.calculatePercentage(15.0, it.subTotal - promoDiscount)
                    } else it.totalVat


                    if (vat > 0.0) {
                        PolicyRow(
                            "${LanguageManager.currentStrings.VAT}(${AppConstants.VAT_PERCENTAGE})",
                            vat.toString(), false
                        )
                    }
                    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val totalWithVat = if (promoDiscount > 0) {
                        subTotal + vat
                    } else
                        it.totalAmountWithVat

                    Row(
                        modifier = Modifier.conditionalFillMaxWidth(isMobile),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = LanguageManager.currentStrings.totalAmount,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )

                        Utils.GetFormatedAmountCompose(
                            input = totalWithVat.toString(),
                            fontWeight = FontWeight.Bold,
                            amountTextSize = 18.sp,
                            parentModifier = Modifier.weight(1f)
                        )
                    }

                    /*it.surplusAmount?.let { surplus ->
                        if (surplus > 0.0) {
                            PolicyRow(
                                LanguageManager.currentStrings.surplusAmount,
                                surplus.toString(),
                                Color.Black
                            )


                            HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            val payableAmount = if (promoDiscount > 0) {
                                totalWithVat - surplus
                            } else
                                it.payableAmount ?: 0


                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = LanguageManager.currentStrings.pay,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )

                                Utils.GetFormatedAmountCompose(
                                    input = payableAmount.toString(),
                                    fontWeight = FontWeight.Bold,
                                    amountTextSize = 18.sp
                                )

                            }

                        }
                    }*/

                    Text(
                        text = LanguageManager.currentStrings.includesAllFeesAndTaxes(
                            if (reviewInsuranceViewModel.selectedQuote.insuranceType == CoverageType.THIRD_PARTY)
                                AppConstants.TPL_COMMISSION else AppConstants.COMP_COMMISSION
                        ),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        if (reviewInsuranceViewModel.userDataValidate) {


            Spacer(modifier = Modifier.height(spaceBwFields))

            Card(
                modifier = Modifier.padding(4.dp).fillMaxWidth(),
                elevation = CardDefaults.cardElevation(1.dp),
                shape = RoundedCornerShape(4.dp)
            ) {
                Column(
                    Modifier
                        .background(AppColors.cardBackgroundColor)
                        .padding(10.dp)
                        .fillMaxWidth()
                ) {

                    Text(
                        text = LanguageManager.currentStrings.promoCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    CustomOutlinedTextField(
                        outlinedBoxModifier = Modifier.conditionalFillMaxWidth(isMobile),
                        enabled = reviewInsuranceViewModel.promoCodeResponse == null,
                        value = reviewInsuranceViewModel.couponValue,
                        onValueChange = {
                            reviewInsuranceViewModel.couponValue = it
                            reviewInsuranceViewModel.couponValueError =
                                if (reviewInsuranceViewModel.couponValue.isEmpty())
                                    LanguageManager.currentStrings.promoCodeIsRequired
                                else
                                    null
                        },
                        trailingIcon = IconType.CustomButton(
                            modifier = Modifier.padding(end = 10.dp),
                            shapeRadius = 4.dp,
                            onClick = { applyPromoCode(reviewInsuranceViewModel) },
                            indicatorCompose = {
                                mainQuoteViewModel.promoCodeResponse?.let {
                                    val promoYetToApply = reviewInsuranceViewModel.promoCodeResponse == null
                                    val samePromo = reviewInsuranceViewModel.couponValue == it.data?.get(0)?.promoCode.toString()

                                    if (promoYetToApply && samePromo)
                                        PulseDot()
                                }
                            },
                            text = if (reviewInsuranceViewModel.promoCodeResponse == null)
                                LanguageManager.currentStrings.applyText
                            else
                                LanguageManager.currentStrings.remove
                        ),
                        singleLine = true,
                        label = LanguageManager.currentStrings.promoCode,
                        placeholder = LanguageManager.currentStrings.promoCode,
                        modifier = Modifier
                    )



                    reviewInsuranceViewModel.couponValueError?.let {
                        AddErrorText(it)
                    }

                    reviewInsuranceViewModel.couponValueSuccessMessage?.let {
                        Text(
                            text = it,
                            color = AppColors.ToastSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(start = 8.dp),
                            textAlign = TextAlign.Start
                        )
                    }


                }
            }


        }

    }

}

fun applyPromoCode(reviewInsuranceViewModel : ReviewInsurancePolicyViewModel){
    if (reviewInsuranceViewModel.promoCodeResponse == null) {
        if (reviewInsuranceViewModel.couponValue.isEmpty()) {
            reviewInsuranceViewModel.couponValueError =
                LanguageManager.currentStrings.promoCodeIsRequired
        } else {
            policyHolderData.data?.referenceNo?.let {
                reviewInsuranceViewModel.verifyPromoCode(
                    reviewInsuranceViewModel.couponValue, it
                )
            }
        }
    } else {
        reviewInsuranceViewModel.couponValue = ""
        reviewInsuranceViewModel.promoCodeResponse = null
    }
}
@Composable
fun PulseDot(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Image(
        painter = painterResource(Res.drawable.hand_point_up),
        contentDescription = null,
        colorFilter = ColorFilter.tint(AppColors.sadadColor),
        modifier = modifier
            .size(20.dp)
            .scale(scale)
    )
}


@Composable
fun PolicyRow(title: String = "test", value: String = "test", showDivider: Boolean = true) {

    Row(
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val titleModifier = Modifier.weight(1f)
        val valueModifier = Modifier
        val textAlign = if (isMobile) TextAlign.Start else TextAlign.Start

        Text(
            modifier = Modifier.padding(end = 10.dp)
                .then(titleModifier),
            text = title,
            fontSize = 14.sp,
            color = Color.Gray
        )

        Utils.GetFormatedAmountCompose(
            input = value,
            parentModifier = valueModifier
        )
    }

    if (showDivider)
        HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
}