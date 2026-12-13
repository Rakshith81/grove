# Grove - implementation brief

## Objective

Finish the existing Kotlin/Jetpack Compose app as a polished, private Android app that works end to end. Each major function must have its own clear space and relevant data. Do not treat a screen mock-up as a working feature. The user asked to complete the app, add home-screen widgets, and produce an installable APK. Continue through implementation and build verification without stopping after a proposal; explain device-dependent limitations plainly.

## Navigation and presentation

Use colorful, legible Material 3 styling, consistent spacing, clear icons, useful empty states, and layouts for common phone sizes. Horizontal swiping must move between pages; tabs/chips may remain as synchronized shortcuts, but the user must not need a “next page” button.

- **Home:** useful daily summary and shortcuts to focused spaces.
- **Money:** swipe pages for Overview, Income, Expenses, Budget, Statistics, and Investments.
- **Tasks:** swipe pages for To-do, Calendar, Reminders, Habits, and Notes.
- **English Coach:** swipe pages for Voice Conversation, Grammar Correction, Vocabulary, Weak Areas, and Practice.
- **AI Assistant:** swipe pages for Chat, Commands, and App Actions.
- **Life spaces:** Study, Fitness, Food & Water, and Goals each have focused screens and their own records; allow swiping between them.
- **Settings:** accurate privacy/storage information. Never show a control that does not perform its advertised action.

## Reference patterns and product boundaries

- Learn interaction patterns from [Money Tracker finance apps](https://play.google.com/store/search?q=Money%20Tracker&c=apps) and the previously discussed Axio reference: quick manual entry, readable monthly summaries, category breakdowns, budgets, searchable records, and clear reports. Keep Grove's own identity; do not copy branding, assets, or exact screens.
- Learn task organization from [Microsoft To Do](https://support.microsoft.com/en-us/todo/): quick capture, a focused daily list, due dates, reminders, priorities, notes, and visible completion state.
- Finance is **manual tracking only**. Do not add UPI/payment processing, SMS scraping, bank linking, real-time transaction feeds, or stock-price lookups. Investments are user-entered contributions and totals only; do not imply live market values or returns.
- This is a private, offline-first app. Use Room locally; no cloud account/backend is required for current scope. Never send money data to AI.
- AI may use Gemini Nano through Android/ML Kit only when available and ready. Voice depends on the phone's supported services and permissions. Never echo input as if it were an AI answer, claim an unavailable model works, or silently send data to a cloud model. Require user review before AI changes app records.

## Acceptance checklist

### Navigation

- Every main space and listed subsection has a focused page.
- Swipes advance/back across Money, Tasks, Coach, Assistant, and Life spaces. Tabs/chips stay synchronized and can jump directly.
- Dashboard/widget shortcuts open the intended area. Switching spaces never mixes records or displays fabricated values.

### Money

- Add, edit, search/filter, and delete manual income/expense entries; confirm destructive actions.
- Store currency as integer paise, validate positive values, and preserve dates while editing unless changed by the user.
- Persist budget changes; calculate month totals, budget use/remaining, and category summaries from saved entries only.
- Track investment contributions and totals; clearly label the manual-only scope.
- Preserve records after restart and refresh dashboards/widgets when entries change.

### Tasks and life spaces

- Tasks support title, notes, priority, date, optional time/reminder, checkbox completion, edit/delete, and predictable sorting.
- Calendar selection shows the selected date's tasks. Finish-day confirms before completing remaining tasks.
- Reminders handle notification permission, denied permission, reboot/time changes, and never reschedule for completed or past tasks.
- Habits store a daily check-in per habit/date. Notes persist and can be deleted.
- Study, fitness, food/water, and goal data persist in their own spaces. Summaries use user-entered data only; nutrition numbers are labeled as estimates.

### English Coach and AI

- Persist chat history locally, with separate Assistant and Coach histories.
- Grammar, vocabulary, weak-area review, practice, voice, and app actions must perform the selected behavior, not just change a label.
- Report model/device availability honestly. A model download action must download the supported model or explain why unavailable.
- Request microphone access only when voice input starts; stop/release voice resources when leaving.
- Require review before creating/changing records; never expose finance data to AI.

### Widgets and privacy

- Register discoverable launcher widgets. Today’s Tasks shows today's records, supports completion, refreshes after edits, and opens Tasks. Monthly Money shows this month's income/expenses/net, refreshes after edits, and opens Money.
- Describe local Room storage, backup, encryption, and biometric-lock status accurately. Do not claim encryption beyond Android's private storage or a biometric lock unless implemented.
- Request only needed Android permissions and explain failures in context.

## Engineering and delivery

- Inspect repository instructions, code, and database schemas before editing. Preserve existing records with Room migrations. Keep code understandable, currency arithmetic integer-based, and database work off the UI thread.
- Verify with Kotlin compile and `assembleDebug`. Run on an emulator/device when available; test widget actions and persistence where possible. Do not claim checks that were not performed.
- Create an installable debug APK at `outputs/Grove-debug.apk`. Play Store publication and release signing are out of scope unless requested.
- Report what works, what was verified, and all remaining limitations. Do not call a requested placeholder feature complete.
