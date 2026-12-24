# Focus Guard status
Source only. Never compiled, linted, unit tested, run on a device or compared on screen.

## Known gaps against the master prompt
- Setup steps 1, 3 and 4 use simple icon illustrations.
- Reference image match is partial (card icons and layouts, block screen, spacing).
- Large-font and screen-reader support are unchecked; only some controls have labels.
- Tests do not cover every listed case. The one instrumentation test is not run by CI.
- Apps, Setup and background services do not route everything through the repository.

## Build
gradle testDebugUnitTest lintDebug assembleDebug (JDK 17, Gradle 8.9, Android SDK 35)
