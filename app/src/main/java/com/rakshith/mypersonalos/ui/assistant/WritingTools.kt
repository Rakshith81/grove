package com.rakshith.mypersonalos.ui.assistant

import java.util.Locale

/**
 * Small, deterministic writing helpers. They run in microseconds on the phone
 * and never send text anywhere. This is deliberately not a language model: it
 * fixes the mechanical things (spacing, contractions, capitals, filler) and
 * leaves judgement to the person writing.
 */
object WritingTools {

    private val contractions = linkedMapOf(
        "dont" to "don't",
        "doesnt" to "doesn't",
        "didnt" to "didn't",
        "isnt" to "isn't",
        "wasnt" to "wasn't",
        "werent" to "weren't",
        "cant" to "can't",
        "couldnt" to "couldn't",
        "wouldnt" to "wouldn't",
        "shouldnt" to "shouldn't",
        "wont" to "won't",
        "havent" to "haven't",
        "hasnt" to "hasn't",
        "hadnt" to "hadn't",
        "im" to "I'm",
        "ive" to "I've",
        "youre" to "you're",
        "theyre" to "they're",
        "weve" to "we've",
        "thats" to "that's",
        "whats" to "what's",
        "lets" to "let's",
        "alot" to "a lot",
        "teh" to "the",
        "adn" to "and",
        "definately" to "definitely",
        "seperate" to "separate",
        "occured" to "occurred",
        "recieve" to "receive"
    )

    private val expansions = linkedMapOf(
        "can't" to "cannot",
        "won't" to "will not",
        "don't" to "do not",
        "doesn't" to "does not",
        "didn't" to "did not",
        "isn't" to "is not",
        "aren't" to "are not",
        "wasn't" to "was not",
        "weren't" to "were not",
        "haven't" to "have not",
        "hasn't" to "has not",
        "hadn't" to "had not",
        "couldn't" to "could not",
        "wouldn't" to "would not",
        "shouldn't" to "should not",
        "I'm" to "I am",
        "I've" to "I have",
        "I'll" to "I will",
        "we're" to "we are",
        "we've" to "we have",
        "they're" to "they are",
        "they've" to "they have",
        "you're" to "you are",
        "you've" to "you have",
        "it's" to "it is",
        "that's" to "that is",
        "there's" to "there is",
        "let's" to "let us"
    )

    private val wordy = linkedMapOf(
        "in order to" to "to",
        "due to the fact that" to "because",
        "at this point in time" to "now",
        "in the event that" to "if",
        "a large number of" to "many",
        "the majority of" to "most",
        "in spite of the fact that" to "although",
        "for the purpose of" to "to",
        "with regard to" to "about",
        "in the near future" to "soon",
        "make a decision" to "decide",
        "provide assistance" to "help"
    )

    fun polish(raw: String): String {
        var text = raw.trim().replace(Regex("\\s+"), " ")
        text = text.replace(Regex("\\s+([,.!?;:])"), "$1")
        contractions.forEach { (from, to) -> text = replaceWord(text, from, to) }
        text = text.replace(Regex("\\bi\\b"), "I")
        text = capitalizeSentences(text)
        return ensureEnd(text)
    }

    fun formal(raw: String): String {
        var text = polish(raw)
        expansions.forEach { (from, to) -> text = replaceWord(text, from, to) }
        val swaps = mapOf(
            "hey" to "Hello",
            "hi" to "Hello",
            "thanks" to "Thank you",
            "gonna" to "going to",
            "wanna" to "want to",
            "gotta" to "need to",
            "kids" to "children",
            "stuff" to "items"
        )
        swaps.forEach { (from, to) -> text = replaceWord(text, from, to) }
        text = capitalizeSentences(text)
        return ensureEnd(text)
    }

    fun shorten(raw: String): String {
        var text = polish(raw)
        wordy.forEach { (from, to) -> text = replaceWord(text, from, to) }
        text = text.replace(
            Regex("\\b(really|very|just|actually|basically|simply|quite)\\s+", RegexOption.IGNORE_CASE),
            ""
        )
        text = text.replace(Regex("\\s+"), " ").trim()
        text = capitalizeSentences(text)
        return ensureEnd(text)
    }

    private fun replaceWord(text: String, from: String, to: String): String =
        text.replace(Regex("\\b${Regex.escape(from)}\\b", RegexOption.IGNORE_CASE), to)

    private fun capitalizeSentences(text: String): String =
        Regex("(^|[.!?]\\s+)([a-z])").replace(text) { match ->
            match.groupValues[1] + match.groupValues[2].uppercase(Locale.getDefault())
        }

    private fun ensureEnd(text: String): String =
        if (text.isNotEmpty() && text.last() !in ".!?") "$text." else text
}
