package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import isClient
import models.Benefit
import models.Product
import models.ResponseTPL
import org.jetbrains.compose.ui.tooling.preview.Preview
import presentation.components.CustomButton
import presentation.components.CustomCard
import presentation.components.MyCoilImage
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.Utils
import utils.Utils.openInWebView
import utils.Utils.roundToTwoDecimals
import utils.language.language_manager.LanguageManager
import utils.language.language_manager.LanguageManager.isEnglishLanguage

@Preview
@Composable
fun QuoteCardForKiosk(
    surplusApplied: Boolean = false,
    surplusAmount: Double? = null,
    isSharedQuote: Boolean = false,
    quote: ResponseTPL = ResponseTPL(),
    selectedProductIndex: Int? = null,
    onCompare: () -> Unit = {},
    companyLogoClick: (quote: ResponseTPL) -> Unit,
    onQuoteSelected: (quote: ResponseTPL, selectedPercentageIndex: Int, view: Boolean) -> Unit = { responseTPL, i: Int, b: Boolean -> },
    quoteWithLargestScore: Boolean = false,
    shouldShowCompareButton: Boolean,
    promoDiscount: QuotesListViewModel.PromoResponse?,
) {

    var selectedPercentageIndex by remember(selectedProductIndex) {
        mutableStateOf(selectedProductIndex ?: quote.products.lastIndex)
    }
    quote.selectedProductIndex = selectedPercentageIndex

    val selectedProduct = quote.products[selectedPercentageIndex]

    var showLessFreeCover by remember { mutableStateOf(true) }
    var showLessAdditional by remember { mutableStateOf(true) }

    val freeCovers = selectedProduct
        ?.benefits
        ?.filterNotNull()
        ?.filter { it.benefitPrice == 0.0 }
        ?: emptyList()

    val additionalCovers = selectedProduct
        ?.benefits
        ?.filterNotNull()
        ?.filter { it.benefitPrice > 0.0 }
        ?: emptyList()

    val modifier = if (!isSharedQuote && !quoteWithLargestScore) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.fillMaxWidth().border(
            2.dp, color = AppColors.AppColor, shape = CardDefaults.shape
        )
    }

    CustomCard {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            HeaderSection(quote,shouldShowCompareButton) { onCompare() }

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            ) {
                Card(
                    modifier = Modifier.background(Transparent, RoundedCornerShape(4.dp)),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    MyCoilImage(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { companyLogoClick(quote) }
                            .background(White),
                        imageUrl =  quote.header.companyImage ,
                        contentDescription = "A picture of ${quote.header.companyName}"
                    )
                }

                Row(Modifier.weight(1f)) {

                    if (freeCovers.isNotEmpty()) {
                        // Insurance Covers Free Section
                        InsuranceSection(
                            title = LanguageManager.currentStrings.whatIsCoveredQuestionMark,
                            items = if (showLessFreeCover) freeCovers.take(2) else freeCovers,
                            showLess = showLessFreeCover,
                            onToggleShowLess = { showLessFreeCover = !showLessFreeCover },
                            showMoreLessToggle = freeCovers.size > 2
                        )
                    }


                    if (additionalCovers.isNotEmpty()) {
                        // Additional Coverages Section
                        InsuranceSection(
                            title = LanguageManager.currentStrings.additionalCoverages,
                            items = if (showLessAdditional) additionalCovers.take(2) else additionalCovers,
                            showLess = showLessAdditional,
                            onToggleShowLess = { showLessAdditional = !showLessAdditional },
                            showMoreLessToggle = freeCovers.size > 2

                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* QuoteInfoSection()

             Spacer(modifier = Modifier.height(24.dp))*/

            DiscountAndDeductibleSection(
                quote = quote,
                selectedProduct = selectedProduct,
                selectedPercentageIndex = selectedPercentageIndex,
                isSharedQuote = isSharedQuote,
                onMenuItemSelected = {
                    selectedPercentageIndex = it
                }
            )

            PriceAndSelectButton(
                promoDiscount = promoDiscount,
                quote = quote,
                selectedProduct = selectedProduct,
                surplusApplied = surplusApplied,
                surplusAmount = surplusAmount,
                isSharedQuote = isSharedQuote
            ) {
                onQuoteSelected(quote, selectedPercentageIndex, false)
            }


            // Terms & Conditions
            TermsAndConditionsSection(quote)
        }
    }
}

@Composable
fun PriceAndSelectButton(
    promoDiscount: QuotesListViewModel.PromoResponse?,
    quote: ResponseTPL,
    selectedProduct: Product?,
    surplusApplied: Boolean,
    surplusAmount: Double? = null,
    isSharedQuote: Boolean = false,
    onQuoteSelected: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spaceBwFields)
    ) {

        PriceCompose(
            rowModifier = Modifier.weight(1f),
            surplusApplied = surplusApplied,
            surplusAmount = surplusAmount,
            selectedProduct = selectedProduct,
            promoDiscount = promoDiscount,
            quote = quote
        )

        CustomButton(
            enabled = isClient || isSharedQuote,
            text = LanguageManager.currentStrings.select,
            onClick = {
                onQuoteSelected()
            },
            modifier = Modifier.clip(shape = RectangleShape)
        )

    }
}

