package presentation.testingFiles

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import isClient
import models.ResponseTPL
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.MyCoilImage
import presentation.screen.quotes_screen.quotes_list.CoverageType
import presentation.screen.quotes_screen.quotes_list.DeductibleValueCompose
import presentation.screen.quotes_screen.quotes_list.PriceCompose
import presentation.screen.quotes_screen.quotes_list.QuotesListViewModel
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.Utils
import utils.Utils.roundToTwoDecimals
import utils.language.language_manager.LanguageManager

@Preview
@Composable
fun TestForPreview(
    surplusApplied: Boolean = false,
    surplusAmount: Double? = null,
    isSharedQuote: Boolean = false,
    quote: ResponseTPL,
    selectedProductIndex: Int? = null,
    onQuoteSelected: (quote: ResponseTPL, selectedPercentageIndex: Int, view: Boolean) -> Unit,
    companyLogoClick: (quote: ResponseTPL) -> Unit = {},
    onCompare: () -> Unit = {},
    quoteWithLargestScore: Boolean = false,
    shouldShowCompareButton: Boolean,
    promoDiscount: QuotesListViewModel.PromoResponse?,
) {

    var selectedPercentageIndex by remember(selectedProductIndex) {
        mutableStateOf(selectedProductIndex ?: quote.products.lastIndex)
    }
    quote.selectedProductIndex = selectedPercentageIndex

    val selectedProduct = quote.products[selectedPercentageIndex]

    val modifier = if (!isSharedQuote && !quoteWithLargestScore) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.fillMaxWidth().border(
            2.dp, color = AppColors.AppColor, shape = CardDefaults.shape
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth().background(
            Transparent, shape = RoundedCornerShape(16.dp)
        ).padding(vertical = 10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        val isExpended = quote.isExpended.value

        Column(modifier = modifier.background(AppColors.cardBackgroundColor)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(all = 10.dp).align(Alignment.End)
            ) {
                val ratingText = quote.header.totalScore?.let {
                    if (it > 9) LanguageManager.currentStrings.recommended
                    else if (it > 8) LanguageManager.currentStrings.excellent
                    else if (it > 7) LanguageManager.currentStrings.veryGood
                    else if (it > 6) LanguageManager.currentStrings.good
                    else LanguageManager.currentStrings.satisfactory

                } ?: LanguageManager.currentStrings.satisfactory


                Text(
                    text = ratingText,
                    color = AppColors.AppColor,
                )

                Text(
                    text = quote.header.totalScore?.roundToTwoDecimals().toString(),
                    modifier = Modifier.clip(RoundedCornerShape(4.dp))
                        .background(AppColors.AppColor)
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    color = AppColors.TextColorOnAppColor,
                )

                if (shouldShowCompareButton)
                    Text(
                        text = LanguageManager.currentStrings.addToCompare,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(AppColors.AppColor)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                            .clickable { onCompare() },
                        color = AppColors.TextColorOnAppColor,
                    )
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Card(
                        modifier = Modifier.background(Transparent, RoundedCornerShape(4.dp)),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        MyCoilImage(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(White)
                                .clickable { companyLogoClick(quote) },
                            imageUrl = quote.header.companyImage
                        )
                    }

                    Text(
                        modifier = Modifier.weight(1f).padding(5.dp),
                        text = if (LanguageManager.isEnglishLanguage()) quote.header.companyName
                        else quote.header.companyNameAr.toString(),

                        style = MaterialTheme.typography.titleMedium
                    )
                }

                PriceCompose(
                    rowModifier = Modifier.align(Alignment.End),
                    surplusApplied = surplusApplied,
                    surplusAmount = surplusAmount,
                    selectedProduct = selectedProduct,
                    promoDiscount = promoDiscount,
                    quote = quote
                )

                promoDiscount?.data?.let {
                    Text(
                        text = LanguageManager.currentStrings.finalPricePromoHint,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = if (isMobile) 10.sp else if (isTablet) 12.sp else TextUnit.Unspecified
                        ),
                    )
                }

                if (quote.insuranceType == CoverageType.THIRD_PARTY && !isSharedQuote) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterHorizontally).clickable {
                            onQuoteSelected(quote, selectedPercentageIndex, true)
                        },
                        text = LanguageManager.currentStrings.viewPolicyDetails,
                        style = TextStyle(
                            color = AppColors.AppColor,
                            fontWeight = FontWeight.Normal,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }


                if (quote.insuranceType == CoverageType.COMPREHENSIVE || quote.insuranceType == CoverageType.THIRD_PARTY_PLUS) {
                    DeductibleValueCompose(
                        modifier = Modifier.fillMaxWidth(),
                        isSharedQuote = isSharedQuote,
                        options = quote.products,
                        selectedDeductibleValue = selectedPercentageIndex,
                        onMenuItemSelected = { selectedPercentageIndex = it }
                    )
                }

                CustomButton(
                    enabled = isClient || isSharedQuote,
                    text = if ((!isClient && isSharedQuote) || quote.insuranceType == CoverageType.THIRD_PARTY) LanguageManager.currentStrings.next
                    else LanguageManager.currentStrings.viewPolicyDetails,

                    onClick = {
                        onQuoteSelected(
                            quote,
                            selectedPercentageIndex,
                            quote.insuranceType == CoverageType.COMPREHENSIVE
                        )
                    },
                    modifier = Modifier.fillMaxWidth().clip(shape = RectangleShape)
                )

                /*if (shouldShowCompareButton)
                    CustomButton(
                        modifier = Modifier.fillMaxWidth().clip(shape = RectangleShape),
                        text = LanguageManager.currentStrings.addToCompare,
                        onClick = { onCompare() }
                    )*/
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(AppColors.tabBackgroundColor)
            ) {

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Row(
                        Modifier.clickable {
                            quote.isExpended.value = !isExpended
                        }) {

                        Text(
                            modifier = Modifier.weight(1f),
                            text = LanguageManager.currentStrings.totalDiscount
                        )

                        val totalDiscount =
                            selectedProduct?.discount?.sumOf { it.priceValue } ?: 0.0

                        Utils.GetFormatedAmountCompose(
                            totalDiscount, fontWeight = FontWeight.Normal
                        )

                        Icon(
                            if (quote.isExpended.value) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown",
                            /*modifier = Modifier.clickable {
                                quote.isExpended.value = !isExpended
                            }*/
                        )
                    }

                    if (quote.isExpended.value) {
                        selectedProduct?.discount?.let { discounts ->
                            discounts.forEach { discount ->

                                Row(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = if (LanguageManager.isEnglishLanguage()) {
                                            discount.priceNameEn ?: ""
                                        } else {
                                            discount.priceNameAr ?: ""
                                        }
                                    )

                                    Utils.GetFormatedAmountCompose(
                                        discount.priceValue, fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

}