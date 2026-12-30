# 🩺 CareConnect – Doctor Appointment Booking & Patient-Doctor Chat App

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material-3-795548.svg)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28.svg?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Dagger Hilt](https://img.shields.io/badge/DI-Hilt-00599C.svg)](https://dagger.dev/hilt/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-brightgreen.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35%20(Android%2015)-blue.svg)](https://developer.android.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A complete, modern Android application for scheduling medical appointments and facilitating communication between patients and healthcare professionals. Built with **Kotlin**, **Jetpack Compose**, **Firebase**, and **Dagger-Hilt**, following **Clean Architecture** and **MVVM** with **Kotlin Coroutines & Flow**.

---

## 🌟 Key Features

### 👥 Dual Role Architecture
- **Role Selection on Onboarding:** Seamless sign-up & sign-in for both **Patients** and **Doctors**.
- **Role-Adaptive Navigation:** Dynamic bottom navigation bar customized for the logged-in role.

### 👩‍⚕️ Patient Features
- **Dashboard & Banners:** Browse health promotion banners, medical specialties, and top-rated doctors.
- **Doctor Directory & Filtering:** Search and filter doctors by category (Cardiology, Dentistry, Neurology, Dermatology, Pediatrics, etc.).
- **Doctor Profiles:** View doctor bio, specialization, years of experience, rating, patient reviews, and clinic location.
- **Appointment Booking:** Select preferred date and available time slots with confirmation feedback.
- **Appointment Management:** Track upcoming, completed, and cancelled appointments with status indicators.
- **Bookmark & Favorites:** Save trusted doctors to a personal favorites list for quick access.
- **Local Reminders & Notifications:** Automatic local alarm notifications scheduled 5 minutes before appointments.

### 🧑‍⚕️ Doctor Features
- **Doctor Home Dashboard:** Overview of scheduled appointments, daily patient queue, and recent conversations.
- **Appointment Status Control:** Accept, complete, or cancel appointments in real-time.
- **Doctor Profile Setup:** Manage specialty, bio, clinic address, working hours, and profile picture.

### 💬 Real-Time Messaging & Chat
- **1-on-1 Chat:** Instant communication between patients and doctors powered by Firebase Firestore.
- **Active Conversations List:** View recent conversations with unread indicators and timestamps.
- **Profile Management:** View and edit personal profiles, profile photos, contact details, and account settings.

---

## 📸 App Screenshots

<table>
  <tr>
    <td align="center"><b>Role Selection</b></td>
    <td align="center"><b>User Login</b></td>
    <td align="center"><b>Doctor Account Creation</b></td>
    <td align="center"><b>Patient Home Dashboard</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/New_Account_Patient_OR_Doctor.png" alt="Role Selection" width="210"/></td>
    <td><img src="screenshots/User_login.png" alt="User Login" width="210"/></td>
    <td><img src="screenshots/Doctor_Account_Creation_Process.png" alt="Doctor Account Creation" width="210"/></td>
    <td><img src="screenshots/Patient_Home_Dashboard.png" alt="Patient Home Dashboard" width="210"/></td>
  </tr>
  <tr>
    <td align="center"><b>Doctor Directory UI</b></td>
    <td align="center"><b>Category Filtering</b></td>
    <td align="center"><b>Appointment Booking</b></td>
    <td align="center"><b>Bookmark Doctors</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/Home_Screen_UI.png" alt="Doctor Directory UI" width="210"/></td>
    <td><img src="screenshots/Category-based_Doctor_filtering.png" alt="Category Filtering" width="210"/></td>
    <td><img src="screenshots/Appointment_Booking_Interface.png" alt="Appointment Booking" width="210"/></td>
    <td><img src="screenshots/Bookmark_Doctor.png" alt="Bookmark Doctor" width="210"/></td>
  </tr>
  <tr>
    <td align="center"><b>Appointment Management</b></td>
    <td align="center"><b>Doctor Dashboard</b></td>
    <td align="center"><b>Active Conversations</b></td>
    <td align="center"><b>Real-time Messaging</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/Appointment_Management_interface.png" alt="Appointment Management" width="210"/></td>
    <td><img src="screenshots/Doctor_Dashboard.png" alt="Doctor Dashboard" width="210"/></td>
    <td><img src="screenshots/List_of_Active_Conversations.png" alt="Active Conversations" width="210"/></td>
    <td><img src="screenshots/Real-time_messaging_interface.png" alt="Real-time Messaging" width="210"/></td>
  </tr>
  <tr>
    <td align="center"><b>Chat Messages</b></td>
    <td align="center"><b>Profile Management</b></td>
    <td align="center"><b>Edit Profile</b></td>
    <td align="center"><b>Notification System</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/Chat_Message.png" alt="Chat Messages" width="210"/></td>
    <td><img src="screenshots/User_profile_management_interface.png" alt="Profile Management" width="210"/></td>
    <td><img src="screenshots/Edit_Profile.png" alt="Edit Profile" width="210"/></td>
    <td><img src="screenshots/Notification_System.png" alt="Notification System" width="210"/></td>
  </tr>
</table>

---

## 🏗️ Architecture & Tech Stack

The application strictly adheres to **Clean Architecture** with a separation into three layers:

```text
com.example.appointmentbookingapp/
 ├── data/
 │    ├── remote/       # Firebase Auth, Firestore, and Storage data sources
 │    └── repository/   # Repository implementations bridging data to domain
 ├── domain/
 │    ├── model/        # Enterprise business models (User, Doctor, Appointment, Message)
 │    └── repository/   # Domain repository contracts / interfaces
 ├── presentation/
 │    ├── ui/           # Composable screens, reusable UI components, and ViewModels
 │    ├── state/        # UiState wrapper classes
 │    └── navigation/   # Navigation bar and route definitions
 ├── di/                # Dagger-Hilt dependency injection modules
 └── util/              # Notification manager, date formatters, and helper classes
```

### 🛠️ Libraries & Technologies

| Layer / Purpose | Technology Used |
|---|---|
| **Language** | [Kotlin](https://kotlinlang.org/) (JVM 11, Kotlin 2.0+) |
| **UI Toolkit** | [Jetpack Compose](https://developer.android.com/jetpack/compose) + [Material 3](https://m3.material.io/) |
| **Architecture** | Clean Architecture + MVVM + Repository Pattern |
| **Dependency Injection** | [Dagger-Hilt](https://dagger.dev/hilt/) (via KSP) |
| **Reactive State** | Kotlin Coroutines & `StateFlow` |
| **Backend & Cloud** | [Firebase](https://firebase.google.com/) (Auth, Cloud Firestore, Firebase Storage) |
| **Image Loading** | [Coil](https://coil-kt.github.io/coil/) (Compose, SVG, OkHttp) |
| **Navigation** | Jetpack Navigation Compose |
| **Local Storage** | Jetpack DataStore Preferences |
| **Notifications** | Android AlarmManager + BroadcastReceiver local reminders |

---

## 🚀 Getting Started

Follow these steps to set up and run the project on your local machine.

### 📋 Prerequisites
- **Android Studio:** Ladybug (2024.2.1+) or newer recommended
- **JDK:** Version 11 or 17
- **Android SDK:**
  - `minSdkVersion`: 26 (Android 8.0 Oreo)
  - `targetSdkVersion` / `compileSdk`: 35 (Android 15)
- An Android device or emulator with Google Play Services enabled.

---

### 📥 1. Clone the Repository
```bash
git clone https://github.com/<your-username>/Appointment-Booking-App.git
cd Appointment-Booking-App
```

---

### 🔥 2. Configure Firebase

The app relies on Firebase for authentication, database, and storage:

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. Add an **Android app** with the package name:
   ```text
   com.example.appointmentbookingapp
   ```
3. Download the `google-services.json` file.
4. Move `google-services.json` into the `app/` directory:
   ```text
   Appointment-Booking-App/
    └── app/
         └── google-services.json   <-- Place file here
   ```
5. In the Firebase Console, configure the following services:
   - **Authentication:** Enable **Email/Password** under Sign-in methods.
   - **Cloud Firestore:** Create a database with collections for:
     - `users` (Patient and Doctor accounts)
     - `doctors` (Doctor specialties, experience, ratings, bio)
     - `appointments` (Booked appointments, dates, statuses)
     - `chats` & `messages` (1-on-1 chat history)
     - `favorites` (User bookmarked doctors)
   - **Firebase Storage:** Enable storage bucket for user and doctor profile pictures.

---

### 🔨 3. Build & Run

#### In Android Studio:
1. Open Android Studio and select **Open**.
2. Select the cloned repository folder.
3. Wait for Gradle sync to complete successfully.
4. Connect an Android device or start an emulator running API 26 or higher.
5. Click **Run (▶)** or press `Shift + F10`.

#### Via Command Line:
```bash
# On Linux / macOS:
./gradlew assembleDebug
./gradlew installDebug

# On Windows:
gradlew.bat assembleDebug
gradlew.bat installDebug
```

---

## 🗺️ Roadmap & Future Enhancements

- [ ] Telehealth Video Consultations
- [ ] Push Notifications via Firebase Cloud Messaging (FCM)
- [ ] Payment Gateway Integration for Consultation Fees
- [ ] Interactive Doctor Availability Calendar

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the Custom License – see the [LICENSE](LICENSE) file for details.
