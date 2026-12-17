package com.rakshith.mypersonalos.ui.money

import java.util.Locale

internal const val AMOUNT_BACKSPACE = "back"

internal val EXPENSE_CATEGORY_DEFAULTS = listOf(
    "Food", "Transport", "Groceries", "Shopping", "Bills",
    "Health", "Entertainment", "Education", "Rent", "Other"
)

internal val INCOME_CATEGORY_DEFAULTS = listOf(
    "Salary", "Freelance", "Business", "Interest", "Gift", "Other"
)

internal fun categoryDefaults(isIncome: Boolean): List<String> =
    if (isIncome) INCOME_CATEGORY_DEFAULTS else EXPENSE_CATEGORY_DEFAULTS

private val expenseRules: List<Pair<String, List<String>>> = listOf(
    "Rent" to listOf("rent", "landlord", "lease"),
    "Bills" to listOf(
        "bill", "bills", "electricity", "current bill", "water bill", "wifi", "broadband",
        "recharge", "gas cylinder", "dth", "emi", "insurance", "postpaid"
    ),
    "Transport" to listOf(
        "uber", "ola", "cab", "taxi", "auto", "metro", "bus", "train", "fuel", "petrol",
        "diesel", "parking", "flight", "toll", "rapido"
    ),
    "Groceries" to listOf(
        "grocery", "groceries", "vegetable", "vegetables", "milk", "curd", "fruits",
        "bigbasket", "blinkit", "zepto", "dmart", "instamart", "kirana", "supermarket", "eggs"
    ),
    "Health" to listOf(
        "medicine", "medicines", "pharmacy", "medical", "doctor", "hospital", "clinic",
        "lab test", "dentist", "health", "tablets"
    ),
    "Entertainment" to listOf(
        "movie", "movies", "cinema", "netflix", "prime video", "hotstar", "spotify", "game",
        "concert", "party", "outing"
    ),
    "Education" to listOf(
        "course", "udemy", "coursera", "book", "books", "tuition", "fee", "fees", "class",
        "exam", "stationery"
    ),
    "Shopping" to listOf(
        "amazon", "flipkart", "myntra", "ajio", "shopping", "shirt", "clothes", "shoes",
        "dress", "electronics", "gadget", "gift"
    ),
    "Food" to listOf(
        "food", "lunch", "dinner", "breakfast", "snack", "snacks", "coffee", "tea", "cafe",
        "restaurant", "swiggy", "zomato", "dominos", "pizza", "burger", "dosa", "idli",
        "biryani", "meal", "eat", "canteen", "bakery", "juice", "chai"
    )
)

private val incomeRules: List<Pair<String, List<String>>> = listOf(
    "Salary" to listOf("salary", "payroll", "stipend", "wages", "payslip"),
    "Freelance" to listOf("freelance", "upwork", "fiverr", "client", "consulting", "invoice"),
    "Business" to listOf("business", "sales", "revenue", "shop", "profit"),
    "Interest" to listOf("interest", "dividend", "fd", "fixed deposit"),
    "Gift" to listOf("gift", "bonus", "cashback", "reward", "refund")
)

/**
 * Suggests a category from a short description the user typed, so they rarely
 * have to open the category picker. Uses whole-word matching so "coffee" never
 * gets mistaken for "fee".
 */
internal fun guessCategory(text: String, isIncome: Boolean): String? {
    val normalized = text.trim().lowercase(Locale.ROOT)
    if (normalized.isBlank()) return null
    val rules = if (isIncome) incomeRules else expenseRules
    for ((category, keywords) in rules) {
        if (keywords.any { keyword ->
                Regex("(^|[^a-z])${Regex.escape(keyword)}([^a-z]|$)").containsMatchIn(normalized)
            }
        ) {
            return category
        }
    }
    return null
}

/**
 * Handles one tap on the custom amount keypad: digits, decimal point and
 * backspace. Keeps amounts to 9 integer digits and 2 decimal places.
 */
internal fun applyAmountKey(current: String, key: String): String {
    if (key == AMOUNT_BACKSPACE) return current.dropLast(1)
    if (key == ".") {
        return when {
            current.contains('.') -> current
            current.isEmpty() -> "0."
            else -> "$current."
        }
    }
    if (key.length != 1 || key[0] !in '0'..'9') return current
    return if (current.contains('.')) {
        val decimals = current.substringAfter('.')
        if (decimals.length >= 2) current else current + key
    } else {
        when {
            current == "0" -> key
            current.length >= 9 -> current
            else -> current + key
        }
    }
}

/** Formats the raw keypad value with Indian digit grouping, e.g. 1234567 -> 12,34,567. */
internal fun formatAmountDisplay(raw: String): String {
    if (raw.isEmpty()) return "0"
    val whole = raw.substringBefore('.').trimStart('0').ifEmpty { "0" }
    val builder = StringBuilder()
    whole.forEachIndexed { index, digit ->
        builder.append(digit)
        val remaining = whole.length - 1 - index
        if (remaining > 0 && (remaining == 3 || (remaining > 3 && remaining % 2 == 1))) {
            builder.append(',')
        }
    }
    val decimals = if (raw.contains('.')) "." + raw.substringAfter('.') else ""
    return builder.toString() + decimals
}
