package models.user

import kotlinx.serialization.Serializable

@Serializable
data class FeatureAction(
    val action: Action? = null,
    val active: Boolean? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val status: Boolean? = null,
    val version: Int? = null
)