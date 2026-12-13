package com.rakshith.mypersonalos.ui.assistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.ui.money.MoneyViewModel
import com.rakshith.mypersonalos.ui.tasks.Priority
import com.rakshith.mypersonalos.ui.tasks.TaskViewModel
import com.rakshith.mypersonalos.ui.tasks.data.AiChatMessageEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Currency
import java.util.Locale
import java.util.UUID

/** A reliable, private on-device command assistant. It works without an AI model or network. */
class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TaskDatabase.get(application).taskDao()
    val messages: Flow<List<AiChatMessageEntity>> = dao.observeAiMessages(CONVERSATION)
    var isBusy = false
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
        if (normalized.contains("correct") || normalized.contains("grammar") || normalized.startsWith("fix: ")) {
            val sentence = input.substringAfter(':', input).trim().replace(Regex("\\s+"), " ")
            val corrected = sentence.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                .replace(Regex("\\bi\\b"), "I")
                .let { if (it.isNotEmpty() && it.last() !in ".?!") "$it." else it }
            return "Suggested correction: $corrected\nThis is a simple offline writing check, so review the wording before using it."
        }
        if (normalized in listOf("hi", "hello", "hey", "hi there")) return "Hi! I can summarize your recorded money, review today’s tasks, or add a task. Try ‘add task finish my report’."
        return "I’m your private, offline helper. I can add a task, summarize this month’s recorded income and expenses, show today’s task progress, or make a basic English correction. Try one of those commands."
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
