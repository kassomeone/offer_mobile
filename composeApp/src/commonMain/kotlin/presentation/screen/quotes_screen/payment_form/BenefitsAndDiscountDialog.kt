package presentation.screen.quotes_screen.payment_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import models.ResponseTPL
import presentation.components.CustomButton
import presentation.components.InActivityDetector.interactionModifier
import presentation.screen.quotes_screen.quotes_list.CoverageItem
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.language.language_manager.LanguageManager
import utils.language.language_manager.LanguageManager.currentLanguage


@Composable
fun BenefitsAndDiscountDialog(
    quote: ResponseTPL,
    selectedProductIndex: Int,
    onDismissRequest: () -> Unit,
) {

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = interactionModifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spaceBwFields)
            ) {

                IconButton(
                    modifier = Modifier.align(Alignment.End),
                    onClick = onDismissRequest
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Menu"
                    )
                }

                BenefitsAndDiscountContent(quote, selectedProductIndex)


                Spacer(modifier = Modifier.weight(1f))

                CustomButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDismissRequest,
                    text = LanguageManager.currentStrings.ok
                )
            }
        }
    }
}

@Composable
fun BenefitsAndDiscountContent(quote: ResponseTPL, selectedProductIndex: Int) {

    Column {
        val foundAtLeastOne = quote.products[selectedProductIndex]
            ?.benefits
            ?.any { benefit ->
                benefit != null &&
                        benefit.benefitPrice > 0.0 &&
                        benefit.isSelected.value
            } ?: false

        if (foundAtLeastOne) {
            Text(
                text = LanguageManager.currentStrings.additionalBenefits,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppColors.AppColor
            )

            quote.products[selectedProductIndex]?.benefits?.forEach { benefit ->
                if (benefit != null && benefit.benefitPrice > 0.0 && benefit.isSelected.value) {
                    CoverageItem(
                        if (LanguageManager.isEnglishLanguage()) {
                            benefit.benefitNameEn.toString()
                        } else {
                            benefit.benefitNameAr.toString()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }


        val foundAtLeastOneFreeBenefit = quote.products[selectedProductIndex]
            ?.benefits
            ?.any { benefit ->
                benefit != null && benefit.benefitPrice == 0.0
            } ?: false

        if (foundAtLeastOneFreeBenefit) {
            Text(
                text = LanguageManager.currentStrings.freeBenefits,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppColors.AppColor
            )

            quote.products[selectedProductIndex]?.benefits?.forEach { benefit ->
                if (benefit?.benefitPrice == 0.0)
                    CoverageItem(
                        if (LanguageManager.isEnglishLanguage()) {
                            benefit.benefitNameEn.toString()
                        } else {
                            benefit.benefitNameAr.toString()
                        }
                    )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }


        val foundAtLeastOneDiscount = quote.products[selectedProductIndex]
            ?.discount
            ?.isNotEmpty() ?: false

        if (foundAtLeastOneDiscount) {
            Text(
                text = LanguageManager.currentStrings.discount,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppColors.AppColor
            )

            quote.products[selectedProductIndex]?.discount?.let { discounts ->
                discounts.forEach { discount ->
                    CoverageItem(
                        if (LanguageManager.isEnglishLanguage()) {
                            discount.priceNameEn.toString()
                        } else {
                            discount.priceNameAr.toString()
                        }
                    )
                }
            }
        }
    }

}