package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildingDao {
    @Query("SELECT * FROM building_units ORDER BY sortOrder ASC, id ASC")
    fun observeAllUnits(): Flow<List<BuildingUnitEntity>>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM building_units")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnit(unit: BuildingUnitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<BuildingUnitEntity>)

    @Update
    suspend fun updateUnit(unit: BuildingUnitEntity)

    @Update
    suspend fun updateUnits(units: List<BuildingUnitEntity>)

    @Query("DELETE FROM building_units WHERE id = :unitId")
    suspend fun deleteUnitById(unitId: Long)

    @Transaction
    @Query("SELECT * FROM bill_records ORDER BY createdAt DESC")
    fun observeAllBillsWithShares(): Flow<List<BillWithShares>>

    @Query(
        """
        SELECT
            s.id AS shareId,
            s.billId AS billId,
            s.unitId AS unitId,
            s.unitNumber AS unitNumber,
            b.utilityType AS utilityType,
            b.halfYearPeriod AS halfYearPeriod,
            b.splitMethod AS splitMethod,
            b.billLabel AS billLabel,
            b.createdAt AS billCreatedAt,
            s.amountDue AS amountDue,
            s.isPaid AS isPaid,
            s.paidAt AS paidAt
        FROM bill_unit_shares s
        INNER JOIN bill_records b ON b.id = s.billId
        ORDER BY b.createdAt DESC, s.id DESC
        """,
    )
    fun observeAllLedgerEntries(): Flow<List<UnitLedgerEntry>>

    @Insert
    suspend fun insertBillRecord(bill: BillRecordEntity): Long

    @Insert
    suspend fun insertBillShares(shares: List<BillUnitShareEntity>)

    @Transaction
    suspend fun insertBillWithShares(
        bill: BillRecordEntity,
        sharesBuilder: (billId: Long) -> List<BillUnitShareEntity>,
    ): Long {
        val billId = insertBillRecord(bill)
        insertBillShares(sharesBuilder(billId))
        return billId
    }

    @Query("UPDATE bill_unit_shares SET isPaid = :isPaid, paidAt = :paidAt WHERE id = :shareId")
    suspend fun updateSharePaidStatus(shareId: Long, isPaid: Boolean, paidAt: Long?)

    @Query("DELETE FROM bill_records WHERE id = :billId")
    suspend fun deleteBillById(billId: Long)
}
