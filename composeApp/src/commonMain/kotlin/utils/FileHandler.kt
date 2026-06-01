package utils

interface FileHandler {
    fun getFilePath(fileName: String): String
    fun saveFile(fileName: String, byteArray: ByteArray)
}
