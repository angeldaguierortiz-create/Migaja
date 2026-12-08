package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MigajaDao {

    // Ingredients
    @Query("SELECT * FROM ingredients ORDER BY name ASC")
    fun observeIngredients(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun getIngredientById(id: Long): IngredientEntity?

    @Query("SELECT COUNT(*) FROM ingredients")
    suspend fun countIngredients(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Update
    suspend fun updateIngredient(ingredient: IngredientEntity)

    // Recipes
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY COALESCE(lastBakedAt, createdAt) DESC")
    fun observeRecipesWithIngredients(): Flow<List<RecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    fun observeRecipeById(recipeId: Long): Flow<RecipeWithIngredients?>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    suspend fun getRecipeWithIngredients(recipeId: Long): RecipeWithIngredients?

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredients(items: List<RecipeIngredientEntity>)

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteRecipeIngredientsForRecipe(recipeId: Long)

    // Inventory Movements
    @Query("SELECT * FROM inventory_movements ORDER BY timestamp DESC")
    fun observeInventoryMovements(): Flow<List<InventoryMovementEntity>>

    @Insert
    suspend fun insertInventoryMovement(movement: InventoryMovementEntity): Long

    // Cash Entries
    @Query("SELECT * FROM cash_entries ORDER BY timestamp DESC")
    fun observeCashEntries(): Flow<List<CashEntryEntity>>

    @Insert
    suspend fun insertCashEntry(entry: CashEntryEntity): Long

    @Query("DELETE FROM cash_entries WHERE id = :id")
    suspend fun deleteCashEntry(id: Long)
}
