# CartCue

**CartCue** is a fast, 100% offline shopping to-do app for Android with a visual tile grid, instant accent-insensitive search (English & Czech), and Material You dynamic theming.

## Features

- **Fast visual shopping grid:** Items are displayed as clear, tinted monochrome tiles grouped by category to mirror store aisles.
- **Instant search & recent cues:** Type two letters (with or without Czech diacritics, e.g. `mas` → *Máslo*) or tap recently bought items directly.
- **100% offline & private:** Bundled catalog and icons work immediately with zero network permissions, no accounts, and no tracking.
- **Customizable:** Manage multiple lists, set a default startup list, reorder store categories, and pick Material You dynamic colors or six built-in themes.

## Building

1. Clone the repository:
   ```sh
   git clone https://github.com/ktollinger/CartCue.git
   cd CartCue
   ```
2. Build a debug APK:
   ```sh
   ./gradlew assembleDebug
   ```
3. For signed release builds, create an untracked `keystore.properties` file in the project root:
   ```properties
   storeFile=release-keystore.jks
   storePassword=...
   keyAlias=...
   keyPassword=...
   ```
   and run `./gradlew assembleRelease`.

## License & Attribution

- **Source Code:** Licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE).
- **Upstream Attribution:** CartCue is a modernized fork of [Grocery Genius](https://github.com/DanielRendox/GroceryGenius) originally created by **Daniel Rendox** under GPLv3.
- **Icons:** All product icons in `app/src/main/assets/icons/` were newly generated for CartCue (replacing the non-commercial icon set from upstream) and are dedicated to the public domain under **CC0-1.0**.
- **Privacy:** See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
