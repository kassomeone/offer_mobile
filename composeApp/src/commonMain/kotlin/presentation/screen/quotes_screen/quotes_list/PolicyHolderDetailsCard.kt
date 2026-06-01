package presentation.screen.quotes_screen.quotes_list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import presentation.components.CustomFlowLayout
import presentation.screen.quotes_screen.models.PolicyHolderData
import utils.GlobalDeviceInfo.isMobile
import utils.Utils
import utils.language.language_manager.LanguageManager

@Composable
fun PolicyHolderDetailsCard(policyHolder: PolicyHolderData) {

    var expended by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expended) 180f else 0f,
        animationSpec = tween(durationMillis = 500)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent, shape = RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .background(Color.White)
        ) {


            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { expended = !expended }
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(15.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = null)
                    Text(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        text = LanguageManager.currentStrings.policyholderDetails,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Icon(
                    modifier = Modifier.rotate(rotationAngle).padding(15.dp),
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Menu"
                )
            }


            AnimatedVisibility(
                visible = expended,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
                exit = shrinkVertically(animationSpec = tween(300))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    CustomFlowLayout(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = if (isMobile) 2 else 5
                    ) {

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.policyHolderId,
                            policyHolder.data?.nationalId, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.policyholderName,
                            if (LanguageManager.isEnglishLanguage())
                                policyHolder.data?.firstNameEn
                            else policyHolder.data?.firstNameAr, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.quotesReferenceId,
                            policyHolder.data?.referenceNo, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.nationalAddress,
                            policyHolder.data?.insuredAddressCity, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.vehicleMake,
                            policyHolder.data?.vehicle?.vehicleMaker, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.vehicleModel,
                            policyHolder.data?.vehicle?.vehicleModel,
                            Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.manufactureYear,
                            policyHolder.data?.vehicle?.vehicleModelYear, Modifier.weight(1f)
                        )

                        PolicyHolderDetailsItem(
                            LanguageManager.currentStrings.policyEffectiveDate,
                            policyHolder.data?.insuranceEffectiveDate, Modifier.weight(1f)
                        )

                        Column(Modifier.weight(1f)) {

                            Text(
                                text = LanguageManager.currentStrings.plateNumber,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.Black
                            )

                            val vehicle = policyHolder.data?.vehicle
                            vehicle?.let {
                                if (it.vehiclePlateNumber != null)
                                    Utils.VehicleNumberPlate(it)
                                else
                                    Text("-")
                            }
                        }

                        PolicyHolderDetailsItem(
                            "",
                            "", Modifier.weight(1f)
                        )

                    }
                }
            }
        }
    }
}

@Composable
fun PolicyHolderDetailsItem(
    title: String,
    body: String?,
    modifier: Modifier
) {
    Column(modifier) {

        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = Color.Black
        )

        Text(
            text = body.toString(),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodySmall
        )

    }
}