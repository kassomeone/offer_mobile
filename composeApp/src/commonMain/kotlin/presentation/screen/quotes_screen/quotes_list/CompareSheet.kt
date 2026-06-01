package presentation.screen.quotes_screen.quotes_list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import isClient
import models.Benefit
import models.Discount
import models.ResponseTPL
import presentation.components.CustomButton
import presentation.components.CustomCard
import presentation.components.DashedBorderCard
import presentation.components.InActivityDetector.interactionModifier
import presentation.components.MyCoilImage
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.driver_list.AddDriverPlaceholder
import presentation.screen.quotes_screen.payment_form.DetailsSection
import presentation.screen.quotes_screen.spaceBwFields
import utils.AppColors
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.language.language_manager.LanguageManager

// ------------------------------------------------------------
// COMPARE SHEET
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareSheet(
    onDismiss: () -> Unit,
    onRemove: (ResponseTPL) -> Unit,
    onSelect: (ResponseTPL) -> Unit,
    onAddNew: () -> Unit,
    quotes: MutableList<ResponseTPL>
) {

    var userComparing by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {

        Column(
            modifier = interactionModifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(text = LanguageManager.currentStrings.pleaseSelectUpToThreeQuotesForComparison)

            Spacer(modifier = Modifier.height(20.dp))

            if (userComparing) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) { quotes.forEach { CompareItem(it) { onSelect(it) } } }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    ComparingContent(quotes)
                }

            } else {
                SelectCompaniesCompose(
                    onDismiss = onDismiss,
                    onCompare = { userComparing = true },
                    quotes = quotes,
                    onRemove = onRemove,
                    onAddNew = onAddNew
                )
            }
        }
    }
}

