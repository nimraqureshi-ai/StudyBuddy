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
*   **Tabbed Module View:** Integrated bottom-pinned `TabLayout` + `ViewPager2` hosting `CoursesFragment`, `TasksFragment`, `NotesFragment`, and `GroupsFragment` with swipe/tap switching and rotation state preservation.
*   **Navigation Drawer:** `DrawerLayout` + `NavigationView` with user profile header, `ActionBarDrawerToggle`, back-press handling, and direct navigation to every module and account screen.
*   **Global Search:** A unified search bar that aggregates matches from across all modules into a single, sectioned results view.

### 4. Courses (Indigo)
*   **Academic Subject Management:** Track course codes, instructors, credit hours (`ArrayAdapter` + `Spinner`), and semesters.
*   **Visual Progress:** Progress bars for each course to monitor completion status.
*   **Search, Sort & Menus:** Real-time SQLite search, sorting by name/code, long-press context menu (Edit/Delete), and three-dot card popup menu (View Details, Edit, Share, Duplicate, Delete).
*   **Deep Integration:** Course detail views provide 1-tap access to all tasks and notes assigned to that specific subject.

### 5. Tasks & Deadlines (Teal)
*   **Intelligent Tracking:** Filter tasks by "All", "Pending", "Completed", or "Overdue" using SQLite queries, and clear completed tasks.
*   **Date Scheduling:** Interactive due-date selection via `MaterialDatePicker` and course association via `Spinner`.
*   **Priority Ranking:** Color-coded priority indicators (High, Medium, Low) and sorting by due date or priority.
*   **Menus & Actions:** Long-press context menu (Mark Done/Pending, Edit, Delete) and card popup menu (View Details, Edit, Toggle Reminder, Share, Duplicate, Delete).

### 6. Study Notes (Amber)
*   **Flexible Layout:** Browse notes in a 2-column `StaggeredGridLayoutManager` or switch between Grid and List views via the options menu.
*   **Rich Note Editor:** Support for long-form content, course linking via `Spinner`, and a built-in color picker rendered with contrast-aware cards.
*   **Instant Search & Menus:** Real-time SQLite filtering, sorting by date or title, context menu (Edit/Delete), and card popup menu (Edit, Share, Duplicate, Delete).

### 7. Study Groups & Collaboration (Pink)
*   **Community Learning:** Create or join/leave public or private groups persisted in SQLite, with a "Joined Only" filter and name sorting.
*   **Tabbed Interface:** Separate views for Members, Shared Resources, and Group Discussions, plus card popup menu actions.
*   **Simulated Group Chat:** A SQLite-backed chat experience with tailored message bubbles and real-time timestamping.

### 8. Personalization & Settings
*   **Profile Editor:** Customize personal details (Name, Phone) with persistent updates reflected across the dashboard and navigation drawer header.
*   **System Controls:** Direct toggle for Dark Mode (via `AppCompatDelegate`) and notification preferences.
*   **About Section:** Version tracking and developer credits.

## 🛠️ Technical Implementation
*   **Language:** 100% Java + XML (Gradle Kotlin DSL)
*   **Database & Persistence:** `SQLiteOpenHelper` (`DatabaseHelper`) managing `courses`, `tasks`, `notes`, `study_groups`, and `messages` tables with first-run sample data seeding, paired with `SharedPreferences` (`UserProfileStore` and app/session preferences).
*   **UI Stack:** ViewBinding, custom `RecyclerView.Adapter`s (with click, long-click, and overflow interfaces), `ConcatAdapter`, `ArrayAdapter` + `Spinner`, `TabLayout` + `ViewPager2` with `FragmentStateAdapter`, `DrawerLayout` + `NavigationView`, Options/Context/Popup menus, and Material 3 Components.
*   **Build System:** Gradle 9.3.1 (AGP 8.7.3) targeting `compileSdk`/`targetSdk` 35 (`minSdk` 24) with Java 11 compatibility.

---
*Redesigned and extended with Java, XML, SQLite, Fragments, and Material 3 navigation.*
