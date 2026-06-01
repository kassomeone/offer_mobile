package presentation.BioMatricAuth

expect class FingerprintAuth() {
    fun isFingerprintAvailable(): Boolean
    suspend fun authenticate(): AuthResult
    fun cancelAuthentication()
}

sealed class AuthResult {
    object Success : AuthResult()
    data class Error(val message: String, val errorCode: Int = 0) : AuthResult()
    object Cancelled : AuthResult()
    object Failed : AuthResult()
    class Help(val helpMessage: String) : AuthResult()
}