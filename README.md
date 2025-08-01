# BigBrain Myanmar - Business English Learning App

A gamified Android application for learning business English, specifically designed for users in Myanmar. The app features a progressive learning path with 9 modules, each containing 9 chapters with 9 lessons each.

## Features

### 🎮 Gamified Learning
- **Progressive Learning Path**: Navigate through a visual path similar to Duolingo
- **Coin System**: Earn gold coins for completing lessons and achievements
- **Level System**: Progress through levels based on experience points
- **Achievements**: Unlock badges and rewards for various milestones
- **Daily Goals**: Set and complete daily learning targets

### 📚 Structured Content
- **9 Modules**: Each focused on different business English aspects
- **81 Chapters**: Detailed topics within each module
- **729 Lessons**: Interactive lessons with varied content types
- **Progressive Difficulty**: Content becomes more challenging as you advance

### 🌏 Localization
- **Bilingual Support**: English and Myanmar (Burmese) languages
- **Cultural Context**: Content tailored for Myanmar business environment
- **Local Examples**: Real-world scenarios relevant to Myanmar

### 📊 Progress Tracking
- **Learning Statistics**: Track time spent, lessons completed, and streaks
- **Visual Progress**: See your advancement through modules and chapters
- **Performance Analytics**: Monitor your learning patterns and improvements

## Technical Stack

### Architecture
- **MVVM Pattern**: Clean separation of concerns
- **Repository Pattern**: Centralized data management
- **Dependency Injection**: Hilt for efficient dependency management

### UI/UX
- **Jetpack Compose**: Modern declarative UI framework
- **Material 3**: Latest Material Design guidelines
- **Custom Animations**: Engaging user interactions
- **Responsive Design**: Works on various screen sizes

### Data Management
- **Room Database**: Local SQLite database for offline functionality
- **Coroutines**: Asynchronous programming for smooth performance
- **Flow**: Reactive data streams for real-time updates

### Dependencies
```kotlin
// Core Android
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.activity:activity-compose:1.8.2

// Jetpack Compose
androidx.compose:compose-bom:2023.10.01
androidx.compose.ui:ui
androidx.compose.material3:material3

// Navigation
androidx.navigation:navigation-compose:2.7.5

// Dependency Injection
com.google.dagger:hilt-android:2.48
androidx.hilt:hilt-navigation-compose:1.1.0

// Database
androidx.room:room-runtime:2.6.1
androidx.room:room-ktx:2.6.1

// Animations
com.airbnb.android:lottie-compose:6.2.0

// Media
androidx.media3:media3-exoplayer:1.2.0
```

## Project Structure

```
app/
├── src/main/java/com/bigbrainmm/englishlearning/
│   ├── BigBrainApplication.kt
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── database/
│   │   │   ├── BigBrainDatabase.kt
│   │   │   ├── LearningDao.kt
│   │   │   └── UserDao.kt
│   │   ├── model/
│   │   │   ├── LearningModels.kt
│   │   │   └── UserModels.kt
│   │   └── repository/
│   │       ├── LearningRepository.kt
│   │       └── UserRepository.kt
│   ├── di/
│   │   └── DatabaseModule.kt
│   ├── ui/
│   │   ├── navigation/
│   │   │   └── BigBrainNavigation.kt
│   │   ├── screens/
│   │   │   ├── home/
│   │   │   ├── modules/
│   │   │   ├── lesson/
│   │   │   └── profile/
│   │   └── theme/
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
```

## Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9.20+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync project with Gradle files
4. Run the app on an emulator or device

### Building
```bash
./gradlew assembleDebug
```

### Testing
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## App Screenshots & User Flow

### Main Features
1. **Home Screen**: Dashboard with daily goals, progress, and quick actions
2. **Learning Path**: Visual module progression with unlock system
3. **Lesson Interface**: Interactive content with multimedia support
4. **Profile**: User statistics, achievements, and settings

### Learning Flow
1. Users start with Module 1, Chapter 1, Lesson 1
2. Complete lessons to earn coins and experience
3. Unlock new content progressively
4. Track daily goals and maintain learning streaks
5. Earn achievements for various milestones

## Color Scheme
- **Primary Blue**: #2E5BFF (Main brand color)
- **Secondary Green**: #00C896 (Success, progress)
- **Accent Orange**: #FF6B35 (Highlights, CTAs)
- **Gold Yellow**: #FFD700 (Coins, achievements)

## Future Enhancements
- [ ] Audio pronunciation exercises
- [ ] Speech recognition for speaking practice
- [ ] Social features (friends, leaderboards)
- [ ] Advanced analytics and personalized learning paths
- [ ] Offline content synchronization
- [ ] Push notifications for learning reminders

## Contributing
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License
This project is licensed under the MIT License - see the LICENSE file for details.

## Contact
For questions or support, please contact the development team.

---

**Built with ❤️ for Myanmar learners**
