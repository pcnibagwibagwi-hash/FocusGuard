# FOCUS GUARD (MVP)
STATUS: code written and reviewed, NOT yet compiled or tested.

## APK banane ka tarika
A) GitHub: nayi repo banayein aur is folder ke ANDAR ki saari files upload karein
   (`.github` folder bhi). Repo > Actions > Build APK > Run workflow.
   Run green hone par neeche "FocusGuard-debug" artifact download karke unzip karein.
B) Android Studio: folder Open karein > Sync > Build > Build APK(s).
C) Terminal (JDK 17 + Android SDK): ./gradlew assembleDebug

APK: app/build/outputs/apk/debug/app-debug.apk

## Install
1. APK phone par kholein, "Install unknown apps" allow karein.
2. Dashboard ke "Finish setup" se Accessibility aur Usage Access on karein.
   Android 13+ par Accessibility greyed ho to: Settings > Apps > Focus Guard > menu > Allow restricted settings.
3. Notification permission allow karein.
4. Kuch phones (Xiaomi, Oppo, Vivo) par battery setting "No restrictions" karein.

## Test checklist
- Instagram select karein, 1 minute custom session start karein, Instagram kholein: block screen, message, countdown.
- Home dabakar turant dobara kholein: phir se block hona chahiye.
- Return to Focus: Focus tab khulna chahiye.
- Pause / Resume, Emergency unlock, Strict mode.
- App band karke session khatam hone ka notification dekhein.
- Stats: weekly data, attempts, session history.
- Phone restart ke baad session aur reminder.

## Limits
- Screen time Android ke usage events se banta hai; phone ke Digital Wellbeing se thoda alag ho sakta hai,
  aur purane dinon ka data kuch dino tak hi milta hai.
- Accessibility off karne par blocking band ho jati hai.

Privacy: data phone par hi rehta hai; app ke paas internet permission nahi hai.
