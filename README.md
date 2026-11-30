<div align="center">

<img src="docs/assets/banner.svg" alt="MacaoAI banner — Macao the owl beside the wordmark and the tagline: speak a new language before you land." width="100%">

# MacaoAI 🦉

**Speak a new language before you land.**

A voice-first AI language tutor for Android. Twenty languages, real conversations with Macao the owl, gentle corrections — and not a single multiple-choice tap in sight.

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Gemini](https://img.shields.io/badge/AI-Google%20Gemini-8E75B2?logo=googlegemini&logoColor=white)](https://ai.google.dev)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com)
<br>
[![Languages](https://img.shields.io/badge/Languages-20-E8572A)](#languages)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20%C2%B7%20Android%207.0-blue)](https://developer.android.com/about/versions/nougat)
[![Build](https://img.shields.io/badge/Build-assembleDebug-4CAF50)](#quick-start)
[![License](https://img.shields.io/badge/License-All%20rights%20reserved-lightgrey)](#license)

[![Download the Android build](https://img.shields.io/badge/Download-Android%20build-E8572A?logo=googledrive&logoColor=white)](https://drive.google.com/drive/folders/1KP5S5Tz6LfRE7uN5G0Ezn4PrqnNqLHgZ)
[Quick start](#quick-start) · [Features](#features) · [Tech stack](#tech-stack) · [Contributing](#contributing)

</div>

MacaoAI is an Android app built with **Kotlin** and **Jetpack Compose**, backed by a **Node.js + Express** API, **Firebase**, and **Google Gemini**. It replaces tap-the-right-answer drills with a speaking loop: you talk, Macao listens, scores your pronunciation, corrects you kindly, and keeps the conversation going — for fifteen topics, across twenty languages, from A1 to C2.

<a name="why"></a>

## 🧭 Why MacaoAI?

Most apps teach you to *recognise* a language. Trips, interviews and awkward pharmacy counters ask you to *produce* it.

| The usual language app | MacaoAI |
| :--- | :--- |
| Rewards tapping the right tile | **Voice-first loop** — ASR listens, pronunciation is scored, TTS replies in a native voice |
| Scripted dialogues that repeat by day three | **Infinite AI conversation** across a 15-topic curriculum with anti-repetition memory |
| Classroom phrases with no context | **Situation missions** set in Haneda Airport, Ryokan Sakura and Matsumoto Kiyoshi |
| Red X's and lost hearts | **Gentle corrections**, retry support and a 0.75× slow-mode replay |
| A meaningless XP counter | **CEFR A1–C2 tracking** plus a four-axis fluency score |
| Progress erased when the app closes | **Checkpoints** saved to Firestore *and* locally, resumable turn by turn |
| Quitting in week one | **Streaks, freezes, weekly momentum and global leaderboards** |

<br>

<a name="showcase"></a>

## 🎬 A look at the app

<div align="center">

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/hero-owl.png" alt="Macao the owl wearing sky-blue headphones, ready for a conversation" width="300">
      <br>
      <strong>AI Talk</strong>
      <br>
      <sub>Talk out loud with an endlessly patient tutor</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/mission-owl.png" alt="Macao the owl with a suitcase and boarding pass, heading to the airport mission" width="300">
      <br>
      <strong>Situation Missions</strong>
      <br>
      <sub>Five-step roleplay for the moments that matter</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/analytics-owl.png" alt="Macao the owl reviewing a rising progress chart" width="300">
      <br>
      <strong>Fluency Analytics</strong>
      <br>
      <sub>Accuracy, speaking, vocabulary and consistency</sub>
    </td>
  </tr>
</table>

</div>

<div align="center">

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/preview-ai-talk.svg" alt="AI Talk screen mockup: a Japanese conversation, a 92 pronunciation score and a gentle correction about the particle へ." width="300">
      <br>
      <sub><strong>AI Talk</strong> — live transcript, score, correction, slow mode</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/preview-progress.svg" alt="Progress screen mockup: CEFR A2 badge, 78 out of 100 fluency score, four fluency bars, a 12-day streak and a 35-day activity heatmap." width="300">
      <br>
      <sub><strong>Progress</strong> — CEFR level, fluency axes, streak and heatmap</sub>
    </td>
  </tr>
</table>

<sub>UI mockups — sample learner data.</sub>

</div>

<a name="features"></a>

## ✨ Key features

<table>
  <tr>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-mic.svg" alt="" width="34">
      <h3>AI Talk with Macao</h3>
      <p>Infinite, non-repeating voice conversation powered by Gemini. Live partial transcripts, a 0–100 pronunciation score, gentle contextual fixes and replies in the target language with romanisation and English meaning.</p>
    </td>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-plane.svg" alt="" width="34">
      <h3>Situation Missions</h3>
      <p>Five steps per mission: listen to the scene, learn the signage, verify documents, speak the challenge, collect XP and a cultural tip. Airport arrival, hotel check-in and the pharmacy counter.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-sparkle.svg" alt="" width="34">
      <h3>Pronunciation coaching</h3>
      <p>Hybrid on-device and cloud speech recognition, validated against native script and romanisation. Slow mode drops TTS to 0.75× and strips romanisation so you hear pure pronunciation.</p>
    </td>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-map.svg" alt="" width="34">
      <h3>Gamified learning path</h3>
      <p>A winding island map of completed, current and locked stages with stars, chests and boss levels. Unlocks are evaluated server-side against completed lessons and average accuracy.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-chart.svg" alt="" width="34">
      <h3>Streaks &amp; fluency analytics</h3>
      <p>Current and longest streak, yearly active days, streak freezes, a 35-day heatmap, weekly momentum bars and a four-axis fluency score — all timezone-aware.</p>
    </td>
    <td width="50%" valign="top">
      <img src="docs/assets/icon-trophy.svg" alt="" width="34">
      <h3>Global leaderboards</h3>
      <p>Today, this week and all-time rankings with a top-three podium, rank movement deltas, country flags, and the signed-in learner pinned even outside the top slots.</p>
    </td>
  </tr>
</table>

<details>
<summary><strong>Everything else that ships in v1</strong></summary>

<br>

- **20 languages** with native script, romanisation and right-to-left support for Arabic.
- **CEFR A1–C2 profile** with speaking accuracy, pronunciation accuracy, vocabulary retention and error rate.
- **Achievements** — medals, certifications, strongest topics and an XP history chart.
- **Authentication** — email/password, Google Sign-In via Credential Manager, OTP, password reset.
- **Account tools** — switch learning language, Cloudinary avatar upload, account deletion.
- **Resilience** — automatic primary/backup API failover and an analytics sanitiser that guards every chart against partial payloads.

</details>

<a name="how-it-works"></a>

## 🧠 How it works

1. **Pick a language and a level.** A five-step setup captures native language, target language, proficiency, motivation and age group — then compiles your curriculum.
2. **Talk to Macao.** Hold the mic, speak, and get a score, a correction and a natural reply. Every turn is checkpointed to Firestore and to the device.
3. **Take it outside.** Run a five-step situation mission, keep the streak alive, and watch the CEFR level and fluency axes move.

<a name="tech-stack"></a>

## 🛠 Tech stack

| Layer | What we use |
| :--- | :--- |
| **Language & UI** | Kotlin `2.2.10` · Jetpack Compose (BOM `2026.02.01`) · Material 3 |
| **Build** | Android Gradle Plugin `9.1.1` · Gradle version catalog · JDK 11 · min SDK 24, target SDK 37 |
| **Architecture** | Clean MVVM + unidirectional data flow, Coroutines, `StateFlow`, repository/DTO layer |
| **Networking** | Retrofit `2.11.0` · OkHttp `4.12.0` · Gson · custom failover + Firebase JWT interceptors |
| **Backend** | Node.js 18+ · Express `4.19` · Firebase Admin `13.6` · `express-rate-limit` |
| **Data & identity** | Firebase Authentication · Cloud Firestore · Cloudinary for avatars |
| **AI** | Google Gemini via `@google/generative-ai`, with anti-repetition prompt memory |
| **Audio** | Android `SpeechRecognizer` (on-device + cloud fallback) · `TextToSpeech` |
| **Media & testing** | Coil `2.6.0` · JUnit 4 · Espresso · Compose UI Test |

<details>
<summary><strong>🎨 Design language — “Mindful Brown”</strong></summary>

<br>

| Token | Hex | Role |
| :--- | :--- | :--- |
| `AppBackground` | `#F7F4F2` | Warm paper canvas |
| `MindfulBrown` | `#5C3D2E` | Brand, headlines, primary buttons |
| `OrangeAccent` | `#E8572A` | CTAs, recording state, highlights |
| `GoldAccent` | `#FFBF00` | XP, checkpoints, streaks |
| `PurpleLevel` | `#9B59B6` → `#6C3483` | Active learning nodes |
| `Sky` | `#2E86DE` | The blue dot on the “i”, audio accents |

Typography pairs **Clash Grotesk** for display with **Inter** for UI text. Cards use 20–28dp radii, the bottom navigation is a floating 40dp pill, and the mascot appears wherever the app needs to be encouraging rather than loud.

</details>

<a name="quick-start"></a>

## 🚀 Quick start

**Prerequisites**

- Android Studio Ladybug / Meerkat or newer (AGP `9.1.1`, Kotlin `2.2.10`)
- JDK 11+
- An Android device or emulator on **Android 7.0 (API 24)+** with Google Play Services and a microphone

```bash
# 1. Clone
git clone https://github.com/dev-Lavi/Macao-Ai.git
cd Macao-Ai

# 2. Open the project in Android Studio and let Gradle sync finish
#    (or keep going on the command line)

# 3. Build a debug APK
./gradlew assembleDebug          # macOS / Linux
.\gradlew.bat assembleDebug      # Windows
```

The APK lands in `app/build/outputs/apk/debug/`. You can also hit **Run ▶** in Android Studio.

<details>
<summary><strong>🔥 Firebase setup (required for auth &amp; Firestore)</strong></summary>

<br>

1. Create a Firebase project with **Authentication** (Email/Password + Google) and **Cloud Firestore** enabled.
2. Download `google-services.json` from the Firebase console.
3. Drop it at `app/google-services.json` — the Google Services Gradle plugin picks it up automatically.

Without this file the app compiles but sign-in and every cloud-backed screen will fail.

</details>

<details>
<summary><strong>🔌 Pointing the app at a local API</strong></summary>

<br>

The client talks to the companion Express API and fails over automatically to a backup instance. To use a local server instead, edit `app/src/main/java/ai/macao/app/data/network/MacaoApiClient.kt`:

```kotlin
// Android emulator reaches the host machine on 10.0.2.2
private const val BASE_URL = "http://10.0.2.2:10000/api/v1/"
```

Start that API on port `10000`, and make sure `/health` responds before launching the app. All endpoints expect `Authorization: Bearer <Firebase ID token>` apart from the health check.

</details>

<details>
<summary><strong>🎙️ Device permissions</strong></summary>

<br>

| Permission | Why |
| :--- | :--- |
| `INTERNET` | REST API, Firebase Auth, Gemini, Cloudinary |
| `RECORD_AUDIO` | Runtime-requested for lessons, missions and AI Talk |

Deny the microphone and browsing still works — but nothing that depends on a voice will.

</details>

<a name="testing"></a>

## 🧪 Testing

```bash
# JVM unit tests — analytics sanitiser, zero states, proficiency models, DTOs
./gradlew testDebugUnitTest          # macOS / Linux
.\gradlew.bat testDebugUnitTest      # Windows

# Instrumented UI tests — needs a connected device or emulator
./gradlew connectedDebugAndroidTest
```

<a name="languages"></a>

## 🌍 Languages

Twenty languages, each with its own ASR locale, TTS voice, arrival city and starter phrases — all from one source of truth in [`LanguageRegistry.kt`](app/src/main/java/ai/macao/app/data/LanguageRegistry.kt).

<details>
<summary><strong>See all 20</strong></summary>

<br>

| Language | Native name | ASR locale | Mission arrival city | RTL |
| :--- | :--- | :--- | :--- | :---: |
| English | English | `en-US` | New York (JFK) | — |
| Spanish | Español | `es-ES` | Madrid (MAD) | — |
| Japanese | 日本語 | `ja-JP` | Tokyo (HND) | — |
| French | Français | `fr-FR` | Paris (CDG) | — |
| German | Deutsch | `de-DE` | Berlin / Frankfurt (BER / FRA) | — |
| Italian | Italiano | `it-IT` | Rome (FCO) | — |
| Portuguese | Português | `pt-BR` | Lisbon / Rio (LIS / GIG) | — |
| Hindi | हिन्दी | `hi-IN` | New Delhi (DEL) | — |
| Korean | 한국어 | `ko-KR` | Seoul (ICN) | — |
| Chinese (Mandarin) | 简体中文 | `zh-CN` | Beijing (PEK) | — |
| Arabic | العربية | `ar-SA` | Riyadh (RUH) | ✅ |
| Russian | Русский | `ru-RU` | Moscow (SVO) | — |
| Turkish | Türkçe | `tr-TR` | Istanbul (IST) | — |
| Dutch | Nederlands | `nl-NL` | Amsterdam (AMS) | — |
| Vietnamese | Tiếng Việt | `vi-VN` | Hanoi (HAN) | — |
| Indonesian | Bahasa Indonesia | `id-ID` | Jakarta (CGK) | — |
| Polish | Polski | `pl-PL` | Warsaw (WAW) | — |
| Swedish | Svenska | `sv-SE` | Stockholm (ARN) | — |
| Greek | Ελληνικά | `el-GR` | Athens (ATH) | — |
| Thai | ภาษาไทย | `th-TH` | Bangkok (BKK) | — |

</details>

<a name="project-structure"></a>

## 🗂 Project structure

```text
MacaoAI/
├── app/
│   ├── build.gradle.kts                 # Module config, SDK targets, dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # INTERNET + RECORD_AUDIO, RTL support
│       │   ├── res/drawable/            # Owl mascots, mission art, vocabulary objects
│       │   └── java/ai/macao/app/
│       │       ├── MainActivity.kt      # Splash → onboarding → setup → main app
│       │       ├── auth/                # Firebase auth, Google Sign-In, OTP flows
│       │       ├── data/
│       │       │   ├── LanguageRegistry.kt   # Single source of truth for 20 languages
│       │       │   ├── network/              # Retrofit client, failover, DTOs
│       │       │   └── repository/            # Learning, analytics, leaderboard, profile
│       │       ├── home/
│       │       │   ├── HomeScreen.kt          # Learning map + tab container
│       │       │   ├── ConversationScreen.kt  # AI Talk voice loop
│       │       │   ├── SituationMissionScreen.kt
│       │       │   ├── LessonPracticeScreen.kt
│       │       │   ├── LeaderboardScreen.kt
│       │       │   ├── AnalyticsScreen.kt
│       │       │   ├── ProfileScreen.kt
│       │       │   ├── audio/                 # SpeechRecognizer + TextToSpeech
│       │       │   └── viewmodel/             # Feature view models
│       │       ├── onboarding/          # Splash, onboarding, 5-step profile setup
│       │       └── theme/               # Colors, type, shapes
│       ├── test/                        # JVM unit tests
│       └── androidTest/                 # Compose + Espresso UI tests
├── docs/assets/                         # README banner, icons, illustrations, mockups
├── documentation/                       # Authentication and streaks specs
├── gradle/libs.versions.toml            # Version catalog
└── build.gradle.kts                     # Root Gradle config
```

<a name="contributing"></a>

## 🤝 Contributing

Contributions are welcome — bugs, translations, mission scripts and accessibility fixes especially.

1. Fork the repo and branch from `main`: `git checkout -b feat/short-description`.
2. Keep changes focused; one concern per pull request.
3. Match the existing patterns: MVVM + `StateFlow`, repositories for I/O, tokens from the design language above — no off-palette colours.
4. Run `./gradlew testDebugUnitTest` before pushing. Add a test if you touched analytics math or DTO mapping.
5. Open the PR with a short description of the problem, the approach and anything you could not verify on a device.

Found a security issue? Please email the maintainer instead of opening a public issue.

<a name="license"></a>

## 📄 License

No license file is published for this repository yet, so all rights are reserved. Open an issue if you would like to use the code, the curriculum or the artwork.

<div align="center">

<br>

<img src="docs/assets/logo-owl.svg" alt="Macao the owl" width="72">

<sub>Built for learners who would rather speak.<br>
Mascot art, illustrations and icons by the MacaoAI project · Clash Grotesk by Fontshare · Inter by Google Fonts</sub>

</div>
