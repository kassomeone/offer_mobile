package presentation.screen.quotes_screen.quotes_list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import expect_actual.copyToClipboard
import globalCoroutineScope
import isClient
import isKioskDevice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import models.Product
import models.QuotesListResponse
import models.ResponseTPL
import offer.composeapp.generated.resources.Res
import offer.composeapp.generated.resources.baseline_content_copy_24
import offer.composeapp.generated.resources.ic_reward
import offer.composeapp.generated.resources.riyal_symbol
import org.jetbrains.compose.resources.painterResource
import presentation.components.CustomButton
import presentation.components.CustomExposedDropdownMenuBox
import presentation.components.DashedBorderCard
import presentation.components.InActivityDetector
import presentation.components.LoadingScreen
import presentation.components.MyCoilImage
import presentation.components.RetryScreen
import presentation.components.SurPlusCompose
import presentation.components.Tabs
import presentation.components.UiStates
import presentation.screen.quotes_screen.QuotesViewModel.Companion.policyHolderData
import presentation.screen.quotes_screen.mainQuoteViewModel
import presentation.screen.quotes_screen.models.PromoData
import presentation.screen.quotes_screen.spaceBwFields
import presentation.screen.quotes_screen.vehicle_images.UploadImageSheet
import showSuccessMessage
import utils.AppColors
import utils.AppConstants
import utils.GlobalDeviceInfo.isMobile
import utils.GlobalDeviceInfo.isTablet
import utils.Utils
import utils.Utils.conditionalFillMaxWidth
import utils.Utils.getDiscountValue
import utils.Utils.roundToTwoDecimals
import utils.language.language_manager.LanguageManager
import kotlin.time.Duration.Companion.seconds

private lateinit var quotesListViewModel: QuotesListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteScreen(
    viewModel: QuotesListViewModel,
    refNo: String,
) {

    quotesListViewModel = remember { viewModel }
    quotesListViewModel.selectedVehicle = policyHolderData.data!!.vehicle
    quotesListViewModel.refNo = refNo

    LaunchedEffect(Unit) {
        InActivityDetector.setInactivityTimeout(AppConstants.OtpDialogTimeOut)
    }

    when (quotesListViewModel.quotesListApiStates.collectAsState().value.apiStatus) {
        UiStates.None -> {}
        UiStates.Loading -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {

                Spacer(Modifier.height(50.dp))
                Text(LanguageManager.currentStrings.pleaseWaitWhileWeFetchQuotes)
                LoadingScreen()
            }
            policyHolderData.data?.let {
                quotesListViewModel.getSurplus(referenceNo = refNo)
            }
            quotesListViewModel.getQuotesList(referenceNo = refNo)
        }

        UiStates.Success -> {
            QuotesListCompose(quotesListViewModel, refNo)
        }

        UiStates.Error -> {
            RetryScreen(LanguageManager.currentStrings.somethingWentWrong, onRetry = {
                quotesListViewModel.getQuotesList(referenceNo = refNo)
            })
        }
    }


    if (quotesListViewModel.policyDetailsSheetVisible) {
        InsuranceDetailSheet(
            surplusApplied = quotesListViewModel.surplusApplied,
            surplusAmount = quotesListViewModel.surplusResponse.value?.surplusAmount,
            onDismiss = { quotesListViewModel.policyDetailsSheetVisible = false },
            onBuyPolicy = {
                val selectedQuote = quotesListViewModel.selectedQuote
                if (isMobile && selectedQuote.insuranceType == CoverageType.COMPREHENSIVE) {
                    quotesListViewModel.uploadImageSheet = true
                    quotesListViewModel.policyDetailsSheetVisible = false
                } else {
                    saveSelectedQuoteAndGetPaymentReview()
                }
            },
            quote = quotesListViewModel.selectedQuote,
            selectedProductIndex = quotesListViewModel.selectedProductIndex,
            promoDiscount = mainQuoteViewModel.promoCodeResponse
        )
    }

    if (quotesListViewModel.uploadImageSheet) {
        UploadImageSheet(
            //isMobileOnly = quotesListViewModel.selectedQuote.header.mobileOnly == true,
            refNo = quotesListViewModel.refNo,
            onDismiss = { quotesListViewModel.uploadImageSheet = false },
            onNext = { saveSelectedQuoteAndGetPaymentReview() })
    }

    if (quotesListViewModel.compareList) {
        CompareSheet(
            onSelect = {
                quotesListViewModel.compareList = false
                quotesListViewModel.quotesListToCompare.value.clear()
                quotesListViewModel.selectedQuote = it

                moveNext(
                    selectedQuote = it,
                    selectedIndex = it.selectedProductIndex,
                    view = it.insuranceType == CoverageType.COMPREHENSIVE && isMobile,
                    isSharedQuote = false
                )
            },
            onDismiss = {
                quotesListViewModel.quotesListToCompare.value.clear()
                quotesListViewModel.compareList = false
            },
            onRemove = { quote ->
                quotesListViewModel.quotesListToCompare.value =
                    quotesListViewModel.quotesListToCompare.value.toMutableList().also {
                        it.remove(quote)
                    }
            },
            quotes = quotesListViewModel.quotesListToCompare.value,
            onAddNew = { quotesListViewModel.listOfAllCompanies = true })
    }

    if (quotesListViewModel.listOfAllCompanies) {
        ListOfAllCompanies(
            onDismiss = { quotesListViewModel.listOfAllCompanies = false },
            data = quotesListViewModel.quotes,
            onSelected = { quote ->
                val list = quotesListViewModel.quotesListToCompare.value

                if (list.size <= 2 && !list.any { it == quote }) {
                    quotesListViewModel.quotesListToCompare.value =
                        quotesListViewModel.quotesListToCompare.value.toMutableList()
                            .also { it.add(quote) }
                }

                quotesListViewModel.listOfAllCompanies = false
            })
    }

    if (quotesListViewModel.promoCodeDialogVisible) {
        quotesListViewModel.alreadyShowed = true
        DiscountDialog(
            promoCode = mainQuoteViewModel.promoCodeResponse,
            onDismiss = { quotesListViewModel.promoCodeDialogVisible = false },
            onCopyClick = {}
        )
    }
}

