# 🎓 AKTU StudyAI — Smart Study Planner

> A smart study planner and AI tutor for AKTU B.Tech students, with the 2026–27 syllabus, unit notes, previous-year papers, timetable, progress tracker and an AI tutor in one app.

Project for **Innovation & Design Thinking Lab (AID151)**
Greater Noida Institute of Technology (GNIOT), Greater Noida — Dr. A.P.J. Abdul Kalam Technical University, Lucknow
Guided by **Mr. Shashikant** · Department of Applied Sciences · December 2026

---

## 📌 About the Project

First-year engineering students often study without a plan. They pick easy subjects first, give every subject equal time, and drop fixed timetables within days. **Smart Study Planner (StudySmart)** decides *what to study, when, and for how long*, based on exam dates and the student's weak areas.

This repository contains:

- 📱 **Android app** (Kotlin + Jetpack Compose) — the main application
- 🖥️ **Desktop web app** (`aktu_study_desktop.html`) — browser version
- 🌐 **Node.js server** (`desktop_server.js`) — serves the web app and a small JSON API
- 📄 **Project report** (PDF)

The project followed the five stages of **Design Thinking**: Empathize → Define → Ideate → Prototype → Test.

---

## ✨ Features

| Feature | Description |
|---|---|
| 📊 **Dashboard** | Greeting, target CGPA, daily study goal, streak, exam countdown, quick-access hub |
| 📚 **Syllabus** | Branch- and semester-wise AKTU subjects with credits and units |
| 📝 **Notes** | Unit-wise study notes |
| 📄 **PYQs** | Previous-year papers filtered by subject, year and marks, plus mock tests |
| 🎥 **Lectures** | Lecture resources per subject |
| 🤖 **AI Tutor** | Gemini-powered tutor for explanations and AKTU exam-pattern answers |
| 🗓️ **Timetable** | Study timetable slots |
| ✅ **Tracker** | Progress tracking and daily goals |
| 🧪 **Lab Assignments** | Track lab work and assignments |
| 💼 **Placement** | Placement practice problems |
| 🔍 **Global Search** | Search across the app |
| 👤 **Profile & Login** | Student accounts and profile |
| 🛠️ **Admin Panel** | Admin can add or delete subjects, notes, lectures and PYQs |

### 🧮 Priority Algorithm (core idea)

For every subject whose exam has not passed:

```
Priority = (6 − strength) × (1 + 5 / (days_left + 1))
```

- `strength` is the student's self-rating from 1 (very weak) to 5 (strong)
- Weaker subjects and nearer exams both get a higher score
- Daily study hours are split into half-hour units in proportion to the scores (largest-remainder rounding, so the total always matches the available time)
- Subjects are placed as time blocks from highest to lowest priority, with a 10-minute break between blocks

**Example (4 study hours/day):**

| Subject | Strength | Days left | Priority | Time |
|---|---|---|---|---|
| Engineering Maths | 1 | 5 | 9.17 | 2 h |
| Physics | 3 | 9 | 4.50 | 1 h |
| Programming in C | 4 | 12 | 2.77 | 0.5 h |
| English | 5 | 4 | 2.00 | 0.5 h |

---

## 🛠️ Tech Stack

**Android app**
- Kotlin, Jetpack Compose, Material 3
- Room (local database) with KSP
- Retrofit, OkHttp, Moshi
- Firebase (Firestore sync, Firebase AI, App Check)
- Google Gemini API for the AI Tutor
- Min SDK 24, Target SDK 36

**Desktop web app and server**
- HTML, Tailwind CSS, Font Awesome, JavaScript
- Node.js (built-in `http` module, no extra dependencies)
- JSON file storage (`curriculum_store.json`)

---

## 📁 Project Structure