@Composable
fun RowScope.CompareItem(
    quote: ResponseTPL, onSelect: () -> Unit
) {

    val companyName = if (LanguageManager.isEnglishLanguage())
        quote.header.companyName
    else
        quote.header.companyNameAr.toString()

    val insuranceType = if (quote.insuranceType == CoverageType.THIRD_PARTY)
        LanguageManager.currentStrings.thirdParty
    else
        LanguageManager.currentStrings.comprehensive

    Column(Modifier
        .weight(1f)
        .background(color = AppColors.AppColor.copy(
            alpha = 0.1f
        ) , shape = RoundedCornerShape(10.dp))
        .padding(5.dp)
    ) {

        Text(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            text = companyName,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
            text = insuranceType,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )

        if (isClient){
            Text(
                text = LanguageManager.currentStrings.select,
                color = AppColors.textColorOnAppColorBackground,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(color = AppColors.AppColor)
                    .padding(horizontal = 10.dp , vertical = 1.dp)
                    .clickable{ onSelect() }
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun SelectCompaniesCompose(
    onDismiss: () -> Unit,
    onCompare: () -> Unit,
    quotes: MutableList<ResponseTPL>,
    onRemove: (ResponseTPL) -> Unit,
    onAddNew: () -> Unit,
) {
    val spacing = 10.dp
    val columns = 3

    Column {
        if (isMobile) {

            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val max = 3
                val placeholders = max - quotes.size

                val itemModifier = Modifier.fillMaxWidth()

                quotes.forEach { company ->
                    CompanyCard(
                        quote = company,
                        onRemove = onRemove,
                        modifier = itemModifier
                    )
                }

                repeat(placeholders) {
                    AddDriverPlaceholder(
                        plusIconSize = 30.dp,
                        onAddClick = onAddNew,
                        modifier = itemModifier.height(60.dp).padding(top = 0.dp)
                    )
                }
            }

        } else {
            BoxWithConstraints {

                // Dynamic horizontal padding (fluid + capped)
                val horizontalPadding = (maxWidth * 0.08f)
                    .coerceIn(8.dp, 120.dp)

                // Calculate raw item size
                val rawItemSize =
                    (maxWidth - horizontalPadding * 2 - spacing * (columns - 1)) / columns

                // Cap item size so it never exceeds 300.dp
                val itemSize = rawItemSize.coerceAtMost(250.dp)

                Row(
                    modifier = Modifier.padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    val max = 3
                    val placeholders = max - quotes.size

                    val itemModifier = Modifier.size(itemSize)

                    quotes.forEach { company ->
                        CompanyCard(
                            quote = company,
                            onRemove = onRemove,
                            modifier = itemModifier
                        )
                    }

                    repeat(placeholders) {
                        AddDriverPlaceholder(
                            onAddClick = onAddNew,
                            modifier = itemModifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val modifier = if (isMobile) Modifier.weight(weight = 1f) else Modifier

        Row(modifier = Modifier.conditionalFillMaxWidth(isMobile).align(Alignment.CenterHorizontally)) {
            CustomButton(
                modifier = modifier,
                text = LanguageManager.currentStrings.compare,
                onClick = { onCompare() }
            )
            Spacer(Modifier.width(spaceBwFields))
            CustomButton(
                modifier = modifier,
                text = LanguageManager.currentStrings.cancel,
                onClick = onDismiss
            )
        }
    }
}

// ------------------------------------------------------------
// COMPANY CARD
// ------------------------------------------------------------
@Composable
fun CompanyCard(
    quote: ResponseTPL,
    onRemove: (ResponseTPL) -> Unit = {},
    modifier: Modifier,
    removeCloseButton: Boolean = false
) {

    val companyName = if (LanguageManager.isEnglishLanguage())
        quote.header.companyName
    else
        quote.header.companyNameAr.toString()

    val insuranceType = if (quote.insuranceType == CoverageType.THIRD_PARTY)
        LanguageManager.currentStrings.thirdParty
    else
        LanguageManager.currentStrings.comprehensive
    if (isMobile) {
        DashedBorderCard(
            modifier = modifier,
            bgColor = White,
            dashedBorderColor = AppColors.AppColor, dashBorderStroke = 2f
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {

                MyCoilImage(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(White),
                    imageUrl =  quote.header.companyImage ,
                    contentDescription = "A picture of ${quote.header.companyName}"
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        text = companyName,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                        text = insuranceType,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!removeCloseButton) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier
                            .padding(5.dp)
                            .clickable { onRemove(quote) }
                    )
                }
            }
        }
    } else {
        CustomCard {
            Box(
                modifier
                    .background(AppColors.cardBackgroundColor)
            ) {
                if (!removeCloseButton) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clickable { onRemove(quote) }
                    )
                }

                Column(
                    modifier = Modifier.padding(top = if (removeCloseButton) 0.dp else 30.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        modifier = Modifier.fillMaxWidth().padding(5.dp),
                        text = companyName,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium
                    )

                    MyCoilImage(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(200.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(White),
                        imageUrl = quote.header.companyImage ,
                        contentDescription = "A picture of ${quote.header.companyName}"
                    )
                }
            }
        }

    }
}

// ------------------------------------------------------------
// COMPARISON CONTENT
// ------------------------------------------------------------
@Composable
fun ComparingContent(quotes: List<ResponseTPL>) {

    val features = listOf(
        LanguageManager.currentStrings.insuranceType,
        LanguageManager.currentStrings.vehicleEstimatedValue,
        LanguageManager.currentStrings.deductibleValue,
        LanguageManager.currentStrings.repairMethod
    )

    val (paidBenefits, freeBenefits, allDiscounts) = extractAllItemsFromQuotes(quotes)

    GenericTableSection(
        title = LanguageManager.currentStrings.mainBenefits,
        rows = features,
        quotes = quotes,
        valueExtractor = { quote, index -> getMainFeatureValue(quote, index) },
        typeExtractor = { index -> getType(features[index]) }
    )

    GenericTableSection(
        title = LanguageManager.currentStrings.freeBenefits,
        rows = freeBenefits,
        quotes = quotes,
        valueExtractor = { quote, benefit ->
            val selected = quote.products[quote.selectedProductIndex]
            val found = selected?.benefits?.find { it?.benefitId == benefit.benefitId }
            if (found?.benefitPrice == 0.0) "0" else "-"
        },
        isIcon = true
    )

    GenericTableSection(
        title = LanguageManager.currentStrings.additionalBenefits,
        rows = paidBenefits,
        quotes = quotes,
        valueExtractor = { quote, benefit ->
            val selected = quote.products[quote.selectedProductIndex]
            val found = selected?.benefits?.find { it?.benefitId == benefit.benefitId }
            found?.benefitPrice?.toString() ?: "-"
        }
    )

    GenericTableSection(
        title = LanguageManager.currentStrings.discount,
        rows = allDiscounts,
        quotes = quotes,
        valueExtractor = { quote, discount ->
            val selected = quote.products[quote.selectedProductIndex]
            val found = selected?.discount?.find { it.priceTypeCode == discount.priceTypeCode }
            found?.priceValue?.toString() ?: "-"
        }
    )
}

// ------------------------------------------------------------
// GENERIC TABLE SECTION
// ------------------------------------------------------------
@Composable
fun <T> GenericTableSection(
    title: String,
    rows: List<T>,
    quotes: List<ResponseTPL>,
    valueExtractor: (ResponseTPL, T) -> String,
    typeExtractor: ((Int) -> CompType)? = null,
    isIcon: Boolean = false
) {
    DetailsSection(
        modifier = Modifier.fillMaxWidth(),
        title = title,
        content = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .border(BorderStroke(1.dp, Color.LightGray))
                ) {
                    Column {
                        if (!isMobile) {
                            TableHeaderRow(quotes)
                            HorizontalDivider()
                        }

                        rows.forEachIndexed { index, row ->

                            val name = extractRowName(row as Any).toString()

                            if (isMobile) {

                                Text(
                                    name,
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center
                                )

                                HorizontalDivider()
                            }

                            GenericTableRow(
                                row = row,
                                quotes = quotes,
                                name = name,
                                type = typeExtractor?.invoke(index) ?: CompType.Price,
                                isIcon = isIcon,
                                valueExtractor = valueExtractor
                            )

                            if (index < rows.size - 1) HorizontalDivider()
                        }
                    }
                }
            }
        }
    )
}

// ------------------------------------------------------------
// GENERIC TABLE ROW
// ------------------------------------------------------------
@Composable
fun <T> GenericTableRow(
    row: T,
    quotes: List<ResponseTPL>,
    name: String,
    type: CompType,
    isIcon: Boolean,
    valueExtractor: (ResponseTPL, T) -> String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (!isMobile) {
            Text(name, modifier = Modifier.weight(2f), fontSize = 14.sp)
            Spacer(Modifier.width(8.dp))
        }

        quotes.forEach { quote ->
            Box(
                modifier = Modifier.weight(1.5f),
                contentAlignment = Alignment.Center
            ) {
                val value = valueExtractor(quote, row)
                val available = value != "-" && value != "null"

                when {
                    isIcon -> Icon(
                        imageVector = if (value != "-") Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (value != "-") AppColors.ToastSuccess else AppColors.Error
                    )

                    type == CompType.Price -> {

                        if (available) {
                            Utils.GetFormatedAmountCompose(
                                input = value,
                                parentModifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = Color.Red
                            )
                        }

                    }

                    else -> Text(
                        value,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
        }
    }
}

// ------------------------------------------------------------
// HELPERS
// ------------------------------------------------------------
@Composable
fun TableHeaderRow(quotes: List<ResponseTPL>) {
    Row(
        modifier = Modifier
            .background(AppColors.AppColor)
            .padding(12.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = LanguageManager.currentStrings.features,
            modifier = Modifier.weight(2f),
            color = White,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(8.dp))
        quotes.forEach {
            Text(
                text = if (LanguageManager.isEnglishLanguage())
                    it.header.companyName else it.header.companyNameAr ?: "",
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1.5f),
                color = White,
                fontSize = 12.sp
            )
        }
    }
}

private fun extractRowName(any: Any): String? =
    when (any) {
        is String -> any
        is Benefit -> if (LanguageManager.isEnglishLanguage()) any.benefitNameEn else any.benefitNameAr
            ?: ""

        is Discount -> if (LanguageManager.isEnglishLanguage()) any.priceNameEn else any.priceNameAr
            ?: ""

        else -> ""
    }

private fun getMainFeatureValue(quote: ResponseTPL, index: String): String {
    return when (index) {
        LanguageManager.currentStrings.insuranceType -> if (quote.insuranceType.isThirdParty()) LanguageManager.currentStrings.thirdParty else LanguageManager.currentStrings.comprehensive
        LanguageManager.currentStrings.vehicleEstimatedValue -> policyHolderData.data?.vehicle?.vehicleValue.toString()
        LanguageManager.currentStrings.deductibleValue -> quote.products[quote.selectedProductIndex]?.deductibleValue.toString()
        LanguageManager.currentStrings.repairMethod -> "-"
        else -> "-"
    }
}

private fun CoverageType.isThirdParty(): Boolean {
    return this == CoverageType.THIRD_PARTY
}

fun extractAllItemsFromQuotes(quotes: List<ResponseTPL>): Triple<List<Benefit>, List<Benefit>, List<Discount>> {

    val paidBenefits = mutableListOf<Benefit>()
    val freeBenefits = mutableListOf<Benefit>()
    val uniqueDiscounts = mutableListOf<Discount>()

    val benefitKeys = HashSet<String>()     // to track unique benefit items
    val discountKeys = HashSet<String>()    // to track unique discount items

    quotes.forEach { quote ->
        quote.products.forEach { product ->

            // --- BENEFITS ---
            product?.benefits?.forEach { benefit ->
                benefit?.let { b ->

                    val key = b.benefitId

                    if (benefitKeys.add(key)) {  // only add if NEW
                        if (b.benefitPrice == 0.0)
                            freeBenefits.add(b)
                        else
                            paidBenefits.add(b)
                    }
                }
            }

            // --- DISCOUNTS ---
            product?.discount?.forEach { discount ->
                discount.let { d ->

                    val key = "${d.priceTypeCode}"

                    if (discountKeys.add(key)) { // only add if NEW
                        uniqueDiscounts.add(d)
                    }
                }
            }
        }
    }

    return Triple(paidBenefits, freeBenefits, uniqueDiscounts)
}

enum class CompType { Text, Price }

fun getType(feature: String): CompType {
    return when (feature) {
        LanguageManager.currentStrings.insuranceType, LanguageManager.currentStrings.repairMethod -> CompType.Text
        LanguageManager.currentStrings.vehicleEstimatedValue, LanguageManager.currentStrings.deductibleValue -> CompType.Price
        else -> CompType.Text
    }
}