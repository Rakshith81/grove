package com.rakshith.mypersonalos.ui.money

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.ui.common.epochToUtcDateMillis
import com.rakshith.mypersonalos.ui.common.formatMoney
import com.rakshith.mypersonalos.ui.common.localDateToEpochMillis
import com.rakshith.mypersonalos.ui.common.utcDateMillisToLocalDate
import com.rakshith.mypersonalos.ui.theme.incomeColor
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val expenseCategories = listOf(
    "Food", "Groceries", "Transport", "Shopping", "Bills", "Health",
    "Entertainment", "Education", "Rent", "Other"
)

private val incomeCategories = listOf(
    "Salary", "Freelance", "Business", "Interest", "Gift", "Other"
)

private fun amountText(paise: Long?): String =
    paise?.let { BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString() } ?: ""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    initialIncome: Boolean,
    initialTransaction: Transaction? = null,
    initialDateMillis: Long = System.currentTimeMillis(),
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: String, isIncome: Boolean, dateMillis: Long, note: String) -> Unit
) {
    var title by remember(initialTransaction?.id) { mutableStateOf(initialTransaction?.title.orEmpty()) }
    var amount by remember(initialTransaction?.id) { mutableStateOf(amountText(initialTransaction?.amountPaise)) }
    var category by remember(initialTransaction?.id) { mutableStateOf(initialTransaction?.category.orEmpty()) }
    var income by remember(initialTransaction?.id, initialIncome) {
        mutableStateOf(initialTransaction?.isIncome ?: initialIncome)
    }
    var note by remember(initialTransaction?.id) { mutableStateOf(initialTransaction?.note.orEmpty()) }
    var date by remember(initialTransaction?.id) {
        mutableStateOf(
            initialTransaction?.let { com.rakshith.mypersonalos.ui.common.epochToLocalDate(it.dateMillis) }
                ?: com.rakshith.mypersonalos.ui.common.epochToLocalDate(initialDateMillis)
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val numericAmount = amount.toDoubleOrNull()
    val valid = title.isNotBlank() && numericAmount != null && numericAmount > 0.0
    val suggestions = if (income) incomeCategories else expenseCategories
    val accent = if (income) incomeColor() else MaterialTheme.colorScheme.error

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTransaction == null) "Add entry" else "Edit entry", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = !income,
                        onClick = { income = false; if (category.isBlank()) category = "Food" },
                        label = { Text("Expense") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = income,
                        onClick = { income = true; if (category.isBlank()) category = "Salary" },
                        label = { Text("Income") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Description") },
                    placeholder = { Text(if (income) "Monthly salary" else "Lunch with friends") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { value ->
                        if (value.isEmpty() || value.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) amount = value
                    },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = amount.isNotBlank() && (numericAmount == null || numericAmount <= 0.0),
                    supportingText = {
                        if (amount.isNotBlank() && (numericAmount == null || numericAmount <= 0.0)) {
                            Text("Enter an amount greater than zero")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(suggestions) { option ->
                        FilterChip(
                            selected = category.equals(option, true),
                            onClick = { category = option },
                            label = { Text(option) }
                        )
                    }
                }

                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Text(
                        date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    if (valid && numericAmount != null) {
                        onSave(title, numericAmount, category.ifBlank { "Other" }, income, localDateToEpochMillis(date), note)
                    }
                }
            ) { Text(if (initialTransaction == null) "Add entry" else "Save changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = epochToUtcDateMillis(localDateToEpochMillis(date)))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = utcDateMillisToLocalDate(it) }
                    showDatePicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, amount: Double, dateMillis: Long, note: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Mutual fund") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val numericAmount = amount.toDoubleOrNull()
    val valid = name.isNotBlank() && numericAmount != null && numericAmount > 0.0
    val types = listOf("Mutual fund", "Stocks", "Gold", "Fixed deposit", "Crypto", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log an investment", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Name") },
                    placeholder = { Text("Index fund SIP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    amount,
                    { value ->
                        if (value.isEmpty() || value.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) amount = value
                    },
                    label = { Text("Amount invested (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = amount.isNotBlank() && (numericAmount == null || numericAmount <= 0.0),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Type", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option) }
                        )
                    }
                }
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Text(
                        date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                OutlinedTextField(
                    note,
                    { note = it },
                    label = { Text("Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Manual contribution log only. No live prices, valuations or bank access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    if (valid && numericAmount != null) {
                        onSave(name, category, numericAmount, localDateToEpochMillis(date), note)
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = epochToUtcDateMillis(localDateToEpochMillis(date)))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = utcDateMillisToLocalDate(it) }
                    showDatePicker = false
                }) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun BudgetDialog(
    title: String,
    initialPaise: Long,
    supportingText: String? = null,
    onDismiss: () -> Unit,
    onRemove: (() -> Unit)? = null,
    onSave: (Double) -> Unit
) {
    var amount by remember { mutableStateOf(if (initialPaise > 0L) amountText(initialPaise) else "") }
    val numericAmount = amount.toDoubleOrNull()
    val valid = numericAmount != null && numericAmount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    amount,
                    { value ->
                        if (value.isEmpty() || value.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) amount = value
                    },
                    label = { Text("Monthly limit (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = amount.isNotBlank() && !valid,
                    modifier = Modifier.fillMaxWidth()
                )
                supportingText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (initialPaise > 0L && onRemove != null) {
                    TextButton(onClick = onRemove) { Text("Remove this limit") }
                }
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = { if (numericAmount != null) onSave(numericAmount) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
