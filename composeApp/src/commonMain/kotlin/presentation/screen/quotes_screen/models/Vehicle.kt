package presentation.screen.quotes_screen.models

import kotlinx.serialization.Serializable

@Serializable
data class Vehicle(
    val accidentCount: String? = null,
    val approved: String? = null,
    val customCard: String? = null,
    val deductibleValue: Int? = null,
    var drivers: List<Driver>? = null,
    val id: Int = 0,
    val insuranceType: Int? = null,
    var km: String? = null,
    val referenceNo: String? = null,
    val sellerNationalId: String? = null,
    val sequenceNumber: String? = null,
    val specificationCodeIds: List<Int>? = null,
    val specifications: List<Specification?>? = null,
    var transmission: Int? = 2,
    val vehicleAgencyRepair: Int? = null,
    val vehicleMajorColorCode: String? = null,
    val vehicleMaker: String? = null,
    val vehicleModel: String? = null,
    val vehicleModelYear: String? = null,
    val vehicleModification: Boolean? = null,
    val vehicleModificationDetails: String? = null,
    val vehicleOvernightParkingLocationCode: String? = null,
    val vehiclePlateNumber: Int? = null,
    val vehiclePlateText1: String? = null,
    val vehiclePlateText2: String? = null,
    val vehiclePlateText3: String? = null,
    val vehicleUseCode: Int? = null,
    val vehicleValue: Int? = null
)