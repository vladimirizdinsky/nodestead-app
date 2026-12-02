# Nodestead

[![CI](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml/badge.svg)](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml)

Smart home control app built with **Kotlin Multiplatform** and **Compose Multiplatform**.
Android first, iOS planned – UI and logic are shared.

Nodestead talks to a self-hosted server ([nodestead-server](https://github.com/vladimirizdinsky/nodestead-server)) running on a Raspberry Pi.

## Project structure

| Module | Purpose |
|---|---|
| `composeApp` | Shared UI (Compose Multiplatform) and logic for Android and iOS |
| `androidApp` | Android application entry point |
| `build-logic` | Gradle convention plugins |

## Build

Requirements: JDK 17+, Android SDK (API 37).

```bash
./gradlew :androidApp:assembleDebug          # Android debug APK
./gradlew :composeApp:testAndroidHostTest    # unit tests
./gradlew detekt lint                        # static analysis
```

## How this project is developed

Development is issue-driven and done together with Claude (AI):
features are agreed on, written down as GitHub issues, approved by the owner,
implemented in pull requests and merged only after the owner's review. See [docs/workflow.md](docs/workflow.md). See also [CONTRIBUTING.md](CONTRIBUTING.md).
