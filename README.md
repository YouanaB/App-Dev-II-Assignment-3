# Meal Mate 🍽️

**Plan. Cook. Enjoy.**

Meal Mate is a student-focused, cross-platform recipe management application built with Kotlin Multiplatform and Compose Multiplatform. It helps students organize meal ideas, discover what to cook, and manage their recipes in one convenient place.

The application was developed as part of an App Development II assignment to explore multiplatform application development, shared UI, state management, navigation, and responsive design.

## ✨ Features

### Recipe Management
- Add new recipes with a name, description, ingredients, cooking time, category, and optional image URL.
- Edit existing recipes.
- Delete recipes with a confirmation dialog.
- View detailed recipe information.

### Search and Organization
- Search recipes by name or ingredient.
- Filter recipes by category:
  - Breakfast
  - Lunch
  - Dinner
  - Snack
  - Dessert
  - Drink
- Sort recipes by cooking time.

### Favorites
- Mark recipes as favorites.
- Identify favorite recipes through the application interface.

### Responsive Interface
- Adaptive layouts for different screen sizes.
- Recipe cards displayed in a responsive grid.
- Shared interface and application logic across supported platforms.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Kotlin Multiplatform | Shared application logic across platforms |
| Compose Multiplatform | Cross-platform user interface |
| Material 3 | UI components and styling |
| Gradle Kotlin DSL | Project configuration and dependency management |
| Coil 3 | Loading recipe images from URLs |
| Ktor | Platform-specific HTTP client support |

## 🏗️ Project Structure

The project separates platform-specific entry points from shared application code.

```text
MealMateApp/
├── androidApp/       # Android application
├── desktopApp/       # Desktop application
├── webApp/           # Web application
├── iosApp/           # iOS application
├── shared/
│   └── src/
│       └── commonMain/
│           └── kotlin/
│               └── com/example/mealmateapp/
│                   ├── data/        # RecipeProvider
│                   ├── model/       # Recipe data model
│                   ├── navigation/  # Application navigation
│                   └── ui/          # Application screens and components
└── gradle/
```

### Main Screens

- **My Recipes:** Displays saved recipes and provides search, filtering, sorting, and deletion functionality.
- **Add Recipe:** Provides a form for creating and editing recipes, including input validation.
- **Recipe Details:** Displays the selected recipe's information, ingredients, image, and favorite status.
- **About Meal Mate:** Introduces the application, its purpose, and its main features.

## ▶️ Getting Started

### Prerequisites

- Android Studio or IntelliJ IDEA with Kotlin Multiplatform support.
- JDK compatible with the configured Gradle and Android Gradle Plugin versions.
- Android SDK for Android development.

### Clone the Repository

```bash
git clone https://github.com/YouanaB/App-Dev-II-Assignment-3.git
```

Open the project in Android Studio and allow Gradle to synchronize the project.

### Run the Application

**Android**
1. Open the project in Android Studio.
2. Select the `androidApp` run configuration.
3. Choose an Android emulator or connected device.
4. Run the application.

**Desktop**

Use the Gradle task:

```bash
./gradlew :desktopApp:run
```

On Windows:

```bash
gradlew.bat :desktopApp:run
```

**Web**

The project includes JavaScript and WebAssembly browser targets. Their development run tasks can be executed through Gradle.

## ⚠️ Current Data Storage

Recipe information is currently managed through an in-memory `RecipeProvider`.

This means recipes are shared between the application's screens while it is running, but they are not permanently saved. Closing and restarting the application resets the recipe list.

Persistent database storage is not currently implemented.

## 🎯 Project Context and Learning Objectives

This project was created as an individual academic assignment for App Development II.

The main learning objectives included:

- Building a cross-platform application with Kotlin Multiplatform.
- Designing reusable interfaces with Compose Multiplatform.
- Managing shared application state.
- Implementing navigation between multiple screens.
- Validating user input in forms.
- Creating responsive layouts.
- Organizing code using data models, shared providers, and separate UI components.

---

*Meal Mate — Plan. Cook. Enjoy.*
