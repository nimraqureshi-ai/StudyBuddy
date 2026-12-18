# StudyBudy – Complete Student Management System

**StudyBudy** is a professional, premium-grade Android application designed to streamline the academic experience for university students. It provides a centralized hub for managing courses, tracking assignments, organizing study notes, and collaborating with peers through a modern, user-friendly interface.

## 🎨 Design Philosophy
The application follows a **Premium Modern Light Mode** visual identity built on **Material Design 3**:
*   **Palette:** Primary Indigo (`#4F46E5`) with subject-specific pastel accents.
*   **Grid System:** Strict 8-point spacing for perfect alignment and visual balance.
*   **Components:** Elevated Material cards with soft shadows and 20dp corner radii.
*   **Experience:** Edge-to-edge layouts with integrated window insets and smooth activity transitions.

## 🚀 Key Modules & Functionality

### 1. Discovery & Onboarding
*   **Interactive Tour:** A 3-step feature introduction using `ViewPager2` to guide new users.
*   **Smart Launch:** Persistence logic that detects session state to route users to Onboarding, Login, or the Dashboard automatically.

### 2. Secure Authentication
*   **Comprehensive Auth:** Full login and registration system with real-time field validation (Email patterns, 8+ char passwords with letter/digit requirements).
*   **Password Management:** Integrated "Forgot Password" recovery flow and in-app "Change Password" functionality for enhanced security.

### 3. Productivity Dashboard
*   **Centralized Overview:** Dynamic greetings and a motivational welcome card.
*   **Status Badges:** Real-time counters showing the number of active courses, pending tasks, notes, and joined study groups.
*   **Quick Actions:** Direct shortcuts to high-frequency tasks like "Add Course" or "New Note".
*   **Global Search:** A unified search bar that aggregates matches from across all modules into a single, sectioned results view.

### 4. Courses (Indigo)
*   **Academic Subject Management:** Track course codes, instructors, and credit hours.
*   **Visual Progress:** Progress bars for each course to monitor completion status.
*   **Deep Integration:** Course detail views provide 1-tap access to all tasks and notes assigned to that specific subject.

### 5. Tasks & Deadlines (Teal)
*   **Intelligent Tracking:** Filter tasks by "Pending", "Completed", or "Overdue".
*    planetary scheduling via `MaterialDatePicker`.
*   **Priority Ranking:** Color-coded priority indicators (High, Medium, Low) to help students focus on what matters most.

### 6. Study Notes (Amber)
*   **Staggered Visuals:** A modern, non-linear grid layout for browsing notes.
*   **Rich Note Editor:** Support for long-form content with a built-in color picker to categorize notes by importance or subject.
*   **Instant Search:** High-performance filtering to find snippets of information instantly.

### 7. Study Groups & Collaboration (Pink)
*   **Community Learning:** Create or join public/private groups for subject-specific collaboration.
*   **Tabbed Interface:** Separate views for Members, Shared Resources, and Group Discussions.
*   **Simulated Group Chat:** A high-fidelity chat experience with tailored message bubbles and real-time timestamping.

### 8. Personalization & Settings
*   **Profile Editor:** Customize personal details (Name, Phone) with persistent updates.
*   **System Controls:** Direct toggle for Dark Mode (via `AppCompatDelegate`) and notification management.
*   **About Section:** Version tracking and developer credits.

## 🛠️ Technical Implementation
*   **Language:** 100% Kotlin
*   **Architecture:** Repository Pattern with a focus on data separation.
*   **Persistence:** JSON-based `SharedPreferences` storage ensures that all courses, tasks, and notes persist across app restarts without requiring a complex database for this demo version.
*   **UI Stack:** ViewBinding, RecyclerView (with `ConcatAdapter`), ViewPager2, and Material 3 Components.
*   **Build System:** Gradle 8.7+ with JVM Toolchain 11.

---
*Redesigned for a premium student experience.*
