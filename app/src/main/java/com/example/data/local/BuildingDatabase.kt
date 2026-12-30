package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BuildingUnitEntity::class,
        BillRecordEntity::class,
        BillUnitShareEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class BuildingDatabase : RoomDatabase() {
    abstract fun buildingDao(): BuildingDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE building_units ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE building_units SET sortOrder = id")
                db.execSQL("ALTER TABLE bill_records ADD COLUMN excludedUnitsSummary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bill_unit_shares ADD COLUMN paidAt INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bill_unit_shares_unitId ON bill_unit_shares(unitId)")
            }
        }

        @Volatile
        private var instance: BuildingDatabase? = null

        fun getInstance(context: Context): BuildingDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BuildingDatabase::class.java,
                    "building_manager.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
