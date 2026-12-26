# Visual design

How the app should look. This folder is a **generated export** from the design tool – never edit it by hand.
A design change is a new export in its own PR.

- `screens/<name>-light.png`, `screens/<name>-dark.png` – pictures at 2× (the screen is 390 dp wide)
- `source/<name>.html` – source of the screen: exact sizes, colors, Slovak texts and states
- `images/` – device illustrations used by the sources

All content is fictional: device names, rooms, people, server addresses and the QR code.

## Screens

| Source | Pictures (`-light` / `-dark`) | Issue |
|---|---|---|
| [connect](source/connect.html) | `connect`, `connect-error`, `connect-joining`, `connect-denied` (no network permission), `connect-denied-settings` (permission can be granted only in the system settings), `connect-scanner` | #86 |
| [network-access](source/network-access.html) | `network-access` | #91 |
| [maintenance](source/maintenance.html) | `maintenance` | #91 |
| [dialogs](source/dialogs.html) | `dialogs` | #91 |
| [more](source/more.html) | `more`, `more-log-out` | #87 (bottom navigation), #88 |
| [users](source/users.html) | `users`, `users-remove` | #89 |
| [add-user](source/add-user.html) | `add-user` | #90 |
| [add-user-qr](source/add-user-qr.html) | `add-user-qr`, `add-user-qr-expired` | #90 |
| [devices](source/devices.html) | `devices` | #87 (bottom navigation); the device list has no issue yet |
| [device-detail](source/device-detail.html) | `device-detail` (with a fan), `device-detail-panel` (heater only), `device-detail-rename` | no issue yet |

Some pictures are taller than a phone screen, so that they show the whole scrollable content.

## Reading the sources

The sources are meant to be **read**, not opened in a browser – the runtime of the design tool is not included.

- 1 CSS `px` = 1 dp; for `font-size` and `line-height` 1 `px` = 1 sp.
- `var(--name)` is a color. The values of both themes are in the script at the end of the file (`themeVars`), chosen by `dark`.
- `{{name}}` is a value returned by `renderVals()` in the same script; the script also holds the states and most of the variable texts.
- `<sc-if value="{{x}}">` is shown only when `x` is true, `<sc-for list="{{items}}" as="item">` repeats its content.

## Using the design

- Look at the pictures **and** the source before implementing a screen.
- If the issue and the design differ, **the issue wins**; mention the difference in the PR.
- Colors, sizes, typography and components come from `core:ui`. Nothing is copied from the HTML into code. If something is missing in `core:ui`, say so in the PR.
- Texts belong to Compose resources; the design has only the Slovak ones.
