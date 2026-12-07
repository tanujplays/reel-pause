# Reels Pause

An Android focus helper that places a full-screen reminder over Instagram's Reels viewer. Instagram itself remains installed and usable for other screens.

## Download

[**Download the latest APK**](https://github.com/tanujplays/reel-pause/releases/latest/download/reels-pause.apk) for Android. If there is no release yet, see [Releases](https://github.com/tanujplays/reel-pause/releases) after the maintainer publishes the first version. Android may ask you to confirm installation from your browser or file manager.

## What it does

- Uses Android's AccessibilityService to inspect visible labels and view identifiers in the official Instagram app.
- Shows a reminder when it recognizes the Reels viewer; “Back to Instagram” returns to the prior screen.
- Processes screen content locally. This project has no network permission, analytics, ads, or backend.

Instagram can change its interface at any time, so screen detection is heuristic and may need maintenance. It currently looks for a Reels label together with viewer actions such as Like, Comment, Share, Audio, or Follow. It does not modify Instagram or use a private Instagram API.

## Install and enable

1. Build and install the debug APK (see below), or open the project in Android Studio.
2. Open Reels Pause and tap **Enable Reels blocker**.
3. In Android Accessibility settings, select **Reels Pause blocker** and enable it. Review Android's system disclosure and confirm.
4. Return to Reels Pause and use the **Block Reels** switch to turn blocking on or pause it whenever you like.
5. Open Instagram and navigate to Reels to try the reminder.

The service is opt-in and only listens to events from `com.instagram.android`. Use the in-app **Block Reels** switch to pause or resume blocking. To stop Accessibility access entirely, turn the service off in Android Accessibility settings.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Android Build Tools 35.0.0. Run `gradle assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the debug APK on pushes and pull requests. Public releases should use a properly signed release build; never commit signing keys or passwords.

To publish a downloadable test build, push a version tag such as `v1.0.0`. GitHub Actions builds the APK and attaches `reels-pause.apk` to a GitHub Release. The download button above always points to the latest release.

## Privacy and Play publishing

Read [PRIVACY.md](PRIVACY.md) and [PUBLISHING.md](PUBLISHING.md). This app uses AccessibilityService for its core blocking feature, requires clear in-app disclosure and explicit opt-in, and must complete Google's Accessibility API declaration if distributed through Google Play. Acceptance is subject to Google Play review. The app is not affiliated with Instagram or Meta.

## License

MIT. See [LICENSE](LICENSE).
