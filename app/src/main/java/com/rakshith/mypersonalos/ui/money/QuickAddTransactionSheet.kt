package com.rakshith.mypersonalos.ui.money

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.common.categoryVisual
import com.rakshith.mypersonalos.ui.common.epochToLocalDate
import com.rakshith.mypersonalos.ui.common.epochToUtcDateMillis
import com.rakshith.mypersonalos.ui.common.localDateToEpochMillis
import com.rakshith.mypersonalos.ui.common.utcDateMillisToLocalDate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val keypadRows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf(".", "0", AMOUNT_BACKSPACE)
)

/**
 * Fast, low-effort money entry.
 *
 * The amount keypad is always visible, the category is pre-selected from the
 * user's recent and frequent choices (or guessed from the description), the
 * date defaults to Today, and the title falls back to the category name.
 * Description, note and date are optional extras behind small pills.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTransactionSheet(
    initialIncome: Boolean,
    initialTransaction: Transaction? = null,
    initialDateMillis: Long = System.currentTimeMillis(),
    categorySuggestions: (Boolean) -> List<String>,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: String, isIncome: Boolean, dateMillis: Long, note: String) -> Unit
) {
    val editing = initialTransaction != null
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var income by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.isIncome ?: initialIncome)
    }
    var category by remember(initialTransaction?.id) {
        val starting = initialTransaction?.category?.takeIf { it.isNotBlank() }
            ?: categorySuggestions(income).firstOrNull { it != "Other" }
            ?: "Other"
        mutableStateOf(starting)
    }
    var categoryTouched by remember(initialTransaction?.id) { mutableStateOf(initialTransaction != null) }
    var amount by remember(initialTransaction?.id) {
        mutableStateOf(initialTransaction?.amountPaise?.let { amountText(it) }.orEmpty())
    }
    var title by remember(initialTransaction?.id) { mutableStateOf(initialTransaction?.title.orEmpty()) }
    var note by remember(initialTransaction?.id) { mutableStateOf(initialTransaction?.note.orEmpty()) }
    var date by remember(initialTransaction?.id) {
        mutableStateOf(
            initialTransaction?.let { epochToLocalDate(it.dateMillis) } ?: epochToLocalDate(initialDateMillis)
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    var showMoreCategories by remember { mutableStateOf(false) }

    val allOptions = (listOf(category) + categorySuggestions(income) + categoryDefaults(income))
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
    val hasMore = allOptions.size > 6
    val visibleCategories = if (!hasMore) {
        allOptions
    } else {
        (listOf(category) + allOptions.filterNot { it == category || it == "Other" }).take(5)
    }

    val valid = amount.toDoubleOrNull()?.let { it > 0.0 } == true
    val formattedAmount = formatAmountDisplay(amount)
    val today = LocalDate.now()
    val dateLabel = when (date) {
        today -> "Today, " + date.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    }

    fun switchIncome(next: Boolean) {
        if (next == income) return
        income = next
        category = categorySuggestions(next).firstOrNull { it != "Other" } ?: "Other"
        categoryTouched = false
        guessCategory(title, next)?.let { category = it }
        showMoreCategories = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                width = 36.dp,
                height = 4.dp,
                color = accent.copy(alpha = 0.35f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (editing) "EDIT ENTRY" else "NEW ENTRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        if (editing) "Edit entry" else if (income) "Add income" else "Add expense",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                IncomeExpenseToggle(income = income, onSelect = ::switchIncome)
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Amount display — the first thing the eye lands on.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "₹",
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (valid) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        formattedAmount,
                        fontFamily = FontFamily.Serif,
                        fontSize = 42.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (valid) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (income) "INCOME" else "EXPENSE",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "CATEGORY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                if (!categoryTouched) {
                    Text(
                        "Auto-sorts from description",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                } else {
                    Text(
                        "Tap to change",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            CategoryFlow(
                names = visibleCategories,
                selected = category,
                showMore = hasMore,
                onSelect = { picked ->
                    category = picked
                    categoryTouched = true
                },
                onMore = { showMoreCategories = true }
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaPill(
                    icon = Icons.Default.CalendarMonth,
                    text = dateLabel,
                    highlighted = date != today,
                    onClick = { showDatePicker = true }
                )
                MetaPill(
                    icon = Icons.Default.EditNote,
                    text = title.ifBlank { note.ifBlank { "Add description / note" } },
                    highlighted = title.isNotBlank() || note.isNotBlank(),
                    onClick = { showDetails = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Custom numeric keypad keeps the system keyboard away and the flow quick.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            KeypadKey(
                                key = key,
                                onClick = { amount = applyAmountKey(amount, key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    val parsed = amount.toDoubleOrNull()
                    if (parsed != null && parsed > 0.0) {
                        val finalCategory = category.trim().ifBlank { "Other" }
                        val finalTitle = title.trim().ifBlank { finalCategory }
                        onSave(
                            finalTitle,
                            parsed,
                            finalCategory,
                            income,
                            localDateToEpochMillis(date),
                            note.trim()
                        )
                    }
                },
                enabled = valid,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = onAccent,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    when {
                        editing -> "Save changes"
                        income -> "Save income"
                        else -> "Save expense"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (valid) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "· ₹$formattedAmount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = epochToUtcDateMillis(localDateToEpochMillis(date))
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { date = utcDateMillisToLocalDate(it) }
                    showDatePicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showDetails) {
        EntryDetailsDialog(
            initialTitle = title,
            initialNote = note,
            onDismiss = { showDetails = false },
            onDone = { newTitle, newNote ->
                title = newTitle
                note = newNote
                if (!categoryTouched) {
                    guessCategory(newTitle, income)?.let { category = it }
                }
                showDetails = false
            }
        )
    }

    if (showMoreCategories) {
        AlertDialog(
            onDismissRequest = { showMoreCategories = false },
            title = { Text("Choose category", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CategoryFlow(
                        names = allOptions,
                        selected = category,
                        showMore = false,
                        onSelect = { picked ->
                            category = picked
                            categoryTouched = true
                            showMoreCategories = false
                        },
                        onMore = {}
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoreCategories = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun IncomeExpenseToggle(income: Boolean, onSelect: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(false to "Expense", true to "Income").forEach { (value, label) ->
            val selected = income == value
            Surface(
                onClick = { onSelect(value) },
                shape = RoundedCornerShape(50),
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Text(
                    label,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryFlow(
    names: List<String>,
    selected: String,
    showMore: Boolean,
    onSelect: (String) -> Unit,
    onMore: () -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        names.forEach { name ->
            CategoryChip(
                name = name,
                selected = name == selected,
                onClick = { onSelect(name) }
            )
        }
        if (showMore) {
            Surface(
                onClick = onMore,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MoreHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "More",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val visual = categoryVisual(name)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                visual.icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(5.dp))
            Text(
                name,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 12.5.sp,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MetaPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (highlighted) accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = if (highlighted) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KeypadKey(
    key: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (key == AMOUNT_BACKSPACE) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Delete last digit",
                    modifier = Modifier.size(21.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    key,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun EntryDetailsDialog(
    initialTitle: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onDone: (title: String, note: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var note by remember { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Entry details", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GroveTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Description (optional)",
                    placeholder = "Lunch with friends, Uber, Salary…"
                )
                GroveTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Note (optional)",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
                Text(
                    "Leave description blank and the category name is used. Keywords like “coffee”, “uber” or “rent” auto-sort the category.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { onDone(title, note) }) { Text("Done") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun amountText(paise: Long): String =
    BigDecimal.valueOf(paise, 2).stripTrailingZeros().toPlainString()
