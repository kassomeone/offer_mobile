package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import isClient
import models.ResponseTPL
import presentation.components.CustomButton
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.MyCoilImage
import presentation.components.verticalColumnScrollbar
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.AppConstants
import utils.Utils
import utils.Utils.openInWebView
import utils.language.language_manager.LanguageManager


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceDetailSheet(
    onDismiss: () -> Unit,
    onBuyPolicy: () -> Unit,
    quote: ResponseTPL,
    selectedProductIndex: Int,
    surplusApplied: Boolean,
    surplusAmount: Double? = null,
    promoDiscount: QuotesListViewModel.PromoResponse?
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        val scrollState = rememberScrollState()

        Column(
            modifier = interactionModifier.fillMaxWidth().padding(
                    start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp
                )
        ) {

            val totalItems = quote.products[selectedProductIndex]?.benefits?.size ?: 0

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth().verticalColumnScrollbar(scrollState)
                    .verticalScroll(scrollState) then (if (totalItems >= 10) {
                    Modifier.weight(1f)
                } else {
                    Modifier
                })
            ) {

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        modifier = Modifier.padding(4.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RectangleShape
                    ) {
                        MyCoilImage(
                            modifier = Modifier.size(50.dp).clip(RectangleShape),
                            imageUrl = quote.header.companyImage,
                            contentDescription = "A picture of ${quote.header.companyName}",
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (LanguageManager.isEnglishLanguage()) quote.header.companyName
                            else quote.header.companyNameAr.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Text(
                            modifier = Modifier.clickable {
                                val link =
                                    if (LanguageManager.isEnglishLanguage()) quote.header.termsAndConditions.toString()
                                    else quote.header.termsAndConditionsAr.toString()

                                link.openInWebView(
                                    showLogo = true,
                                    title = LanguageManager.currentStrings.termsAndConditions
                                )

                            },
                            text = LanguageManager.currentStrings.termsAndConditions,
                            fontSize = 11.sp,
                            color = AppColors.AppColor
                        )
                    }

                    PriceCompose(
                        rowModifier = Modifier,
                        surplusApplied = surplusApplied,
                        surplusAmount = surplusAmount,
                        selectedProduct = quote.products[selectedProductIndex],
                        promoDiscount = promoDiscount,
                        quote = quote,
                        normalAmountSize = 10.sp,
                        discountAmountSize = 12.sp
                    )
                }


                Spacer(modifier = Modifier.height(spaceBwFields * 2))
                // Coverage Section
                Text(
                    text = LanguageManager.currentStrings.whatIsCoveredQuestionMark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                quote.products[selectedProductIndex]?.benefits?.forEach { benefit ->
                    if (benefit?.benefitPrice == 0.0) CoverageItem(
                        if (LanguageManager.isEnglishLanguage()) benefit.benefitNameEn
                        else benefit.benefitNameAr.toString()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                quote.products[selectedProductIndex]?.benefits?.let { benefits ->

                    val foundAtLeastOne =
                        benefits.any { benefit -> benefit != null && benefit.benefitPrice > 0.0 }

                    if (foundAtLeastOne) {
                        // Additional Coverages
                        Text(
                            text = LanguageManager.currentStrings.additionalCoverages,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        benefits.forEach { benefit ->
                            if (benefit != null && benefit.benefitPrice > 0.0) {
                                CheckboxItem(
                                    isEnabled = isClient,
                                    benefit.benefitId,
                                    label = if (LanguageManager.isEnglishLanguage()) {
                                        benefit.benefitNameEn
                                    } else {
                                        benefit.benefitNameAr ?: ""
                                    },
                                    price = "${benefit.benefitPrice}",
                                    checked = benefit.isSelected.value,
                                    onCheckedChange = { _, _ ->
                                        benefit.isSelected.value = !benefit.isSelected.value
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier)

            // Buy Policy Button
            CustomButton(
                enabled = isClient,
                onClick = { onBuyPolicy() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shapeRadius = 8.dp,
                text = LanguageManager.currentStrings.buyPolicy
            )

            TextButton(onClick = { onDismiss() }) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    text = LanguageManager.currentStrings.cancel,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }


    }
}

@Composable
fun CoverageItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Check, contentDescription = null, tint = Color.Gray
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            modifier = Modifier.weight(1f), text = text, fontSize = 14.sp, color = Color.Gray
        )
    }
}

@Composable
fun CheckboxItem(
    isEnabled: Boolean,
    benefit: String,
    label: String,
    price: String,
    checked: Boolean,
    onCheckedChange: (Boolean, String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable {
            if (isEnabled) onCheckedChange(!checked, benefit)
        }) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Checkbox(
                modifier = Modifier.size(32.dp),
                enabled = isEnabled,
                checked = checked,
                onCheckedChange = {
                    onCheckedChange(it, benefit)
                },
                colors = AppConstants.getCheckBoxColors()
            )
            Text(
                text = label, fontSize = 12.sp, color = Color.Black
            )
        }

        Utils.GetFormatedAmountCompose(input = price, fontWeight = FontWeight.Normal)/*Text(
            text = price,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )*/
    }
}