@Composable
fun DiscountAndDeductibleSection(
    quote: ResponseTPL,
    selectedProduct: Product?,
    selectedPercentageIndex: Int,
    isSharedQuote: Boolean = true,
    onMenuItemSelected: (Int) -> Unit
) {

    val isExpended = quote.isExpended.value

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spaceBwFields)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(1f)
        ) {
            selectedProduct?.discount?.let { discounts ->

                val discountList = if (isExpended) discounts else discounts.take(2)

                discountList.forEach { discount ->

                    val title = if (isEnglishLanguage()) {
                        discount.priceNameEn ?: ""
                    } else {
                        discount.priceNameAr ?: ""
                    }

                    Row(modifier = Modifier.padding(10.dp)) {

                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = AppColors.AppColor
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            modifier = Modifier,
                            text = "$title - "
                        )

                        Utils.GetFormatedAmountCompose(
                            input = discount.priceValue,
                            fontWeight = FontWeight.Bold,
                            textColor = AppColors.AppColor,
                            iconTint = AppColors.AppColor
                        )
                    }
                }

                if (discounts.size > 2) {
                    // Show More/Less Button
                    Row(
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = AppColors.AppColor,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { quote.isExpended.value = !isExpended }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 0.dp, horizontal = 10.dp),
                            text = if (!isExpended) LanguageManager.currentStrings.showMore else LanguageManager.currentStrings.showLess,
                            fontSize = 14.sp,
                            color = AppColors.AppColor
                        )
                    }
                }
            }
        }

        if (quote.insuranceType == CoverageType.COMPREHENSIVE ||
            quote.insuranceType == CoverageType.THIRD_PARTY_PLUS
        ) {
            DeductibleValueCompose(
                isSharedQuote = isSharedQuote,
                options = quote.products,
                selectedDeductibleValue = selectedPercentageIndex,
                onMenuItemSelected = onMenuItemSelected
            )
        }
    }
}

@Composable
fun HeaderSection(quote: ResponseTPL, shouldShowCompareButton: Boolean, onCompare: () -> Unit) {

    val title = if (isEnglishLanguage())
        quote.header.companyName
    else
        quote.header.companyNameAr.toString()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .padding(vertical = 0.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            color = AppColors.AppColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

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
            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(AppColors.AppColor)
                .padding(10.dp),
            color = AppColors.TextColorOnAppColor,
        )

        if (shouldShowCompareButton){
            CustomButton(
                text = LanguageManager.currentStrings.addToCompare,
                onClick = { onCompare() }
            )
        }

    }
}

@Composable
fun RowScope.InsuranceSection(
    title: String,
    items: List<Benefit>,
    showLess: Boolean,
    onToggleShowLess: () -> Unit,
    showMoreLessToggle: Boolean
) {
    Column(
        modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
    ) {
        // Section Title
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Items List
        items.forEach { item ->
            val title = if (isEnglishLanguage()) {
                item.benefitNameEn
            } else {
                item.benefitNameAr
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                if (item.benefitPrice == 0.0) {
                    CoverageItem(title.toString())
                } else {
                    CheckboxItem(
                        isEnabled = isClient,
                        item.benefitId,
                        label = title.toString(),
                        price = "${item.benefitPrice}",
                        checked = item.isSelected.value,
                        onCheckedChange = { checked, id ->
                            item.isSelected.value = !item.isSelected.value
                        }
                    )
                }
            }
        }

        if (showMoreLessToggle) {
            // Show More/Less Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = AppColors.AppColor,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onToggleShowLess() }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    text = if (showLess) LanguageManager.currentStrings.showMore else LanguageManager.currentStrings.showLess,
                    fontSize = 14.sp,
                    color = AppColors.AppColor
                )

                /*Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = if (showLess) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (showLess) "Show more" else "Show less",
                    tint = Color.Blue,
                    modifier = Modifier.size(20.dp)
                )*/
            }
        }
    }
}

/*@Composable
fun QuoteInfoSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Note 1
        Text(
            buildAnnotatedString {
                append("1. Quote is based on estimated value ")
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2196F3)
                    )
                ) {
                    append("*¥ 55200*")
                }
            },
            fontSize = 14.sp
        )
    }
}*/

@Composable
fun TermsAndConditionsSection(quote: ResponseTPL) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            modifier = Modifier.clickable {
                val link = if (isEnglishLanguage())
                    quote.header.termsAndConditions.toString()
                else
                    quote.header.termsAndConditionsAr.toString()

                link.openInWebView(
                    showLogo = true,
                    title = LanguageManager.currentStrings.termsAndConditions
                )
            },
            text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = AppColors.AppColor,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(LanguageManager.currentStrings.termsAndConditions)
                }
            },
            fontSize = 14.sp
        )
    }
}