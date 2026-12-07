# Reels Pause

An Android focus helper that places a full-screen reminder over Instagram's Reels viewer. Instagram itself remains installed and usable for other screens.

## What it does

- Uses Android's AccessibilityService to inspect visible labels and view identifiers in the official Instagram app.
- Shows a reminder when it recognizes the Reels viewer; “Back to Instagram” returns to the prior screen.
- Processes screen content locally. This project has no network permission, analytics, ads, or backend.

Instagram can change its interface at any time, so screen detection is heuristic and may need maintenance. It currently looks for a Reels label together with viewer actions such as Like, Comment, Share, Audio, or Follow. It does not modify Instagram or use a private Instagram API.

## Install and enable

1. Build and install the debug APK (see below), or open the project in Android Studio.
2. Open Reels Pause and tap **Enable Reels blocker**.
3. In Android Accessibility settings, select **Reels Pause blocker** and enable it. Review Android's system disclosure and confirm.
4. Open Instagram and navigate to Reels to try the reminder.

The service is opt-in and only listens to events from `com.instagram.android`. Turn it off any time in Android Accessibility settings.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Android Build Tools 35.0.0. Run `gradle assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the debug APK on pushes and pull requests. Public releases should use a properly signed release build; never commit signing keys or passwords.

## Privacy and Play publishing

Read [PRIVACY.md](PRIVACY.md) and [PUBLISHING.md](PUBLISHING.md). This app uses AccessibilityService for its core blocking feature, requires clear in-app disclosure and explicit opt-in, and must complete Google's Accessibility API declaration if distributed through Google Play. Acceptance is subject to Google Play review. The app is not affiliated with Instagram or Meta.

## License

MIT. See [LICENSE](LICENSE).
