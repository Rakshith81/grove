# Grove: research and development plan

## Aranya 2.3.0 - Arena, Forge/Fuel upgrades, Assistant removed

- **Arena (new top-level space):** internal Cricket and Formula 1 tabs in a dedicated dark floodlit palette (never green chrome, works in both app themes). Cricket pulls public ESPNcricinfo live scores with India pinned; Formula 1 pulls the Jolpica calendar/standings plus Formula1.com headlines, showing next race, last podium, drivers' and constructors' tables, and paddock stories. Both tabs support pull-to-refresh, cache their last payload locally, and fetch only when Arena opens or is refreshed. Offline with cache shows a pinned "Offline - saved on this phone" banner above the saved content; offline with no cache shows a photo-led state card with Reconnect & refresh. A finished F1 season shows a Season Complete card naming the final race. No accounts, API keys or analytics.
- **Real Arena photography:** 14 bundled Wikimedia Commons photographs (freely licensed, attributed in `ARENA_PHOTO_CREDITS.md` and in an expandable in-app credits footer per tab) replace the earlier SVG Arena art across match, next-race/finale, podium, standings, news thumbnail, loading, standby/offline, header/tab/section roundels, saved-copy banner and Home room banner. Photos are cropped/darkened offline in `outputs/export_arena_photos.py`; nothing is loaded from the network at runtime.
- **The Forge & Fuel:** phases start collapsed, phase cards preview lift photos, empty phases offer one-tap recommended plans, weekly per-phase progress is shown, and Forge lifts can be reordered (drag handle, persisted order, TalkBack). Fuel reorder was intentionally not added; Forge/Fuel real Pexels photos remain bundled offline.
- **AI Assistant removed:** Assistant screen/ViewModels, Home tile, navigation route, chat/commands/actions, `RECORD_AUDIO` permission and speech query are removed; old `assistant` shortcuts redirect Home. Room v6 migration drops `ai_chat_messages`; old backups containing `chatMessages` still restore, ignoring that section. Existing Money, Tasks, Read & Listen, gym and diet data are preserved.
- **Verification:** debug build and unit tests (`ArenaParsersTest`, `ExerciseCatalogTest`) pass; emulator checks cover Arena online, offline with cache and offline without cache at 360dp and 411dp.

## Implementation status — 5 October 2026

The first end-to-end implementation pass now has the user's five main spaces, swipeable subpages, local Room records for Money, Tasks, Coach chat, and life spaces, add/edit/delete flows for money entries and tasks, reminder recovery, and two Android launcher widgets. Kotlin compilation and debug APK assembly succeeded. An Android 14 phone was used to launch the installed app and confirm Android registers both widget providers. This is a working foundation, not a claim that every long-form item in the original feature wish list is complete. Gemini Nano, on-device speech, and actual launcher-widget placement/actions still need phone-side feature checks.

## Project inspected

- Android application module: `:app`
- Package / application ID: `com.rakshith.mypersonalos`
- Kotlin + Jetpack Compose + Material 3; current source has Dashboard, Money, Tasks, English Coach, AI, Settings, and Life Tracker spaces.
- Current Gradle configuration declares AGP 9.4.1, Kotlin 2.2.10, compile/target SDK 37, minimum SDK 26, Java compatibility 11, and a Gradle JDK toolchain of 25.
- Navigation Compose and Room store local money records, tasks, habits, notes, life-space logs, and separate Assistant/English Coach histories. Gemini Nano uses the ML Kit Prompt API with runtime availability and model-download handling; there is no cloud provider or API key. Main sections and their listed subsections support horizontal swipe navigation.
- The Android SDK path is configured locally. Android Studio version, installed SDK packages, and emulator/device availability still need confirmation from the IDE/device.

## Reference applications and lessons

