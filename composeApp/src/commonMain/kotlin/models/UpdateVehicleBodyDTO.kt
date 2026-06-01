package models


import kotlinx.serialization.Serializable
@Serializable
data class UpdateVehicleBodyDTO(
    val vehicleOvernightParkingLocationCode: Int = 0,
    val accidentCount: String = "",
    val vehicleModification: Boolean = false,
    val vehicleModificationDetails: String? = null,
    val km: Int = 0,
    val transmission: Int = 0,
    val approved: String = "",
    val specificationCodeIds: List<Int>? = null,
    val vehicleUseCode: Int = 0,
    val vehicleValue: String = "",
    val insuranceType: Int = 0,
    val vehicleAgencyRepair: Int = 0,
    val referenceNo: String = "",

    val vehicleMaker: String = "",
    val vehicleMakerId: String = "",
    val vehicleModel: String = "",
    val vehicleModelId: String = "",
    val vehicleChassis: String = "",


    /*val id: Int = 0,
    val identificationType: Int = 0,
    val transferOwnership: Int = 0,
    val modification: String = "",
    val capacity: Int = 0,
    val vehicleRegExpiryDate: String = "",
    val vehicleMajorColorCode: String = "",
    val manufactureYear: String = "",
    val deductibleValue: Int = 0,
    val policy_holder_id: Int = 0,*/
)
