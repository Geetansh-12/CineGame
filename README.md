# 🎬🎮 CineGame Hub

CineGame Hub is a native Android application built with Kotlin that serves as a dual-purpose entertainment catalog. It seamlessly integrates two massive external databases to allow users to browse, search, and discover popular TV shows and video games in one unified, sleek interface.

This project demonstrates core Android development competencies, including handling multiple asynchronous network requests, managing UI state across configuration changes, and implementing modern Material Design principles.

## ✨ Key Features
* **Dual-Hub Architecture:** A deeply integrated Bottom Navigation system that cleanly separates the TV/Movie experience from the Video Game experience without sacrificing UI consistency.
* **Dynamic Theming:** Full support for Material 3 Light and Dark modes. Users can manually toggle the theme, instantly overriding system defaults.
* **State Persistence:** Implements Android `ViewModel` to cache complex network responses. The app survives screen rotations and theme toggles without dropping data or making redundant API calls.
* **Modern UI/UX:** Features a sliding Navigation Drawer, Edge-to-Edge display formatting, custom Material Card Views with rounded corners and elevation, and smooth cross-fade image loading.
* **Actionable Intents:** Seamlessly deep-links users to YouTube for trailers and Google Search for immediate viewing/purchasing options.

## 🛠️ Tech Stack & Architecture
* **Language:** Kotlin
* **Architecture Concept:** UI/State separation using `ViewModel`
* **Networking:** `Retrofit2` & `Gson` (Configured with multiple base URLs for distinct APIs)
* **Image Loading:** `Glide` (with custom cross-fade transitions and memory caching)
* **UI Components:** XML Layouts, `ConstraintLayout`, `Material3` (BottomNavigationView, NavigationView, MaterialCardView)
* **Asynchronous Execution:** Retrofit Callbacks

## 📡 APIs Integrated
1. **[TVMaze API](https://www.tvmaze.com/api):** Powers the Movies & Shows hub, providing real-time trending data, global search, and HTML-parsed synopses.
2. **[RAWG Video Games Database API](https://rawg.io/apidocs):** Powers the Video Game hub, delivering high-resolution cover art, release data, and global ratings.

## 📱 Screenshots

| Movies Hub (Dark Mode) | Games Hub (Light Mode) | Details Screen |
|:---:|:---:|:---:|
| <img src="link_to_your_movie_screenshot.jpg" width="250"> | <img src="link_to_your_game_screenshot.jpg" width="250"> | <img src="link_to_your_detail_screenshot.jpg" width="250"> |

## 🚀 How to Build and Run Locally

To run this project on your local machine, you will need to supply your own RAWG API key.

1. Clone this repository:
   ```bash
   git clone [https://github.com/YourUsername/CineGame-Hub.git](https://github.com/YourUsername/CineGame-Hub.git)
```markdown
## 🚀 How to Build and Run Locally

To run this project on your local machine, you will need to supply your own RAWG API key.

1. Clone this repository:
   ```bash
   git clone [https://github.com/YourUsername/CineGame-Hub.git](https://github.com/YourUsername/CineGame-Hub.git)
   ```
2. Open the project in **Android Studio**.
3. Create a free developer account at [RAWG.io](https://rawg.io/apidocs) to get an API Key.
4. Navigate to the main package directory (e.g., `app/src/main/java/com/example/cinegame/`).
5. Create a file named `constants.kt` and add your API key:
   ```kotlin
   package com.example.cinegame

   object Constants {
       const val BASE_URL = "[https://api.tvmaze.com/](https://api.tvmaze.com/)"
       const val RAWG_BASE_URL = "[https://api.rawg.io/api/](https://api.rawg.io/api/)"
       
       // Replace with your actual RAWG API key before building
       const val RAWG_API_KEY = "YOUR_API_KEY_HERE" 
   }
   ```
6. Sync Gradle and hit **Run**!

> **Security Note:** The `constants.kt` file containing the live API key is included in the `.gitignore` file to prevent accidental exposure of credentials.

---
*Designed and developed by Geetansh Vikram*