fun saveSelectedQuoteAndGetPaymentReview() {

    if (isClient) {
        val selectedQuote = quotesListViewModel.selectedQuote

        quotesListViewModel.saveSelectedQuoteAndGetPaymentReview(
            surplusUsed = quotesListViewModel.surplusApplied,
            companyCode = selectedQuote.header.companyCode,
            deductibleValue = selectedQuote.products[quotesListViewModel.selectedProductIndex]?.deductibleValue,
            insuranceTypeId = when (selectedQuote.insuranceType) {
                CoverageType.THIRD_PARTY -> 1
                CoverageType.COMPREHENSIVE -> 2
                else -> 3
            },
            onSuccess = {
                quotesListViewModel.policyDetailsSheetVisible = false
                quotesListViewModel.uploadImageSheet = false

                quotesListViewModel.moveNext()
            })
    } else {
        quotesListViewModel.getPaymentReview(
            refNumber = quotesListViewModel.refNo, onSuccess = {
                quotesListViewModel.invoiceResponse = it

                quotesListViewModel.policyDetailsSheetVisible = false
                quotesListViewModel.uploadImageSheet = false

                quotesListViewModel.moveNext()
            })
    }
}

fun getNewQuotes(quotesListViewModel: QuotesListViewModel) {
    quotesListViewModel.quotes = QuotesListResponse()
    quotesListViewModel.sharedQuotesData = null
}

