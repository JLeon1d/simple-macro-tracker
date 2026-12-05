package com.simplemacro.tracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
internal fun EntryDialog(entry: Entry?, dismiss: () -> Unit, save: (Entry) -> Unit, delete: (() -> Unit)?) {
    var name by rememberSaveable { mutableStateOf(entry?.name.orEmpty()) }
    var calories by rememberSaveable { mutableStateOf(entry?.macros?.calories.inputText()) }
    var protein by rememberSaveable { mutableStateOf(entry?.macros?.protein.inputText()) }
    var carbs by rememberSaveable { mutableStateOf(entry?.macros?.carbs.inputText()) }
    var fat by rememberSaveable { mutableStateOf(entry?.macros?.fat.inputText()) }
    val macros = Macros(parseAmount(calories), parseAmount(protein), parseAmount(carbs), parseAmount(fat))
    val valid = !macros.isEmpty && listOf(calories, protein, carbs, fat).all { it.isBlank() || parseAmount(it) != null }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(if (entry == null) "Add entry" else "Edit entry") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Fill in any amounts you know.")
                AmountField("Calories (kcal)", calories, { calories = it })
                AmountField("Protein (g)", protein, { protein = it })
                AmountField("Carbs (g)", carbs, { carbs = it })
                AmountField("Fat (g)", fat, { fat = it })
                OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(),
                    label = { Text("Name (optional)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done))
                if (delete != null) {
                    TextButton(onClick = delete) { Text("Delete entry", color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = { save(entry?.copy(macros = macros, name = name.trim()) ?: Entry(macros, name.trim())) },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
    )
}

@Composable
internal fun GoalsDialog(goals: Goals, dismiss: () -> Unit, save: (Goals) -> Unit) {
    var calories by rememberSaveable { mutableStateOf(goals.calories.inputText()) }
    var protein by rememberSaveable { mutableStateOf(goals.protein.inputText()) }
    val kcal = parseAmount(calories)
    val grams = parseAmount(protein)
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Daily goals") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reference amounts, not limits. Choose goals appropriate to your needs.")
                AmountField("Calories (kcal)", calories, { calories = it },
                    invalid = kcal == null || kcal < 1500.0)
                AmountField("Protein (g)", protein, { protein = it },
                    invalid = grams == null || grams <= 0.0)
                if (kcal != null && kcal < 1500.0) Text("Enter a calorie goal of at least 1,500 kcal.")
            }
        },
        confirmButton = {
            Button(
                enabled = kcal != null && kcal >= 1500.0 && grams != null && grams > 0.0,
                onClick = { if (kcal != null && grams != null) save(Goals(kcal, grams)) },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AmountField(
    label: String, value: String, change: (String) -> Unit,
    invalid: Boolean = value.isNotBlank() && parseAmount(value) == null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = invalid,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
    )
}
