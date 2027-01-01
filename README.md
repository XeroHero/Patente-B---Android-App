# Patente B

An Android app for practising the Italian category B driving theory quiz. The app is in Italian and written in Kotlin.

It has 7,020 true/false questions across 25 topics, many with pictures, and works offline.

## Features

- **Exam simulation:** 30 questions, passed with 3 mistakes or fewer
- **Practice:** by topic, all questions, the ones you haven't answered yet, the ones you have already answered, or the ones you have got wrong (the last three either all or by topic)
- **Study notes:** each topic's questions with their answers and explanations
- **Explanations** after answering, which you can turn off
- **Progress:** stats on the home screen, backup to a file, and optional sync with a Google account
- Light and dark themes

## Build

1. Open the project folder in a recent version of Android Studio.
2. Let Gradle sync, installing Android SDK 37 if asked.
3. Run the `app` configuration on a device or emulator with Android 7.0 (API 24) or newer.

## Cloud sync (optional)

The app builds and works without this.

1. Create a Firebase project and add an Android app with the package name `dev.xerohero.patente2026` and your signing key's SHA-1 fingerprint.
2. Enable Google sign-in under Authentication, and create a Firestore database.
3. Publish the rules in [`firestore.rules`](firestore.rules).
4. Put the downloaded `google-services.json` in `app/`. Git ignores it.

## Note

This is an unofficial study aid. The explanations are largely AI-written and may contain mistakes, so check anything doubtful against the current Codice della Strada.
