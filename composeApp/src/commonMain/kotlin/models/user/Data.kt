package models.user

import kotlinx.serialization.Serializable
import models.UserProfile

@Serializable
data class Data(
    val active: Boolean? = null,
    val activeEmail: Boolean? = null,
    //val additionalDrivers: List<Any?>? = null,
    val changePassword: Boolean? = null,
    val createdBy: String? = null,
    val createdDate: String? = null,
    val dob: String? = null,
    val dobMonthAr: String? = null,
    val dobMonthEn: String? = null,
    val dobYearAr: String? = null,
    val dobYearEn: String? = null,
    var email: String? = null,
    val emailVerified: Boolean? = null,
    val enabled: Boolean? = null,
    val id: Int? = null,
    val lastModifiedBy: String? = null,
    val lastModifiedDate: String? = null,
    val name: String? = null,
    val nameAr: String? = null,
    val oldPassword: String? = null,
    val rememberMe: Boolean? = null,
    val roles: List<Role?>? = null,
    val sequenceId: String? = null,
    val userName: String? = null,
    //val userPermissionList: List<Any?>? = null,
    val userProfile: UserProfile? = null,
    val version: Int? = null
)