@Composable
fun QuotesListCompose(quotesListViewModel: QuotesListViewModel, refNo: String) {

    var parentWidth by remember { mutableStateOf(0.dp) }
    val current = LocalDensity.current

    if (!isClient) {
        LaunchedEffect(key1 = Unit /*quotesListViewModel.sharedQuotesData == null*/) {
            while (true) {
                quotesListViewModel.getSelectedQuoteDetail(refNo)
                delay(4.seconds)
            }
        }
    }

    LaunchedEffect(Unit) {
        quotesListViewModel.getPromoCode(refNo)
    }

    Column(
        modifier = Modifier.fillMaxSize()//.verticalScroll(rememberScrollState()).imePadding()
            .onGloballyPositioned { coordinates ->
                parentWidth = with(current) { coordinates.size.width.toDp() }
            }) {

        println("testingRecomposition quotes page ")

        // Car Information Header
        PolicyHolderDetailsCard(policyHolderData)

        //space
        Spacer(modifier = Modifier.height(6.dp))
        if (!isClient) {
            CustomButton(
                shapeRadius = 4.dp,
                text = LanguageManager.currentStrings.shareQuoteWithClient,
                onClick = {
                    quotesListViewModel.shareQuoteDialogVisible = true
                },
                modifier = Modifier.conditionalFillMaxWidth(isMobile).clip(shape = RectangleShape)
                    .align(Alignment.End)
            )

            quotesListViewModel.sharedQuotesData?.let {

                Spacer(modifier = Modifier.height(16.dp))
                val data = getSharedSelectedCode(
                    it = it, selectedBenefitIds = it.selectedBenifitIds
                )

                //val gridItem = if (isMobile) 1 else if (isTablet) 2 else 3
                val gridItem = 1


                data?.quote?.let { quote ->

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridItem),
                        horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
                        verticalArrangement = Arrangement.spacedBy(spaceBwFields),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 9000.dp)
                    ) {
                        item {
                            if (!isMobile) {
                                QuoteCardForKiosk(
                                    surplusApplied = quotesListViewModel.surplusApplied,
                                    surplusAmount = quotesListViewModel.surplusResponse.value?.surplusAmount,
                                    isSharedQuote = true,
                                    quote = quote,
                                    selectedProductIndex = data.productIndex,
                                    companyLogoClick = { quote ->
                                        quotesListViewModel.selectedQuote = quote
                                        mainQuoteViewModel.companyDetails = true
                                    },
                                    onQuoteSelected = { selectedQuote, selectedIndex, view ->
                                        quotesListViewModel.selectedQuote = quote
                                        moveNext(selectedQuote, selectedIndex, view, true)
                                    },
                                    shouldShowCompareButton = false,
                                    promoDiscount = mainQuoteViewModel.promoCodeResponse
                                )
                            } else {
                                QuoteCard(
                                    shouldShowCompareButton = false,
                                    surplusApplied = quotesListViewModel.surplusApplied,
                                    surplusAmount = quotesListViewModel.surplusResponse.value?.surplusAmount,
                                    isSharedQuote = true,
                                    companyLogoClick = { quote ->
                                        quotesListViewModel.selectedQuote = quote
                                        mainQuoteViewModel.companyDetails = true
                                    },
                                    quote = quote,
                                    selectedProductIndex = data.productIndex,
                                    onQuoteSelected = { selectedQuote, selectedIndex, view ->
                                        moveNext(selectedQuote, selectedIndex, view, true)
                                    },
                                    promoDiscount = mainQuoteViewModel.promoCodeResponse
                                )
                            }
                        }
                    }
                }
            }
        }

        //space
        Spacer(modifier = Modifier.height(6.dp))

        quotesListViewModel.quotes.quoteExpiry?.let {
            QuoteCountdownTimer(it)
        }
        //space
        Spacer(modifier = Modifier.height(16.dp))

        FiltersCompose(quotesListViewModel)
        //space
        Spacer(modifier = Modifier.height(16.dp))

        mainQuoteViewModel.promoCodeResponse?.let {
            PromoCodeCard(it)
        }

        //space
        Spacer(modifier = Modifier.height(16.dp))

        if (isClient) {
            quotesListViewModel.surplusResponse.value?.let {
                if (it.surplusAmountStatus == "Available") {

                    SurPlusCompose(
                        surplusApplied = quotesListViewModel.surplusApplied,
                        amount = it.surplusAmount,
                        modifier = Modifier.fillMaxWidth().background(AppColors.surplusBg).border(
                            width = 0.5.dp,
                            color = AppColors.ToastSuccess,
                            shape = RoundedCornerShape(4.dp)
                        ).align(Alignment.End).padding(10.dp)
                    ) { checked ->
                        quotesListViewModel.surplusApplied = checked
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        val tabWidth =
            if (isMobile) parentWidth else if (isTablet) parentWidth / 2 else parentWidth / 4

        val list =
            listOf(
                LanguageManager.currentStrings.thirdParty,
                LanguageManager.currentStrings.comprehensive
            )

        Tabs(
            modifier = Modifier,
            items = list,
            parentWidth = tabWidth,
            onTabChanged = {
                quotesListViewModel.selectedTab = if (it == 0) Tab.ThirdParty else Tab.Comprehensive
            }
        )

        //space
        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = quotesListViewModel.selectedTab, transitionSpec = {
                val isThirdParty = targetState != Tab.ThirdParty

                slideIntoContainer(
                    towards = if (isThirdParty) AnimatedContentTransitionScope.SlideDirection.Right
                    else AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(
                        durationMillis = 180, easing = LinearOutSlowInEasing
                    )
                ).togetherWith(
                    slideOutOfContainer(
                        towards = if (isThirdParty) AnimatedContentTransitionScope.SlideDirection.Right
                        else AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = 180, easing = FastOutLinearInEasing
                        )
                    )
                )
            }, label = ""
        ) {
            val totalItem =
                quotesListViewModel.quotes.responseTPL.size + quotesListViewModel.quotes.responseComp.size


            // Content based on selected tab
            when (quotesListViewModel.selectedTab) {
                Tab.ThirdParty -> {
                    TabContent(
                        listSize = totalItem,
                        quotes = quotesListViewModel.quotes.responseTPL,
                        completed = quotesListViewModel.quotes.completed
                    )
                }

                Tab.Comprehensive -> {
                    TabContent(
                        listSize = totalItem,
                        quotes = quotesListViewModel.quotes.responseComp,
                        completed = quotesListViewModel.quotes.completed
                    )
                }
            }
        }

    }

    if (quotesListViewModel.shareQuoteDialogVisible) {
        ShareAlert(
            onDismiss = { quotesListViewModel.shareQuoteDialogVisible = false },
            onConfirm = {
                quotesListViewModel.shareQuoteDialogVisible = false
                quotesListViewModel.shareLink(refNo)
            })
    }

}

