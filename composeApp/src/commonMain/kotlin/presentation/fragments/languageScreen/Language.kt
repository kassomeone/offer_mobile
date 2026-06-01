package presentation.fragments.languageScreen

import SharedHelper
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import utils.AppConstants
import utils.LogInManager
import utils.Utils

@Composable
fun Language() {

    val languageViewModel = remember { LanguageViewModel() }
    val language = SharedHelper.getString(AppConstants.SharedPreferenceKeys.LANGUAGE)
    var selectedOption by remember {
        mutableStateOf(
            language?.let {
                if (it == AppConstants.LANGUAGE.ARABIC) 1 else 2
            } ?: 1
        )
    }

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
                .clickable(onClick = { selectedOption = 1 })
        ) {
            RadioButton(
                selected = selectedOption == 1,
                onClick = { selectedOption = 1 })
            Text(
                text = "العربية", modifier = Modifier.padding(start = 8.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { selectedOption = 2 })
        ) {
            RadioButton(
                selected = selectedOption == 2,
                onClick = { selectedOption = 2 })
            Text(
                text = "English", modifier = Modifier.padding(start = 8.dp)
            )
        }

        LaunchedEffect(selectedOption) {
            Utils.changeLanguage(selectedOption)
            if (LogInManager.loggedIn)
                languageViewModel.updateLanguage(if (selectedOption == 1)
                    AppConstants.LANGUAGE.ARABIC else AppConstants.LANGUAGE.ENGLISH) {}
        }
    }
}