package utils

import SharedHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import isClient
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import models.LoggedUser

object LogInManager {
    var loggedIn: Boolean by mutableStateOf(false)

    fun setLoggedInValue(isLoggedIn: Boolean) {
        loggedIn = isLoggedIn

        SharedHelper.put(
            AppConstants.SharedPreferenceKeys.LOGGED_IN,
            isLoggedIn
        )
    }

    fun clearData(){ SharedHelper.clearData() }
    fun LoggedUser.saveUser() {
        val jsonString = Json.encodeToString(LoggedUser.serializer(), this)
        SharedHelper.put(
            AppConstants.SharedPreferenceKeys.LOGGED_IN_USER,
            jsonString
        )
    }


    fun getLoggedInUser(): LoggedUser? {
        val jsonString = SharedHelper.getString(AppConstants.SharedPreferenceKeys.LOGGED_IN_USER)

        // Check if jsonString is null or empty
        return if (!jsonString.isNullOrEmpty()) {
            try {
                // Deserialize the JSON string into a LoggedUser object
                Json.decodeFromString<LoggedUser>(jsonString)
            } catch (e: Exception) {
                // Log the error if deserialization fails
                println("Error deserializing user: ${e.message}")
                null
            }
        } else {
            // Return null if jsonString is empty or null
            null
        }
    }

    fun setUserRole() {
        val loggedInUser = getLoggedInUser()

        loggedInUser?.user?.roles?.forEach { role ->
            isClient = role.name == "ROLE_CLIENT"
        }?:false
    }

}