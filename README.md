# Nodestead

[![CI](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml/badge.svg)](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml)

Smart home control app built with **Kotlin Multiplatform** and **Compose Multiplatform**.
Android first, iOS planned – UI and logic are shared.

Nodestead talks to a self-hosted server ([nodestead-server](https://github.com/vladimirizdinsky/nodestead-server)) running on a Raspberry Pi.

## Project structure

| Module | Purpose |
|---|---|
| `composeApp` | App shell for Android and iOS (Compose Multiplatform): theme, navigation, wiring of the modules |
| `core/network` | Ktor API client for the Nodestead server |
| `androidApp` | Android application entry point |
| `feature/<name>` | One module per feature (added with the feature) |
| `build-logic` | Gradle convention plugins |

## Build

Requirements: JDK 17+, Android SDK (API 37).

```bash
./gradlew :androidApp:assembleDebug          # Android debug APK
./gradlew testAndroidHostTest                # unit tests of all modules
./gradlew detekt lint                        # static analysis
```

## How this project is developed

Development is issue-driven and done together with Claude (AI):
features are agreed on, written down as GitHub issues, approved by the owner,
implemented in pull requests and merged only after the owner's review. See [docs/workflow.md](docs/workflow.md) and [CONTRIBUTING.md](CONTRIBUTING.md).
