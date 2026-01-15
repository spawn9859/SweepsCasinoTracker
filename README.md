# Casino Bonus Tracker

A comprehensive solution for tracking daily casino bonuses, measuring efficiency, and visualizing earnings. This project consists of two main components: a feature-rich Native Android Application and a modern React-based Web Application.

The goal of this project is to help users maximize their daily bonus collections from various sweepstakes and social casinos by providing timely reminders, efficiency tracking, and visual analytics.

## Project Structure

- **`native-android-app/`**: The complete source code for the native Android application (Java).
- **`web-app-final/`**: The source code for the web-based version of the tracker (React + Vite).

---

## 📱 Native Android Application

The native Android app offers a premium, robust mobile experience with persistent notifications, precise timers, and detailed charting.

### Key Features
- **Dashboard**: "Daily Earnings" view with "Collected Today" and "Remaining Available" metrics.
- **Casino List**: 
  - Dynamic list of casinos with real-time status (Ready, Timer, etc.).
  - "Collect" and "Open" actions directly from the list.
  - **Reset Functionality**: Undo accidental collections.
  - **Visual Cues**: Glowing borders for "Ready" casinos, red borders for "Loss of Efficiency".
- **Advanced Timers**: Supports multiple timers per casino and custom time offsets.
- **Notifications**: 
  - Local push notifications when bonuses are ready.
  - Resilient scheduling that persists after device reboots.
- **Charts**: "Monthly Harvest" visualization using `MPAndroidChart` to track progress over time.
- **Settings**: manage app preferences.

### Technical Stack
- **Language**: Java
- **SDK**: Compile SDK 34, Min SDK 26
- **UI**: Android View Binding, ConstraintLayout, Material Design Components.
- **Libraries**:
  - `MPAndroidChart` (v3.1.0) for data visualization.
  - `Gson` for JSON serialization/deserialization.
- **Permissions**:
  - `POST_NOTIFICATIONS`: For delivering alerts.
  - `SCHEDULE_EXACT_ALARM` & `USE_EXACT_ALARM`: For precise timing of bonus availability.
  - `RECEIVE_BOOT_COMPLETED`: To reschedule alarms after a phone restart.

### Setup & Build
1.  Open the `native-android-app` folder in **Android Studio**.
2.  Allow Gradle to sync and download dependencies.
3.  Connect an Android device or start an Emulator (API 26+).
4.  Run the `app` configuration.

---

## 🌐 Web Application

The web application serves as a flexible, cross-platform interface for tracking bonuses.

### Key Features
- **Modern UI**: Built with a "Cyber Glass" aesthetic using transparent blurred elements.
- **Interactive Charts**: Visualizations powered by `Recharts`.
- **Responsive Design**: optimized for both desktop and mobile web browsers.
- **PWA Support**: configured with `vite-plugin-pwa` for offline capabilities and installation.

### Technical Stack
- **Framework**: React 19
- **Build Tool**: Vite
- **Styling**: Vanilla CSS, Framer Motion (animations), Lucide React (icons).
- **Charts**: Recharts.

### Setup & Run
1.  Navigate to the web app directory:
    ```bash
    cd "new casino appp/web-app-final"
    ```
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  Start the development server:
    ```bash
    npm run dev
    ```
4.  Build for production:
    ```bash
    npm run build
    ```

---

## 📝 License
[Add License Information Here]
