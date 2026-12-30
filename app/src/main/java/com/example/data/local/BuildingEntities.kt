package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class UtilityType {
    GAS,
    WATER,
    ELECTRICITY,
    CHARGE,
}

enum class HalfYearPeriod {
    FIRST_HALF,
    SECOND_HALF,
}

enum class SplitMethod {
    BY_AREA,
    BY_OCCUPANTS,
    EQUAL_PER_UNIT,
}

@Entity(tableName = "building_units")
data class BuildingUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unitNumber: String,
    val residentName: String = "",
    val floor: Int = 1,
    val areaSqm: Double,
    val occupantsCount: Int,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bill_records")
data class BillRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val utilityType: String,
    val halfYearPeriod: String,
    val splitMethod: String,
    val totalAmount: Long,
    val billLabel: String,
    val unitRate: Double,
    val totalUnitsCount: Int,
    val totalAreaSqm: Double,
    val totalOccupants: Int,
    val excludedUnitsSummary: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val parsedUtilityType: UtilityType
        get() = UtilityType.entries.firstOrNull { it.name == utilityType } ?: UtilityType.GAS

    val parsedHalfYearPeriod: HalfYearPeriod
        get() = HalfYearPeriod.entries.firstOrNull { it.name == halfYearPeriod }
            ?: HalfYearPeriod.FIRST_HALF

    val parsedSplitMethod: SplitMethod
        get() = SplitMethod.entries.firstOrNull { it.name == splitMethod }
            ?: SplitMethod.BY_AREA
}

@Entity(
    tableName = "bill_unit_shares",
    foreignKeys = [
        ForeignKey(
            entity = BillRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("billId"), Index("unitId")],
)
data class BillUnitShareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val unitId: Long,
    val unitNumber: String,
    val residentName: String,
    val areaSqm: Double,
    val occupantsCount: Int,
    val sharePercentage: Double,
    val amountDue: Long,
    val isPaid: Boolean = false,
    val paidAt: Long? = null,
)

data class BillWithShares(
    @Embedded val bill: BillRecordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId",
    )
    val shares: List<BillUnitShareEntity>,
)

data class UnitLedgerEntry(
    val shareId: Long,
    val billId: Long,
    val unitId: Long,
    val unitNumber: String,
    val utilityType: String,
    val halfYearPeriod: String,
    val splitMethod: String,
    val billLabel: String,
    val billCreatedAt: Long,
    val amountDue: Long,
    val isPaid: Boolean,
    val paidAt: Long?,
) {
    val parsedUtilityType: UtilityType
        get() = UtilityType.entries.firstOrNull { it.name == utilityType } ?: UtilityType.GAS

    val parsedHalfYearPeriod: HalfYearPeriod
        get() = HalfYearPeriod.entries.firstOrNull { it.name == halfYearPeriod }
            ?: HalfYearPeriod.FIRST_HALF

    val parsedSplitMethod: SplitMethod
        get() = SplitMethod.entries.firstOrNull { it.name == splitMethod }
            ?: SplitMethod.BY_AREA
}
