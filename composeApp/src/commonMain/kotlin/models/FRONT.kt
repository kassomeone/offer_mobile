package models

import kotlinx.serialization.Serializable

@Serializable
data class FRONT(
    val content: String? = null,
    val fileId: String? = null,
    val fileName: String? = null,
    val fileURI: String? = null,
    val imageSource: String? = null
)