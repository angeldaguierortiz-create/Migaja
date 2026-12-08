package com.example.data.local

enum class IngredientKind(
    val baseUnitShort: String,
    val baseUnitFull: String,
    val labelEs: String
) {
    SOLID_G("g", "gramos", "Sólido (g)"),
    LIQUID_ML("ml", "mililitros", "Líquido (ml)"),
    UNIT("und", "unidades", "Por unidad")
}

enum class HouseholdUnit(
    val shortLabel: String,
    val fullLabel: String
) {
    GRAMS("g", "Gramos (g)"),
    MILLILITERS("ml", "Mililitros (ml)"),
    CUP("taza", "Taza"),
    TABLESPOON("cda", "Cucharada (cda)"),
    TEASPOON("cdta", "Cucharadita (cdta)"),
    UNIT("und", "Unidad (und)")
}

enum class MovementType(val labelEs: String) {
    PURCHASE("Compra"),
    BAKE("Horneado"),
    ADJUSTMENT("Ajuste")
}

enum class CashEntryType(val labelEs: String) {
    SALE("Venta"),
    INGREDIENT_PURCHASE("Compra de insumo"),
    EXTRA_EXPENSE("Gasto extra"),
    LABOR_ACCRUAL("Mano de obra")
}
