package com.simplemacro.tracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun TrackerScreen(store: TrackerStore) {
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
            item { MacroSummary(totals, goals) }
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
