# Nodestead

[![CI](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml/badge.svg)](https://github.com/vladimirizdinsky/nodestead-app/actions/workflows/ci.yml)

Smart home control app built with **Kotlin Multiplatform** and **Compose Multiplatform**.
Android first, iOS planned – UI and logic are shared.

Nodestead talks to a self-hosted server ([nodestead-server](https://github.com/vladimirizdinsky/nodestead-server)) running on a Raspberry Pi.

## Project structure

| Module | Purpose |
|---|---|
| `composeApp` | App shell for Android and iOS (Compose Multiplatform): theme, navigation, wiring of the modules |
| `core/localnetwork` | Local (home network) address rule and the Android local network permission helper |
| `core/ui` | Theme (Nodestead palette, typography, shapes) and shared UI components |
| `core/network` | Shared HTTP client and call helpers for the Nodestead server API |
| `androidApp` | Android application entry point |
| `feature/<name>` | One module per feature (added with the feature) |
| `build-logic` | Gradle convention plugins |

The visual design of the screens is in [`docs/design`](docs/design/README.md).

## Build

Requirements: JDK 17+, Android SDK (API 37).

```bash
./gradlew :androidApp:assembleDebug          # Android debug APK
./gradlew testAndroidHostTest                # unit tests of all modules
./gradlew detekt lint                        # static analysis
```

## Server address

The app has no fixed server address. On first start it shows onboarding: the user pastes the invitation link
(`http(s)://<host>[:port]/invite/<code>`) and enters a name, and the app saves the session (server address +
device token). Plain `http` is accepted only for private / local addresses: IPv4 `10/8`, `172.16/12`,
`192.168/16`, `127/8`; IPv6 `::1`, `fd00::/8`, `fe80::/10`; single-label host names (e.g. `localhost`,
`raspberrypi`) and names under `.local`, `.home.arpa` or `.lan` (e.g. `nodestead.local`). Every other server must
use `https`.

- **Android** allows cleartext traffic in `network_security_config.xml`; the link parser enforces the rule above.
  The encrypted session (`nodestead_session` shared preferences) is excluded from Auto Backup and device-to-device
  transfer (`data_extraction_rules.xml`, `backup_rules.xml`, referenced from `AndroidManifest.xml`).
- **iOS:** the `iosApp` Xcode project does not exist yet. When it is created, its `Info.plist` must allow plain
  http to local addresses:
  ```xml
  <key>NSAppTransportSecurity</key>
  <dict>
      <key>NSAllowsLocalNetworking</key>
      <true/>
  </dict>
  ```
  and register the URL scheme `nodestead` for invite deep links, passing opened URLs to `openDeepLink(url:)`
  (`MainViewControllerKt.openDeepLink(url:)` in Swift, e.g. from SwiftUI `.onOpenURL`):
  ```xml
  <key>CFBundleURLTypes</key>
  <array>
      <dict>
          <key>CFBundleURLSchemes</key>
          <array>
              <string>nodestead</string>
          </array>
      </dict>
  </array>
  ```

### Invite deep link

"Open in Nodestead" on the server's invite page opens the app with the deep link
`nodestead://invite?link=<url-encoded invitation link>`; the link is checked by the same parser and filled into
onboarding. If the app already has a session, it asks first; the current session stays until joining with the
invitation succeeds, and "Cancel" in onboarding returns to the app with it.
Links that are not usable invitation links are ignored. Manual check on Android (emulator / device):
```
adb shell am start -a android.intent.action.VIEW \
  -d 'nodestead://invite?link=http%3A%2F%2Fnodestead.local%3A8080%2Finvite%2Fabc123'
```
Onboarding opens with the link filled in (with a session: after confirming the question).

## How this project is developed

Development is issue-driven and done together with Claude (AI):
features are agreed on, written down as GitHub issues, approved by the owner,
implemented in pull requests and merged only after the owner's review. See [docs/workflow.md](docs/workflow.md) and [CONTRIBUTING.md](CONTRIBUTING.md).
