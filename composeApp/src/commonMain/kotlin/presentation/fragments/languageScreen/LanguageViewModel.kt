package presentation.fragments.languageScreen

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.put
import kotlinx.coroutines.launch
import network.Ktor
import network.handleApiCall
import network.updateLanguage

class LanguageViewModel : ScreenModel {
    fun updateLanguage(language: String, onLanguageChanged: () -> Unit) {
        screenModelScope.launch {
            handleApiCall(
                request = { Ktor.client.put(updateLanguage(language)) },
                onSuccess = { onLanguageChanged() }
            )
        }
    }
}