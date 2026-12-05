package com.simplemacro.tracker

import java.text.NumberFormat
import java.util.UUID

data class Macros(
    val calories: Double? = null,
    val protein: Double? = null,
    val carbs: Double? = null,
    val fat: Double? = null,
) {
    val isEmpty: Boolean get() = listOf(calories, protein, carbs, fat).all { it == null }

    operator fun plus(other: Macros) = Macros(
        sum(calories, other.calories),
        sum(protein, other.protein),
        sum(carbs, other.carbs),
        sum(fat, other.fat),
    )

    private fun sum(a: Double?, b: Double?): Double? =
        if (a == null && b == null) null else (a ?: 0.0) + (b ?: 0.0)
}

data class Entry(
    val macros: Macros,
    val name: String = "",
    val id: String = UUID.randomUUID().toString(),
)

data class Goals(val calories: Double = 2000.0, val protein: Double = 100.0)

fun List<Entry>.totals(): Macros = fold(Macros()) { total, entry -> total + entry.macros }

fun parseAmount(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..1_000_000.0 }

fun formatAmount(amount: Double): String =
    NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 }.format(amount)

fun Double?.inputText(): String = this?.let {
    java.math.BigDecimal.valueOf(it).stripTrailingZeros().toPlainString()
}.orEmpty()