| Reference | Patterns worth learning from | Grove approach | Deliberately avoid |
| --- | --- | --- | --- |
| [Axio: Expense Tracker & Budget](https://play.google.com/store/apps/details?id=com.daamitt.walnut.app) and [Axio official site](https://www.axio.co.in/) | Monthly/daily spend views, budget limits and alerts, bill reminders, category summaries, and searchable transaction history. | Use a clear monthly overview, manual quick-add, category breakdowns, budget progress, and a simple investment contribution log. Keep amounts local and let users enter the records themselves. | Axio's SMS transaction import, credit products, live account data, and copied branding or exact interface. No UPI/bank feed in Grove.|
| [TickTick features](https://ticktick.com/features?language=en_us) and [official Help Center](https://help.ticktick.com/) | Quick task capture, priorities/lists, reminders, calendar views, habit check-ins, focus/Pomodoro, and progress statistics. | Carry those interaction patterns into Tasks, Habits, Schedule, and Study without reproducing the entire feature set before its foundations work. | No unnecessary complexity, collaboration, or cloud sync for a private single-user app.
| Android fitness/nutrition | No external tracker has been selected as a design authority yet. | Start with manual workout/food logging, reusable entries, clear units, and honest estimated nutrition. Add charts after persistent data and summaries are correct. | Do not invent precise nutrition values or imply a food-database match that has not been verified.

## Android technical references

- [Compose architecture and unidirectional data flow](https://developer.android.com/develop/ui/compose/architecture): composables render state and report events; ViewModels/state holders own screen state.
- [Room](https://developer.android.com/training/data-storage/room): suitable for structured offline records; use entities, DAOs, and a database behind repositories.
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore): use for small settings/preferences, not interconnected transaction and tracker histories.
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore): keep encryption key material non-exportable where supported; design encryption and recovery deliberately.
- [Gemini Nano / ML Kit GenAI](https://developer.android.com/ai/gemini-nano): local GenAI depends on eligible devices and offers specific APIs; it is not a guarantee of a general tutor model on every 6 GB phone. Benchmark on the actual device before choosing it.
- [SpeechRecognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer) and [TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech): Android speech services can provide speech input/output, but availability, language support, offline behavior, permissions, and lifecycle need device testing. This does not by itself provide continuous natural AI conversation.

## Proposed architecture

Keep the app understandable as one Gradle module initially, with clear package boundaries rather than prematurely splitting many modules:

1. `data/local`: Room database, entities, DAOs, migrations, backup/import code.
2. `data/repository`: repositories exposing `Flow` and suspend operations.
3. `domain`: shared models and calculations for finance, study, fitness, food, habits, goals, and tasks.
4. `ui`: Compose screens and ViewModels; state flows down and user events flow to ViewModels/repositories.
5. `security`: app lock, finance lock, and encryption/key handling, introduced after local data behavior is stable.
6. `ai`: conversation/teaching interface and explicit per-module permissions. Keep AI providers behind an interface; never put provider secrets in the APK. Keep finance excluded unless separately authorized.

Room should own durable structured records; DataStore should own settings such as theme, dashboard card preferences, and feature access choices. Use integer minor currency units (paise) rather than floating-point rupees for financial calculations. Keep transaction history append/edit/delete behavior explicit and confirm destructive or AI-triggered changes.

## User-selected navigation and dashboard

Bottom navigation: **Home · Money · Tasks · English Coach · AI Assistant**. Settings stays on the Home profile control. The Home feature tiles open Study, Fitness, Food, or Goals in separate spaces; swipe horizontally between those spaces. Habits live under Tasks. Keep Money manual-only and provide Income, Expenses, Budget, Statistics, and the simple Investments log. Tasks contains To-do, Calendar, Reminders, Habits, and Notes. English Coach contains Voice Conversation, Grammar Correction, Vocabulary, Weak Areas, and Practice. AI Assistant contains Chat, Commands, and App Actions, with explicit review before any write action.

```text
Home (feature tiles, daily plan, settings shortcut)
  Study ↔ Fitness ↔ Food ↔ Goals (swipe between isolated spaces)
  Tasks quick entry · Money summary · AI shortcut
Money: Income · Expenses · Budget · Statistics · Investments
Tasks: To-do · Calendar · Reminders · Habits · Notes
English Coach: Voice Conversation · Grammar Correction · Vocabulary · Weak Areas · Practice
AI Assistant: Chat · Commands · App Actions
Settings: privacy/access · backup · theme
```

## Phased roadmap

1. **Navigation and visual foundation — implemented:** colored Home tiles, separate feature destinations, five-section navigation, swipe navigation, and a light palette.
2. **Tasks — implemented first stage:** Room-backed to-do create/edit/delete/check flows, date/time scheduling, calendar, daily finish confirmation, habit check-ins, notes, notification permission handling, reboot/time-change recovery, and a task widget. Recurring tasks, subtasks, and richer weekly insights remain future work.
3. **Tracker spaces — implemented first stage:** persistent, separately keyed Study, Fitness, Food/Water, and Goals logs with focused dashboards and swipe navigation. Targets, streaks, charts, and editing tracker entries remain future work.
4. **Money — implemented first stage:** manual income/expense create/edit/search/filter/delete, monthly overview and budget, statistics, and contribution-only Investments. A monthly totals widget is included. Transaction date editing, category budgets, recurring items, CSV backup/restore, and broader reports remain future work.
5. **English Coach and AI Assistant — implemented first stage:** distinct swipeable tools, separate local chat histories, Gemini Nano generation/download flow, Android voice input/output, Commands, and confirmation-based task creation. Model availability and speech quality depend on the actual phone; persistent vocabulary/weak-area metrics and broader app actions remain future work.
6. **Privacy/security:** app/finance lock, Keystore-backed encryption plan, explicit AI access controls, data deletion, and privacy review.
7. **Release readiness — underway:** Kotlin compilation, debug APK assembly, Android 14 launch, and widget-provider registration are verified. Still verify real swipe/tap journeys, migrations with representative data, arithmetic, notification delivery after reboot, adding/using widgets, AI/speech availability on this phone, accessibility, screen sizes, and data export/restore before describing the app as release-ready.

## Limitations and decisions

- **Finance reference and privacy choice:** Axio's [Google Play listing](https://play.google.com/store/apps/details?id=com.daamitt.walnut.app) describes SMS-based expense tracking. Grove will borrow only general dashboard and budget interaction patterns; its finance records will be entered manually, with no SMS permission, UPI feed, or bank connection. Investment tracking will record contribution entries and calculate totals/trends only; no prices, valuations, or return forecasts.

- Gemini Nano availability is checked at runtime and can be absent on the user's phone. Its ML Kit Prompt API is currently beta. The app does not fall back to cloud AI or send the chat elsewhere. The installed phone still needs to be identified before benchmarking inference and memory.
- Cloud AI requires a backend or another secure credential strategy; private API keys must not be embedded in the APK. Any external service needs an explicit privacy decision.
- The current SDK/JDK declarations are recorded from Gradle files, not verified by a successful Gradle sync. Confirm compatibility in the installed Android Studio before changing versions.

## First small implementation step

The selected navigation, swipeable pages, local records, core Money/Task flows, and widget providers are implemented. Continue with interaction QA, widget placement/action verification, representative data migration checks, incomplete Coach actions, export/restore, and release-readiness cleanup. Investment scope remains manual entries and contribution totals only.

## Sources consulted

- Axio Google Play listing and official product site (linked above).
- TickTick official product features and Help Center (linked above).
- [ML Kit GenAI Prompt API for Gemini Nano](https://developers.google.com/ml-kit/genai/prompt/android/get-started), including runtime availability/download status and the current beta dependency.
- Android Developers official documentation on Compose architecture, Room, DataStore, Keystore, Gemini Nano/ML Kit GenAI, SpeechRecognizer, and TextToSpeech (linked above).



