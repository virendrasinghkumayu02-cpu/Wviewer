# WhatsApp Export Viewer — Android source project

Features: import WhatsApp exported TXT, WhatsApp-inspired chat bubbles, sender/date/time display, keyword search, multiline messages, offline local viewing.

## Build APK with Android Studio
1. Install Android Studio on a PC/Mac.
2. Open this folder as a Gradle project and sync.
3. Install Android SDK 35 if prompted.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
5. APK output: `app/build/outputs/apk/debug/app-debug.apk`

WhatsApp export: Chat > ⋮ > More > Export chat > Without media, then import the TXT file in this app.

This is an initial project source, not a precompiled or signed APK. Export formats vary; parser supports common date formats. Media files are not yet shown as thumbnails, and chat data stays on device.
