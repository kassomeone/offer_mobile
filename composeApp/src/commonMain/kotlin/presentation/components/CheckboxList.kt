package presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import models.DataXXX
import models.InsuranceTypeCodeModel
import utils.AppConstants.Companion.getCheckBoxColors
import utils.GlobalDeviceInfo.isMobile
import utils.language.language_manager.LanguageManager

@Composable
fun CheckboxList(
    list: DataXXX,
    addedList: ArrayList<Int>,
    maxItemsInEachRow: Int = if (isMobile) 1 else 10,
    onClick: (InsuranceTypeCodeModel) -> Unit,

    ) {
    CustomFlowLayout(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        maxItemsInEachRow = maxItemsInEachRow
    ) {
        list.insuranceTypeCodeModels.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.then(
                    if (isMobile) {
                        Modifier.fillMaxWidth()
                    } else
                        Modifier
                ).clickable {
                    onClick(item)
                }) {

                Checkbox(
                    checked = addedList.contains(item.code),
                    onCheckedChange = {
                        onClick(item)
                    },
                    colors = getCheckBoxColors()
                )

                Text(
                    text = if (LanguageManager.isEnglishLanguage()) item.description.en
                    else item.description.ar,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .then(
                            if (isMobile) {
                                Modifier.fillMaxWidth()
                            } else
                                Modifier
                        ).padding(10.dp)
                )
            }
        }
    }
}