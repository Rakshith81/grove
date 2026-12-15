package com.rakshith.mypersonalos.ui.assistant

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.ui.money.MoneyViewModel
import com.rakshith.mypersonalos.ui.money.buildSpendingInsights
import com.rakshith.mypersonalos.ui.tasks.Priority
import com.rakshith.mypersonalos.ui.tasks.TaskViewModel
import com.rakshith.mypersonalos.ui.tasks.data.AiChatMessageEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Currency
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** A reliable, private on-device command assistant. It works without an AI model or network. */
class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TaskDatabase.get(application).taskDao()
    val messages: Flow<List<AiChatMessageEntity>> = dao.observeAiMessages(CONVERSATION)
    var isBusy by mutableStateOf(false)
        private set

    fun send(text: String, tasks: TaskViewModel, money: MoneyViewModel) {
        val prompt = text.trim()
        if (prompt.isEmpty() || isBusy) return
        isBusy = true
        viewModelScope.launch {
            dao.saveAiMessage(message("user", prompt))
            val answer = respond(prompt, tasks, money)
            dao.saveAiMessage(message("assistant", answer))
            isBusy = false
        }
    }

    fun clear() = viewModelScope.launch { dao.clearAiMessages(CONVERSATION) }

    private fun respond(input: String, tasks: TaskViewModel, money: MoneyViewModel): String {
        val normalized = input.lowercase(Locale.ROOT).trim()
        val addTask = Regex("^(?:please\\s+)?(?:(?:add|create|remember)\\s+(?:a\\s+)?task(?:\\s+to)?\\s+|remind me to\\s+)(.+)$", RegexOption.IGNORE_CASE)
            .find(input)?.groupValues?.get(1)?.trim()?.trimEnd('.', '!')
        if (addTask != null && addTask.isNotBlank()) {
            tasks.addTask(addTask, "Added from AI Assistant", Priority.MEDIUM, LocalDate.now().toString(), "", false)
            return "Added ‘$addTask’ to today’s tasks. You can find it in Tasks."
        }

        writingCommand(input)?.let { (style, body) ->
            val rewritten = when (style) {
                "formal" -> WritingTools.formal(body)
                "shorten" -> WritingTools.shorten(body)
                else -> WritingTools.polish(body)
            }
            return "Suggested rewrite:\n\n$rewritten\n\nThis is a mechanical pass — spacing, contractions, capitals and filler words only. " +
                "Review the meaning before you send it."
        }

        val asksForReading = listOf(
            "advice", "insight", "insights", "suggest", "how am i doing", "how am i",
            "doing this month", "reading"
        ).any { normalized.contains(it) }
        if (asksForReading) {
            val insights = buildSpendingInsights(
                month = YearMonth.now(),
                transactions = money.transactions,
                budgetPaise = money.monthBudgetPaise,
                investedPaise = money.currentMonthInvestedPaise
            )
            return if (insights.isEmpty()) {
                "There is nothing to read yet. Add an expense or income entry and ask again."
            } else {
                "A reading of this month:\n\n" +
                    insights.take(3).joinToString("\n\n") { "• ${it.title}\n${it.detail}" } +
                    "\n\nThese are observations from your own entries, not financial advice."
            }
        }

        if (normalized.contains("money") || normalized.contains("income") || normalized.contains("expense") || normalized.contains("spending") || normalized.contains("budget")) {
            val income = currency(money.currentMonthIncomePaise)
            val expenses = currency(money.currentMonthExpensePaise)
            val net = currency(money.currentMonthIncomePaise - money.currentMonthExpensePaise)
            return "Your recorded totals this month are $income income and $expenses expenses. Net recorded balance: $net. These are based only on entries you added in Money Tracker."
        }
        if (normalized.contains("task") || normalized.contains("today") || normalized.contains("plan")) {
            val today = tasks.tasksFor(LocalDate.now().toString())
            val done = today.count { it.isCompleted }
            val pending = today.count { !it.isCompleted }
            return if (today.isEmpty()) "You have no tasks scheduled for today. Try ‘add task call the dentist’ to create one."
            else "Today you have ${today.size} task${if (today.size == 1) "" else "s"}: $done complete and $pending remaining. ${today.filterNot { it.isCompleted }.take(3).joinToString { it.title }}"
        }
        if (normalized in listOf("hi", "hello", "hey", "hi there")) {
            return "Hi! I can add a task, read this month’s money, check today’s tasks, or polish a sentence. " +
                "Try ‘add task finish my report’ or ‘polish: i dont think this is right’."
        }
        return "I’m your private, offline helper. I can add a task, read this month’s spending, show today’s task progress, " +
            "or rewrite a sentence. Try ‘polish: …’, ‘formal: …’, ‘shorten: …’, ‘how am I doing this month’, " +
            "or ‘add task call the dentist’."
    }

    /**
     * Recognises either an explicit prefix (`polish: …`, `formal: …`, `shorten: …`)
     * or a natural sentence (`make this formal: …`). Returns the style plus the
     * text to work on, and null when the message is not a writing request.
     */
    private fun writingCommand(input: String): Pair<String, String>? {
        val text = input.trim()
        Regex("^(polish|formal|shorten|simplify|correct|fix)\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE)
            .find(text)
            ?.let { match ->
                val style = when (match.groupValues[1].lowercase(Locale.ROOT)) {
                    "formal" -> "formal"
                    "shorten", "simplify" -> "shorten"
                    else -> "polish"
                }
                return style to match.groupValues[2]
            }
        Regex("^make (?:this|it|that) (formal|shorter|polished|simpler)\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE)
            .find(text)
            ?.let { match ->
                val style = if (match.groupValues[1].equals("formal", true)) "formal" else "shorten"
                return style to match.groupValues[2]
            }
        return null
    }

    private fun message(sender: String, text: String) = AiChatMessageEntity(
        id = UUID.randomUUID().toString(), conversationKey = CONVERSATION, sender = sender,
        text = text, createdAtMillis = System.currentTimeMillis()
    )

    private fun currency(paise: Long): String = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        currency = Currency.getInstance("INR")
        maximumFractionDigits = 0
    }.format(paise / 100.0)

    companion object { private const val CONVERSATION = "assistant-local" }
}
