# Focus Guard
Offline focus timer, app blocker and routine planner. **In development: not yet compiled or tested; see PROGRESS.md.**

## Stack
Kotlin 2.0.21, Compose BOM 2024.09.03, Material 3, Room 2.6.1, DataStore 1.1.1, AGP 8.7.3, Gradle 8.9, JDK 17, SDK 29 to 35.

## Folders (app/src/main/java/com/focusguard)
`data` storage and statistics, `session` timer, `blocker` app blocking, `routine` tasks and reminders,
`usage` screen time, `ui` screens, components and ViewModels.

## Build
Install Android SDK 35, JDK 17 and Gradle 8.9 (no wrapper jar), then run
`gradle testDebugUnitTest lintDebug assembleDebug`.

GitHub: upload this folder's contents, including `.github`, to the `main` branch. Open Actions, run **Build**,
and download the `focus-guard-debug-apk` artifact. Install with `adb install app-debug.apk`.

## Permissions
- Accessibility (required to block): sees which app is in front, not screen content.
  Sideloaded installs on Android 13+ may need App info, then Allow restricted settings.
- Usage Access (optional): screen time.
- Notifications: countdown and reminders.
- Alarms and reminders: allow in system settings for exact times; otherwise reminders may be late.

If the service or reminders stop, exclude Focus Guard from battery optimization.

## Testing checklist (physical phone)
Block a selected app; pause and resume; emergency unlock expiry; reboot during a session;
a reminder with Start Focus; export then import; screen time with and without access.

## Android limitations
Force-stopping the app cancels alarms and can turn off Accessibility. A blocked app already on screen
when blocking resumes is caught at the next window change. After a reboot a session returns paused with the
time left at its last start, resume or unlock change.

## Privacy
No INTERNET permission, analytics or cloud. Data stays on the device; backups are files you choose to export.
