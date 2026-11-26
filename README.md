# Elify Native – Beauty Tools Preview

Native Android project (Kotlin + Jetpack Compose), no WebView.

This preview adds:
- Lip color overlay around the detected mouth landmark
- Blush and contour approximation around detected face box
- Lashes/brow darkening approximation around detected eye landmarks
- Eye-area brightness control (not geometric eye enlargement yet)
- Basic lower-image center warp for body slimming (not body segmentation)
- Heuristic corner-color background replacement presets
- Emoji/text sticker overlay and simple global beauty effects

Limitations: These are heuristic image operations, not BeautyPlus-quality segmentation or face/body mesh. Background replacement can affect foreground pixels similar in color to the top-left corner. Stickers are placed in a fixed corner. Most controls are applied during export, not as a live full-resolution preview. Android build has not been run in this environment.

Open in Android Studio and build the APK.
