# MealMate

MealMate is a student-focused recipe organizer built with Kotlin Multiplatform and Compose Multiplatform. It helps students save simple, convenient meal ideas and find them again quickly.

## Project Overview

Students often cook on a tight budget and a busy schedule, and recipe ideas end up scattered across screenshots, bookmarks, and notes. MealMate keeps them in one place. Users can save recipes with ingredients, cooking time, category, and a photo, then search, filter, and sort them to decide what to cook.

## Main Features

- **Add recipes** with a name, description, ingredients, cooking time, category, and optional image URL. Required fields are validated.
- **Edit recipes** from the details screen. The form is pre-filled with the saved values.
- **Browse all recipes** in a scrollable list showing category, cooking time, and a heart for favorites.
- **Search** by recipe name or ingredient.
- **Filter by category** using chips.
- **Sort by cooking time** (shortest or longest first).
- **View recipe details** with image, category, cooking time, description, and ingredient list.
- **Mark favorites** with a toggle button on the details screen.
- **Delete recipes** with a confirmation dialog.
- **About screen** with app description, developer information, and version.

## How to Use the Application

### Launching

<!-- VERIFY: replace the module names and commands below with the ones your project uses -->

1. Open the project in Android Studio (with the Kotlin Multiplatform plugin) and let Gradle sync finish.
2. Choose a run configuration and press **Run**:
    - **Android:** select the Android app configuration and an emulator or device.
    - **iOS:** select the iOS configuration (requires macOS and Xcode).
    - **Desktop (JVM):** run the desktop configuration, or use the Gradle run task of your desktop module.
    - **Web:** run the JS or Wasm browser task of your web module.
3. Images are loaded from the internet, so the device needs a connection to display them.

### Basic user flow

1. The app opens on **My Recipes**, which shows a "No recipes yet" message until you add one.
2. Tap the **+** button to open the **New Recipe** form.
3. Fill in the required fields (name, ingredients, cooking time, category) and optionally a description and image URL. Use a direct image link, such as one ending in `.jpg` or `.png`, starting with `https://`.
4. Tap **Add Recipe**. You return to the list, where the new recipe appears.
5. Use the **search box**, **category chips**, and **sort chips** to find recipes.
6. Tap a recipe to open its **details**. From there you can:
    - Tap **Add to favorites** to mark it as a favorite.
    - Tap **Edit** to change it, then **Save Changes**.
    - Tap the **←** arrow to go back.
7. To delete a recipe, tap **Delete** on its card and confirm.
8. Tap **About** in the top bar of My Recipes to see app and developer information.

## Technology

- **Kotlin** and **Kotlin Multiplatform** for shared code across platforms
- **Compose Multiplatform** with **Material 3** for the user interface
- **Coil 3** (`coil-compose`, `coil-network-ktor3`) and **Ktor client** engines for loading images from URLs
- **Gradle** (Kotlin DSL) with a version catalog

The shared module targets Android, iOS, JVM (desktop), JS, and Wasm JS.

## Known Issues / Limitations

- **No data persistence.** Recipes are stored in memory only, so they are lost when the app closes. There is no database or backend, by design.
- **Meal planning is not implemented.** The About screen lists "Plan simple meals for students", but the app currently offers recipe management only.
- **Android back button.** Navigation is a simple in-app screen switch, so the system back button closes the app instead of going back. Use the in-app **←** arrows.
- **Screen state resets.** On Android, rotating the device returns the app to My Recipes. Search, filter, and sort selections reset when you leave and return to the list.
- **Images.** Images appear only on the recipe details screen, not in the list. They need a direct `https://` image link and an internet connection. On the web targets, some image hosts may be blocked by browser (CORS) restrictions. If an image can't load, the details area stays blank.
- **Fixed categories.** The category list (Breakfast, Lunch, Dinner, Snack, Dessert, Drink) can't be customized by the user.
- **Logo.** The About screen uses a text "MM" badge instead of a logo image.
- **Cosmetic.** The add and edit forms show a heading that repeats the top bar title.

<!-- VERIFY: add any platform-specific problems you saw while testing, and list which platforms you actually tested -->

## Project Structure

<!-- VERIFY: module and folder names -->

```
MealMate/
├── README.md
├── build.gradle.kts / settings.gradle.kts   # Gradle configuration
├── gradle/                                  # Version catalog (libs.versions.toml)
├── shared/                                  # Shared Kotlin Multiplatform module
│   └── src/commonMain/kotlin/com/example/mealmateapp/
│       ├── App.kt                           # App entry point (theme + navigation)
│       ├── model/                           # Recipe data class
│       ├── data/                            # RecipeProvider (shared in-memory recipe state)
│       ├── navigation/                      # Screen definitions and navigation logic
│       └── ui/                              # Screens: My Recipes, Add/Edit Recipe,
│                                            #          Recipe Details, About
└── platform app modules                     # Android, iOS, desktop, and web launchers
```

**How it fits together:** `RecipeProvider` is the single source of truth for recipes. All screens read from and write to it. Navigation passes only a recipe ID between screens, and the details and edit screens look the recipe up by that ID.