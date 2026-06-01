package models.user

import kotlinx.serialization.Serializable

@Serializable
data class Role(
    val active: Boolean? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val description: String? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val name: String? = null,
    val rolePermissionList: List<RolePermission?>? = null,
    val version: Int? = null
)