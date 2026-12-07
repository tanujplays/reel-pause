# Publishing checklist

## GitHub

1. Create a **public** repository named `reels-pause` under the intended GitHub account.
2. Push this source tree to the repository's default branch.
3. Push a version tag such as `v1.0.0` to trigger a GitHub Release with the `reels-pause.apk` download.
4. Confirm the Actions workflow completes and the release asset downloads and installs on a test phone.
5. Add screenshots and a short screen-recording of setup and Reels blocking before inviting testers.

## Google Play

- Complete the Accessibility API declaration and explain the feature in the store listing.
- Show prominent in-app disclosure and obtain affirmative consent before sending the user to Android Accessibility settings.
- Provide an accessible privacy policy URL and accurate Data safety answers.
- Test on multiple Android versions and Instagram releases; review Play's policies before submission.
- Create a signed release using a private upload key held outside the repository. Do not publish a debug APK as a production release.
- The automated GitHub Release currently attaches a debug APK for testing and sideloading; it is not a production-signed Play Store package.
- Confirm the app's name, icon, screenshots, target SDK, and store metadata.

Public source code and a successful GitHub build do not guarantee approval by Google Play. The service must be reviewed for policy compliance before distribution.