@Composable
fun ColumnScope.FiltersCompose(quotesListViewModel: QuotesListViewModel) {

    LaunchedEffect(quotesListViewModel.selectedFilter) {
        quotesListViewModel.applyFilter(quotesListViewModel.selectedFilter)
    }

    CustomExposedDropdownMenuBox(
        modifier = Modifier.fillMaxWidth(if (isMobile) 1f else 0.3f).align(Alignment.End),
        label = LanguageManager.currentStrings.filterText,
        selected = quotesListViewModel.selectedFilter,
        options = quotesListViewModel.getFilterList(),
        onSelected = { product -> quotesListViewModel.selectedFilter = product.toPair() }
    )
}

@Composable
fun ColumnScope.PromoCodeCard(promoCodeRes: QuotesListViewModel.PromoResponse) {
    val promoCode = promoCodeRes.data
    val isMobile = isMobile

    DashedBorderCard(
        dashedBorderColor = AppColors.AppColor,
        modifier = Modifier.align(Alignment.CenterHorizontally)
    ) {

        val layoutModifier = Modifier
            .padding(5.dp)

        /*if (isMobile) {
            Column(
                modifier = layoutModifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PromoContent(promoCode, isMobile = true)
            }
        } else {*/
        Row(
            modifier = layoutModifier,
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PromoContent(promoCode, isMobile = isMobile)
        }
        //}
    }
}

