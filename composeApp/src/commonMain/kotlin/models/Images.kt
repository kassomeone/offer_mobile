package models

import kotlinx.serialization.Serializable

@Serializable
data class Images(
    val FRONT: FRONT? = null,
    val REAR: FRONT? = null,
    val RIGHT: FRONT? = null,
    val LEFT: FRONT? = null,
    val VIN: FRONT? = null
)