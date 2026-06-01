package models.user

import kotlinx.serialization.Serializable

@Serializable
data class Action(
    val active: Boolean? = null,
    val code: String? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val hibernateLazyInitializer: HibernateLazyInitializer? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val name: String? = null,
    val serialNum: Int? = null,
    val version: Int? = null
)