@Composable
private fun PromoContent(promoCode: List<PromoData>?, isMobile: Boolean) {


    if (!isMobile)
        Image(
            painter = painterResource(Res.drawable.ic_reward),
            colorFilter = ColorFilter.tint(AppColors.AppColor),
            contentDescription = null,
            modifier = Modifier.size(30.dp).clickable {
                quotesListViewModel.promoCodeDialogVisible = true
            }
        )

    Text(
        text = LanguageManager.currentStrings.discountAvailable,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        color = AppColors.AppColor,
        textAlign = if (isMobile) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.clickable {
            quotesListViewModel.promoCodeDialogVisible = true
        }
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(AppColors.AppColor.copy(alpha = 0.1f))
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text(
            modifier = Modifier,
            text = promoCode?.get(0)?.promoCode.toString(),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Image(
            painter = painterResource(Res.drawable.baseline_content_copy_24),
            colorFilter = ColorFilter.tint(AppColors.AppColor),
            contentDescription = "Copy",
            modifier = Modifier
                .size(30.dp)
                .clickable {
                    copyToClipboard(promoCode?.get(0)?.promoCode.toString())
                    globalCoroutineScope.launch {
                        showSuccessMessage(LanguageManager.currentStrings.copied)
                    }
                }
        )
    }
}

data class QuoteSearchResult(
    val quote: ResponseTPL?,
    val product: Product?,
    val productIndex: Int,
    val insuranceType: String, // "TPL", "COMP", or "TPLP"
    val listIndex: Int // Index in the original list
)

private fun getSharedSelectedCode(
    it: QuotesListViewModel.SharedCodeResponse, selectedBenefitIds: ArrayList<String>
): QuoteSearchResult? {
    val searchLists = when (it.insuranceTypeId) {
        1 -> listOf(Pair("TPL", quotesListViewModel.quotes.responseTPL))
        2 -> listOf(Pair("COMP", quotesListViewModel.quotes.responseComp))
        3 -> listOf(Pair("TPLP", quotesListViewModel.quotes.responseTPLP))
        else -> listOf(
            Pair("TPL", quotesListViewModel.quotes.responseTPL),
            Pair("COMP", quotesListViewModel.quotes.responseComp),
            Pair("TPLP", quotesListViewModel.quotes.responseTPLP)
        )
    }

    // Search through all specified lists
    for ((insuranceType, insuranceList) in searchLists) {
        for ((listIndex, quote) in insuranceList.withIndex()) {

            // Check if company matches (case-insensitive)
            if (quote?.header?.companyCode.equals(it.companyCode, ignoreCase = true)) {

                // Search for product with matching deductible value
                quote?.products?.let { products ->
                    for ((productIndex, product) in products.withIndex()) {
                        if (it.insuranceTypeId == 1 || product?.deductibleValue.toString() == it.deductibleValue.toString()) {

                            val updatedBenefits = product?.benefits?.map { benefit ->
                                val current = benefit?.copy()
                                current?.isSelected?.value =
                                    selectedBenefitIds.contains(current.benefitId)
                                current
                            }

                            updatedBenefits?.let {
                                val updatedProduct = product.copy(benefits = updatedBenefits)
                                quote.products.set(productIndex, updatedProduct)
                            }


                            return QuoteSearchResult(
                                quote = quote,
                                product = quote.products[productIndex],
                                productIndex = productIndex,
                                insuranceType = insuranceType,
                                listIndex = listIndex
                            )
                        }
                    }
                }
            }
        }
    }

    return null
}

@Composable
fun TabContent(
    quotes: List<ResponseTPL?>?, completed: Boolean,
    listSize: Int
) {
    Column(Modifier.fillMaxWidth()) {
        if (quotes == null) return

        //val gridItem = if (isMobile) 1 else if (isTablet) 2 else 3
        val gridItem = 1

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridItem),
            horizontalArrangement = Arrangement.spacedBy(spaceBwFields),
            verticalArrangement = Arrangement.spacedBy(spaceBwFields),
            modifier = Modifier.fillMaxWidth().heightIn(max = 9000.dp)
        ) {
            val quoteWithLargestScore = quotes.maxByOrNull { it?.header?.totalScore ?: 0.0 }

            itemsIndexed(quotes) { _, quote ->
                if (quote != null) {

                    if (!isMobile) {
                        QuoteCardForKiosk(
                            shouldShowCompareButton = listSize > 1,
                            quoteWithLargestScore = quote == quoteWithLargestScore,
                            surplusApplied = quotesListViewModel.surplusApplied,
                            surplusAmount = quotesListViewModel.surplusResponse.value?.surplusAmount,
                            quote = quote,
                            companyLogoClick = { quote ->
                                quotesListViewModel.selectedQuote = quote
                                mainQuoteViewModel.companyDetails = true
                            },
                            onCompare = {
                                val list = quotesListViewModel.quotesListToCompare.value

                                if (list.size <= 3 && !list.any { it.header.companyName == quote.header.companyName }) {
                                    quotesListViewModel.quotesListToCompare.value.add(quote)
                                }

                                quotesListViewModel.compareList = true
                            },
                            onQuoteSelected = { selectedQuote, selectedIndex, view ->
                                quotesListViewModel.selectedQuote = quote
                                moveNext(selectedQuote, selectedIndex, view, false)
                            },
                            promoDiscount = mainQuoteViewModel.promoCodeResponse
                        )
                    } else {
                        QuoteCard(
                            shouldShowCompareButton = listSize > 1,
                            surplusApplied = quotesListViewModel.surplusApplied,
                            surplusAmount = quotesListViewModel.surplusResponse.value?.surplusAmount,
                            quote = quote,
                            onQuoteSelected = { selectedQuote, selectedIndex, view ->
                                moveNext(selectedQuote, selectedIndex, view, false)
                            },
                            companyLogoClick = { quote ->
                                quotesListViewModel.selectedQuote = quote
                                mainQuoteViewModel.companyDetails = true
                            },
                            onCompare = {
                                val list = quotesListViewModel.quotesListToCompare.value

                                if (list.size <= 3 && !list.any { it.header.companyName == quote.header.companyName }) {
                                    quotesListViewModel.quotesListToCompare.value.add(quote)
                                }

                                quotesListViewModel.compareList = true
                            },
                            quoteWithLargestScore = quote == quoteWithLargestScore,
                            promoDiscount = mainQuoteViewModel.promoCodeResponse
                        )
                    }

                    //InsuranceCard()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }


        }

        if (!completed) {
            Spacer(modifier = Modifier.height(spaceBwFields))
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally), color = AppColors.AppColor
            )
        }
    }
}

