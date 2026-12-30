package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.BillRecordEntity
import com.example.data.local.BillUnitShareEntity
import com.example.data.local.BillWithShares
import com.example.data.local.BuildingDao
import com.example.data.local.BuildingUnitEntity
import com.example.data.local.ThemePreference
import com.example.data.local.UnitLedgerEntry
import com.example.domain.BillCalculationResult
import kotlinx.coroutines.flow.Flow

class BuildingRepository(
    private val dao: BuildingDao,
    private val preferences: AppPreferences,
) {
    val units: Flow<List<BuildingUnitEntity>> = dao.observeAllUnits()
    val billsWithShares: Flow<List<BillWithShares>> = dao.observeAllBillsWithShares()
    val ledgerEntries: Flow<List<UnitLedgerEntry>> = dao.observeAllLedgerEntries()
    val themePreference: Flow<ThemePreference> = preferences.themePreference
    val buildingName: Flow<String> = preferences.buildingName
    val hasCustomUnitOrder: Flow<Boolean> = preferences.hasCustomUnitOrder

    suspend fun addUnit(
        unitNumber: String,
        residentName: String,
        floor: Int,
        areaSqm: Double,
        occupantsCount: Int,
    ) {
        val nextSortOrder = dao.getMaxSortOrder() + 1
        dao.insertUnit(
            BuildingUnitEntity(
                unitNumber = unitNumber.trim(),
                residentName = residentName.trim(),
                floor = floor,
                areaSqm = areaSqm,
                occupantsCount = occupantsCount,
                sortOrder = nextSortOrder,
            ),
        )
    }

    suspend fun addUnitsBatch(units: List<BuildingUnitEntity>) {
        val startOrder = dao.getMaxSortOrder() + 1
        val ordered = units.mapIndexed { index, unit ->
            unit.copy(sortOrder = startOrder + index)
        }
        dao.insertUnits(ordered)
    }

    suspend fun updateUnit(unit: BuildingUnitEntity) {
        dao.updateUnit(unit)
    }

    suspend fun persistUnitsOrder(
        reorderedUnits: List<BuildingUnitEntity>,
        isCustomManualOrder: Boolean = true,
    ) {
        val updated = reorderedUnits.mapIndexed { index, unit ->
            unit.copy(sortOrder = index)
        }
        dao.updateUnits(updated)
        preferences.setHasCustomUnitOrder(isCustomManualOrder)
    }

    suspend fun deleteUnit(unitId: Long) {
        dao.deleteUnitById(unitId)
    }

    suspend fun saveCalculatedBill(
        result: BillCalculationResult,
        billLabel: String,
    ): Long {
        val excludedSummary = result.excludedUnits.joinToString(separator = "، ") { it.unitNumber }
        val record = BillRecordEntity(
            utilityType = result.utilityType.name,
            halfYearPeriod = result.halfYearPeriod.name,
            splitMethod = result.splitMethod.name,
            totalAmount = result.totalAmount,
            billLabel = billLabel.trim(),
            unitRate = result.unitRate,
            totalUnitsCount = result.totalUnitsCount,
            totalAreaSqm = result.totalAreaSqm,
            totalOccupants = result.totalOccupants,
            excludedUnitsSummary = excludedSummary,
        )
        return dao.insertBillWithShares(record) { billId ->
            result.shares.map { share ->
                BillUnitShareEntity(
                    billId = billId,
                    unitId = share.unit.id,
                    unitNumber = share.unit.unitNumber,
                    residentName = share.unit.residentName,
                    areaSqm = share.unit.areaSqm,
                    occupantsCount = share.unit.occupantsCount,
                    sharePercentage = share.sharePercentage,
                    amountDue = share.amountDue,
                    isPaid = false,
                    paidAt = null,
                )
            }
        }
    }

    suspend fun setSharePaid(shareId: Long, isPaid: Boolean) {
        val paidAt = if (isPaid) System.currentTimeMillis() else null
        dao.updateSharePaidStatus(shareId = shareId, isPaid = isPaid, paidAt = paidAt)
    }

    suspend fun deleteBill(billId: Long) {
        dao.deleteBillById(billId)
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        preferences.setThemePreference(mode)
    }

    suspend fun setBuildingName(name: String) {
        preferences.setBuildingName(name)
    }
}
