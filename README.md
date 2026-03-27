# Roast Me AI 🔥

A simple, savage, and playful Android app that roasts you based on your name or bio.

## Features
- **Dark Theme UI**: Sleek and modern interface.
- **AI-Powered Roasts**: Generates funny and savage roasts.
- **Copy to Clipboard**: Easily copy your roast to share elsewhere.
- **Android Share Intent**: Share your roast directly with friends.

## How to Build
1. **Open in Android Studio**:
   - Download or clone this project.
   - Open Android Studio and select "Open an Existing Project".
   - Navigate to the `RoastMeAI` folder and click OK.
2. **Set up API Key**:
   - Open `app/src/main/java/com/example/roastmeai/MainActivity.kt`.
   - Replace `YOUR_OPENAI_API_KEY` with your actual OpenAI API key to enable real AI roasts.
   - If no key is provided, the app will use a set of pre-defined funny roasts.
3. **Build APK**:
   - Go to `Build` > `Build Bundle(s) / APK(s)` > `Build APK(s)`.
   - Once finished, a notification will appear with a link to the `debug/app-debug.apk` file.

## Requirements
- Android Studio Flamingo or newer.
- Android SDK 33 (Compile SDK).
- Minimum Android version: 7.0 (API 24).
