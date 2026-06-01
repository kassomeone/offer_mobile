// presentation/screen/city/CitySelectionDialog.kt
package presentation.screen.city

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import presentation.components.CustomButton
import presentation.screen.quotes_screen.client_info_form.add_city.City
import utils.AppColors
import utils.language.language_manager.LanguageManager

@Composable
fun CitySelectionDialog(
    viewModel: CitySelectionViewModel,
    onDismiss: () -> Unit,
    onCitySelected: (City) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = LanguageManager.currentStrings.selectYourCity,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = LanguageManager.currentStrings.close,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        text = {
            CitySelectionContent(
                viewModel = viewModel,
                onCitySelected = onCitySelected
            )
        },
        confirmButton = {
            CustomButton(
                onClick = {
                    viewModel.selectedCity?.let { onCitySelected(it) }
                },
                text = LanguageManager.currentStrings.ok,
                enabled = viewModel.selectedCity != null
            )
        }
    )
}

@Composable
private fun CitySelectionContent(
    viewModel: CitySelectionViewModel,
    onCitySelected: (City) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp), // Fixed height for dialog content
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Description text
        Text(
            text = LanguageManager.currentStrings.selectYourCityDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Search field
        SearchField(viewModel)

        // Cities list or loading/error states
        when {
            viewModel.isLoading -> LoadingState()
            viewModel.error != null -> ErrorState(viewModel)
            viewModel.filteredCities.isEmpty() -> EmptyState(viewModel)
            else -> CitiesList(viewModel, onCitySelected)
        }
    }
}

@Composable
private fun SearchField(viewModel: CitySelectionViewModel) {
    //val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

/*
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
*/

    OutlinedTextField(
        value = viewModel.searchQuery,
        onValueChange = viewModel::onSearchQueryChange,
        modifier = Modifier
            .fillMaxWidth(),
            //.focusRequester(focusRequester),
        placeholder = { Text(LanguageManager.currentStrings.searchCity) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = LanguageManager.currentStrings.searchCity
            )
        },
        trailingIcon = {
            if (viewModel.searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = {
                        viewModel.onSearchQueryChange("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = LanguageManager.currentStrings.close
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                keyboardController?.hide()
            }
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun CitiesList(
    viewModel: CitySelectionViewModel,
    onCitySelected: (City) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        items(viewModel.filteredCities) { city ->
            CityListItem(
                city = city,
                isSelected = viewModel.selectedCity?.id == city.id,
                onCitySelected = {
                    viewModel.onCitySelected(city)
                }
            )
        }
    }
}

@Composable
private fun CityListItem(
    city: City,
    isSelected: Boolean,
    onCitySelected: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val textColor = if (isSelected) {
        AppColors.textColorOnAppColorBackground
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onCitySelected()
            }
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = city.cityEn,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = city.cityAr,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = LanguageManager.currentStrings.loadingCities,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorState(viewModel: CitySelectionViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = viewModel.error ?: LanguageManager.currentStrings.somethingWentWrong,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Button(onClick = viewModel::retry) {
                Text(text = LanguageManager.currentStrings.retry)
            }
        }
    }
}

@Composable
private fun EmptyState(viewModel: CitySelectionViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (viewModel.searchQuery.isNotEmpty()) {
                "${LanguageManager.currentStrings.noCityFoundFor} '${viewModel.searchQuery}'"
            } else {
                LanguageManager.currentStrings.noCitiesAvailable
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}