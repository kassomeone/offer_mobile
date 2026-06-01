package models.user

import kotlinx.serialization.Serializable

@Serializable
data class RolePermission(
    val active: Boolean? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val featureAction: FeatureAction? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val version: Int? = null
)