```
.
├── app/                              # Android application module
│   └── src/main/java/com/example/
│       ├── MainActivity.kt
│       ├── data/
│       │   ├── account/              # User account manager
│       │   ├── api/                  # Gemini API service
│       │   ├── cloud/                # Firestore sync
│       │   ├── local/                # Room database, DAO, seeder
│       │   ├── model/                # Entities
│       │   └── repository/
│       └── ui/
│           ├── components/           # Navigation, top bar, search
│           ├── screens/              # Dashboard, Syllabus, Notes, PYQ, AI Tutor, ...
│           ├── theme/
│           └── viewmodel/
├── aktu_study_desktop.html           # Desktop web app
├── desktop_server.js                 # Node.js server + API
├── firestore.rules                   # Firestore security rules
├── gradle/                           # Gradle version catalog and wrapper
├── .env.example                      # Template for API keys
└── Smart_Study_Planner_Report.pdf    # Project report
```

---

## 🚀 Getting Started

### Android app

**Requirements:** Android Studio (latest), JDK 11+, an Android device or emulator (API 24+).

1. Clone the repository
   ```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
   ```
2. Copy the environment template and add your own Gemini key
   ```bash
   cp .env.example .env
   ```
   ```
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
3. Add your own `app/google-services.json` from your Firebase project (needed for Firestore sync).
4. Open the project in Android Studio, let Gradle sync, then press **Run ▶**.

> Without a real Gemini key, the AI Tutor will not work. The rest of the app runs from the local Room database.

### Desktop web app

**Requirements:** Node.js 16+

```bash
node desktop_server.js
```

Then open **http://localhost:3000** in your browser.

To offer the Android download from the web page, place the built APK next to the server as `AKTU_StudyAI.apk`.

### API endpoints (desktop server)

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/data` | Fetch curriculum data |
| POST | `/api/login` | Log in |
| POST | `/api/register` | Register a student |
| POST/DELETE | `/api/admin/subject` | Add or delete subjects |
| POST/DELETE | `/api/admin/note` | Add or delete notes |
| POST/DELETE | `/api/admin/lecture` | Add or delete lectures |
| POST/DELETE | `/api/admin/pyq` | Add or delete PYQs |
| POST | `/api/admin/wipe` | Reset the store |

---

## 🧪 Testing

The project includes unit tests for admin and student login logic (`LoginAuthTest.kt`) and Robolectric tests. Run them from Android Studio, or:

```bash
./gradlew test
```

The report also documents 5 functional test cases (priority allocation, progress saving and 360 px phone layout), all of which passed.

---

## 📸 Screenshots

| Dashboard | Syllabus | Past Papers |
|:---:|:---:|:---:|
| _add `screenshots/dashboard.png`_ | _add `screenshots/syllabus.png`_ | _add `screenshots/pyq.png`_ |

---

## ⚠️ Limitations

- Data is stored per device; there is no reminder or notification system yet
- The plan depends on the student rating their own strength honestly
- Class timings and other fixed commitments are not considered yet

## 🔮 Future Scope

- Study reminders and notifications
- Google Calendar sync and login across devices
- Class timetable input so plans avoid lecture hours
- Progress sharing and study groups
- Usability testing with a larger group of students

---

## 👥 Team

| Name | Roll No. |
|---|---|
| Tabish Hoda | 2602314 |
| Arpita Singh | 2601973 |
| Ayush Raj | 2600594 |
| Satyam Kumar Singh | 2600086 |
| Bhavya | 2600785 |
| Mukul | 2601150 |

**Mentor:** Mr. Shashikant, Assistant Professor, Department of Applied Sciences
**Institute:** Greater Noida Institute of Technology (GNIOT), Greater Noida

## 🙏 Acknowledgements

Thanks to Mr. Shashikant, Dr. B.S. Chauhan (Dean First Year), Dr. Dheeraj Gupta (Director), and everyone who took part in our student survey.

## 📚 References

1. T. Brown, "Design thinking," *Harvard Business Review*, vol. 86, no. 6, 2008.
2. MDN Web Docs, "Web Storage API," Mozilla.
3. N. J. Cepeda et al., "Distributed practice in verbal recall tasks," *Psychological Bulletin*, vol. 132, no. 3, 2006.

## 📄 License

This project was created for academic purposes. Add a license of your choice (for example MIT) before making the repository public.