fun moveNext(
    selectedQuote: ResponseTPL, selectedIndex: Int, view: Boolean, isSharedQuote: Boolean
) {
    quotesListViewModel.selectedProductIndex = selectedIndex
    val selectedProduct = selectedQuote.products[selectedIndex]
    quotesListViewModel.createInvoiceUiModel.deductibleValue =
        selectedProduct?.deductibleValue.toString()

    if (view && !isSharedQuote) {
        quotesListViewModel.policyDetailsSheetVisible = true
    } else if (isKioskDevice || selectedQuote.insuranceType == CoverageType.THIRD_PARTY) {
        saveSelectedQuoteAndGetPaymentReview() // quote is already selected in quotesCard
    } else {
        quotesListViewModel.uploadImageSheet = true
    }
}

@Composable
fun QuoteCard(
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
                            quotesListViewModel.selectedQuote = quote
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
                        quotesListViewModel.selectedQuote = quote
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

@Composable
fun PriceCompose(
    rowModifier: Modifier = Modifier,
    surplusApplied: Boolean = false,
    surplusAmount: Double? = null,
    selectedProduct: Product?,
    promoDiscount: QuotesListViewModel.PromoResponse?,
    quote: ResponseTPL,
    normalAmountSize: TextUnit = 15.sp,
    discountAmountSize: TextUnit = 25.sp
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = rowModifier
    ) {

        val surplusAmountLocal = if (surplusApplied && quote.header.surplus == true)
            surplusAmount else null

        val totalWithoutSurplus = Utils.getTotalPrice(
            surplusAmount = null,
            product = selectedProduct,
        )

        val totalWithSurplus = Utils.getTotalPrice(
            surplusAmount = surplusAmountLocal,
            product = selectedProduct,
        )

        val insuranceType = when (quote.insuranceType) {
            CoverageType.THIRD_PARTY -> "1"
            CoverageType.COMPREHENSIVE -> "2"
            else -> "3"
        }

        val discount = promoDiscount?.data?.find {
            it.insuranceType == insuranceType
        }?.getDiscountValue(totalWithSurplus) ?: 0.0

        if (surplusApplied || discount > 0) {
            Utils.GetFormatedAmountCompose(
                input = totalWithoutSurplus,
                amountTextSize = normalAmountSize,
                fontWeight = FontWeight.Bold,
                lineThrough = true
            )

        }

        Utils.GetFormatedAmountCompose(
            input = totalWithSurplus - discount,
            amountTextSize = discountAmountSize,
            fontWeight = FontWeight.Bold
        )

        if (discount > 0 && !isMobile) {

            Text(
                text = LanguageManager.currentStrings.finalPricePromoHint,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = if (isMobile) 10.sp else if (isTablet) 12.sp else TextUnit.Unspecified
                ),
            )
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeductibleValueCompose(
    modifier: Modifier = Modifier,
    isSharedQuote: Boolean,
    options: ArrayList<Product?>,
    selectedDeductibleValue: Int,
    onMenuItemSelected: (Int) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {

        ExposedDropdownMenuBox(
            expanded = expanded,
            modifier = Modifier,
            onExpandedChange = { if (!isSharedQuote) expanded = !expanded }) {
            // The text field that shows the selected value
            OutlinedTextField(
                value = options[selectedDeductibleValue]?.deductibleValue.toString(),
                onValueChange = {},
                readOnly = true,
                label = {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(LanguageManager.currentStrings.deductible)
                        Spacer(Modifier.width(4.dp))
                        Text("(")
                        Icon(
                            painter = painterResource(Res.drawable.riyal_symbol),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp).padding(horizontal = 2.dp)
                        )
                        Text(")")
                    }

                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )

            if (!isSharedQuote) ExposedDropdownMenu(
                expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEachIndexed { index, product ->
                    DropdownMenuItem(
                        text = { Text(product?.deductibleValue.toString()) },
                        onClick = {
                            onMenuItemSelected(index)
                            expanded = false
                        })
                }
            }
        }

    }
}