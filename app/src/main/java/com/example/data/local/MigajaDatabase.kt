package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class MigajaTypeConverters {
    @TypeConverter
    fun fromIngredientKind(value: IngredientKind): String = value.name

    @TypeConverter
    fun toIngredientKind(value: String): IngredientKind = IngredientKind.valueOf(value)

    @TypeConverter
    fun fromHouseholdUnit(value: HouseholdUnit): String = value.name

    @TypeConverter
    fun toHouseholdUnit(value: String): HouseholdUnit = HouseholdUnit.valueOf(value)

    @TypeConverter
    fun fromMovementType(value: MovementType): String = value.name

    @TypeConverter
    fun toMovementType(value: String): MovementType = MovementType.valueOf(value)

    @TypeConverter
    fun fromCashEntryType(value: CashEntryType): String = value.name

    @TypeConverter
    fun toCashEntryType(value: String): CashEntryType = CashEntryType.valueOf(value)
}

@Database(
    entities = [
        IngredientEntity::class,
        RecipeEntity::class,
        RecipeIngredientEntity::class,
        InventoryMovementEntity::class,
        CashEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(MigajaTypeConverters::class)
abstract class MigajaDatabase : RoomDatabase() {
    abstract fun migajaDao(): MigajaDao

    companion object {
        @Volatile
        private var INSTANCE: MigajaDatabase? = null

        fun getInstance(context: Context): MigajaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MigajaDatabase::class.java,
                    "migaja_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
