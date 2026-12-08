package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: IngredientKind,
    val currentStockBase: Double,
    val minStockBase: Double,
    val capacityBase: Double,
    val costPerBaseUnitUsd: Double,
    val previousCostPerBaseUnitUsd: Double? = null,
    val gramsPerCup: Double = 140.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val baseYield: Int,
    val yieldUnitName: String = "galletas",
    val laborPercent: Double = 30.0,
    val profitMarginPercent: Double = 45.0,
    val customSellingPriceUsd: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastBakedAt: Long? = null
)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("recipeId"), Index("ingredientId")]
)
data class RecipeIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val ingredientId: Long,
    val inputQuantity: Double,
    val inputUnit: HouseholdUnit,
    val baseQuantity: Double
)

data class RecipeIngredientWithDetails(
    @Embedded val recipeIngredient: RecipeIngredientEntity,
    @Relation(
        parentColumn = "ingredientId",
        entityColumn = "id"
    )
    val ingredient: IngredientEntity
)

data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        entity = RecipeIngredientEntity::class,
        parentColumn = "id",
        entityColumn = "recipeId"
    )
    val items: List<RecipeIngredientWithDetails>
)

@Entity(tableName = "inventory_movements")
data class InventoryMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ingredientId: Long? = null,
    val ingredientNameSnapshot: String,
    val recipeId: Long? = null,
    val recipeNameSnapshot: String? = null,
    val type: MovementType,
    val quantityDeltaBase: Double,
    val unitLabel: String,
    val amountUsd: Double,
    val bcvRateSnapshot: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cash_entries")
data class CashEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: CashEntryType,
    val title: String,
    val categoryLabel: String,
    val amountUsd: Double,
    val bcvRateSnapshot: Double,
    val recipeId: Long? = null,
    val recipeNameSnapshot: String? = null,
    val ingredientId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)
