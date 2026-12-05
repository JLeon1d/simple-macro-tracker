package com.simplemacro.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = TrackerStore(this)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) {
                TrackerScreen(store)
            }
        }
    }
}

private val lightColors = lightColorScheme(
    primary = Color(0xFF245D46),
    secondary = Color(0xFF396A9B),
    background = Color(0xFFF7F8F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EEE7),
    onBackground = Color(0xFF1B2922),
    onSurface = Color(0xFF1B2922),
)
private val darkColors = darkColorScheme(
    primary = Color(0xFF9ED6B6),
    secondary = Color(0xFFAAC9F2),
    background = Color(0xFF131D18),
    surface = Color(0xFF1D2922),
    surfaceVariant = Color(0xFF35463D),
)

@Composable
private fun TrackerScreen(store: TrackerStore) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    var dateText by rememberSaveable { mutableStateOf(today.toString()) }
    val date = LocalDate.parse(dateText)
    var goals by remember { mutableStateOf(store.goals()) }
    var entries by remember(date) { mutableStateOf(store.entries(date)) }
    var showGoals by rememberSaveable { mutableStateOf(false) }
    // An empty id opens a new entry; null means no dialog.
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val totals = entries.totals()

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalDate.now()
            if (now != today) {
                if (dateText == today.toString() && editingId == null) dateText = now.toString()
                today = now
            }
            delay(10_000)
        }
    }

    fun updateEntries(updated: List<Entry>) {
        store.saveEntries(date, updated)
        entries = updated
        editingId = null
    }

    Scaffold(
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = { editingId = "" },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(54.dp),
                ) {
                    Text("+  Add entry", style = MaterialTheme.typography.titleMedium)
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SIMPLE MACRO", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp)
                        Text("Daily journal", style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showGoals = true }) { Text("Goals") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { dateText = date.minusDays(1).toString() },
                        modifier = Modifier.semantics { contentDescription = "Previous day" }) {
                        Text("‹", fontSize = 28.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            when (date) {
                                today -> "Today"
                                today.minusDays(1) -> "Yesterday"
                                else -> date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (date != today) {
                            TextButton(onClick = { dateText = today.toString() }) { Text("Back to today") }
                        }
                    }
                    TextButton(onClick = { dateText = date.plusDays(1).toString() },
                        enabled = date < today,
                        modifier = Modifier.semantics { contentDescription = "Next day" }) {
                        Text("›", fontSize = 28.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            MacroRing("Calories", totals.calories, goals.calories, "kcal",
                                MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            MacroRing("Protein", totals.protein, goals.protein, "g",
                                MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SmallTotal("Carbs", totals.carbs, Modifier.weight(1f))
                            SmallTotal("Fat", totals.fat, Modifier.weight(1f))
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Entries", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Text("${entries.size} logged", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (entries.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Nothing logged yet", style = MaterialTheme.typography.titleMedium)
                        Text("Add any macros you know. Leave the rest blank.",
                            textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(entries.asReversed(), key = { it.id }) { entry ->
                Card(
                    onClick = { editingId = entry.id },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.name.ifBlank { "Quick entry" }, fontWeight = FontWeight.SemiBold)
                            val m = entry.macros
                            Text(
                                listOfNotNull(
                                    m.calories?.let { "${formatAmount(it)} kcal" },
                                    m.protein?.let { "${formatAmount(it)} g protein" },
                                    m.carbs?.let { "${formatAmount(it)} g carbs" },
                                    m.fat?.let { "${formatAmount(it)} g fat" },
                                ).joinToString("  ·  "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    editingId?.let { id ->
        val existing = entries.find { it.id == id }
        EntryDialog(
            entry = existing,
            dismiss = { editingId = null },
            save = { entry ->
                updateEntries(if (existing == null) entries + entry else entries.map {
                    if (it.id == entry.id) entry else it
                })
            },
            delete = existing?.let { { updateEntries(entries.filterNot { it.id == id }) } },
        )
    }
    if (showGoals) GoalsDialog(goals, { showGoals = false }) {
        store.saveGoals(it)
        goals = it
        showGoals = false
    }
}

@Composable
private fun MacroRing(
    label: String, total: Double?, goal: Double, unit: String, color: Color, modifier: Modifier,
) {
    val progress = ((total ?: 0.0) / goal).coerceIn(0.0, 1.0).toFloat()
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .semantics(mergeDescendants = true) {},
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val line = 10.dp.toPx()
                val inset = line / 2
                val arcSize = Size(size.width - line, size.height - line)
                drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(line))
                if (progress > 0f) {
                    drawArc(color, -90f, progress * 360f, false, Offset(inset, inset), arcSize,
                        style = Stroke(line, cap = StrokeCap.Round))
                }
            }
            Column(Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatAmount(total ?: 0.0), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("/ ${formatAmount(goal)} $unit", style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SmallTotal(label: String, amount: Double?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(amount?.let { "${formatAmount(it)} g" } ?: "—", style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EntryDialog(entry: Entry?, dismiss: () -> Unit, save: (Entry) -> Unit, delete: (() -> Unit)?) {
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
private fun GoalsDialog(goals: Goals, dismiss: () -> Unit, save: (Goals) -> Unit) {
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
