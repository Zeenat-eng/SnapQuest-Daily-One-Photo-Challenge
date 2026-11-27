# 📸 SnapQuest — Daily One Photo Challenge

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Supabase](https://img.shields.io/badge/Storage-Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)

**SnapQuest** is an innovative Android application developed as a **Final Year Project (FYP)**. It encourages mindful social media engagement by challenging users to capture and share **only one meaningful photo each day**. By eliminating endless posting and spamming, SnapQuest fosters intentional photography, creativity, and authentic community connections.

---

## 🌟 Key Features

- ⏳ **Daily One Photo Challenge**: Enforces a strict one-photo-per-day rule per user, prompting creativity and authentic storytelling.
- 🔔 **Scheduled Daily Reminders**: Integrated with Android `AlarmManager` and `BroadcastReceiver` to remind users each day to complete their daily quest.
- 🔐 **Authentication System**:
  - Email & Password Registration & Login.
  - Google Sign-In integration using Google Play Services.
- 📰 **Interactive Social Feed**:
  - Explore daily uploads from the community.
  - Real-time like counts and interactive engagement.
  - View post details including username, caption, and timestamp.
- 🔍 **User Search & Discovery**: Search and discover other creators and browse their daily captures.
- 👤 **User Profiles**: Manage personal information, view past daily submissions, and track daily activity.
- ☁️ **Hybrid Cloud Architecture**:
  - **Firebase Firestore** for fast, real-time metadata storage, queries, and authentication.
  - **Supabase Cloud Storage** for high-resolution image hosting and retrieval.
- ⚡ **Optimized Media Loading**: Powered by **Glide** for smooth image caching and efficient memory management.

---

## 🛠️ Tech Stack & Architecture

| Layer | Technology / Library |
| :--- | :--- |
| **Language** | [Kotlin](https://kotlinlang.org/) |
| **Target SDK** | Android 36 (Android 14 / Upside Down Cake+) |
| **Minimum SDK** | Android 24 (Nougat) |
| **UI Components** | Material Design 3, ConstraintLayout, RecyclerView, CardView |
| **Authentication** | Firebase Authentication (Email/Password, Google Sign-In) |
| **Database** | Google Cloud Firestore (NoSQL) |
| **Media Storage** | Supabase Storage Bucket |
| **Image Loading** | Glide v5 |
| **Networking** | Ktor Client Android, Java HTTP Connection |
| **Background Tasks** | AlarmManager, BroadcastReceiver (`ReminderReceiver`) |

---

## 📁 Project Directory Structure

```text
SnapQuest/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/snapquest/
│   │   │   │   ├── LoginActivity.kt          # User sign-in (Email & Google Auth)
│   │   │   │   ├── SignupActivity.kt         # New user registration
│   │   │   │   ├── MainActivity.kt           # Social feed & navigation dashboard
│   │   │   │   ├── UploadActivity.kt         # Daily 1-photo validation & Supabase upload
│   │   │   │   ├── ProfileActivity.kt        # Current user profile & history
│   │   │   │   ├── UserProfileActivity.kt    # Public creator profile view
│   │   │   │   ├── SearchActivity.kt         # Search users & community discovery
│   │   │   │   ├── NotificationActivity.kt   # User activity notifications
│   │   │   │   ├── ReminderReceiver.kt       # Daily reminder broadcast receiver
│   │   │   │   ├── Post.kt / User.kt         # Data models
│   │   │   │   └── *Adapter.kt               # RecyclerView adapters
│   │   │   ├── res/                          # XML layouts, drawables, themes, and strings
│   │   │   └── AndroidManifest.xml           # Permissions & activity declarations
│   │   └── test/                             # Unit & instrumentation tests
│   └── build.gradle.kts                      # Module dependencies & configurations
├── gradle/                                   # Gradle wrapper & version catalogs
└── settings.gradle.kts                       # Project settings
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** (Koala / Ladybug or newer recommended)
- **JDK 11** or higher
- Android Device or Emulator running Android 7.0 (API 24) or higher

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Zeenat-eng/SnapQuest-Daily-One-Photo-Challenge.git
   cd SnapQuest-Daily-One-Photo-Challenge
   ```

2. **Open the project in Android Studio:**
   - Launch Android Studio.
   - Select **Open an Existing Project** and navigate to the cloned folder.
   - Wait for Gradle to download dependencies and sync.

3. **Configure Firebase & Supabase:**
   - Place your `google-services.json` file inside the `app/` folder.
   - Ensure Cloud Firestore and Firebase Auth (Email/Password & Google) are enabled in your Firebase Console.
   - Verify Supabase credentials in `UploadActivity.kt` (`SUPABASE_URL` and `SUPABASE_KEY`).

4. **Run the Application:**
   - Connect your Android device via USB debugging or start an Android Emulator.
   - Click the green **Run (▶)** button or press `Shift + F10`.

---

## 👩‍💻 Author

**Zeenat Riaz**
- Final Year Project (FYP) — Department of Computer Science
- GitHub: [@Zeenat-eng](https://github.com/Zeenat-eng)

---

## 📄 License

This project was developed for academic deliverables and educational demonstration.
