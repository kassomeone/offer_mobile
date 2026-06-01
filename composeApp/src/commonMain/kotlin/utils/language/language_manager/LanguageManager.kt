package utils.language.language_manager

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import utils.AppConstants.LANGUAGE
import utils.language.Strings
import utils.language.languages.ArabicStrings
import utils.language.languages.EnglishStrings

object LanguageManager {
    var currentStrings: Strings by mutableStateOf(ArabicStrings)
    var currentLanguage: String by mutableStateOf(LANGUAGE.ARABIC)

    fun isArabicLanguage() : Boolean{
        return currentLanguage == "ar"
    }

    fun isEnglishLanguage() : Boolean{
        return currentLanguage == "en"
    }

    fun switchLanguage(language: String) {
        currentLanguage = language
        currentStrings = if (language == LANGUAGE.ARABIC) ArabicStrings else EnglishStrings
    }
}