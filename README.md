# CraftBot

Android Jetpack Compose app (`minSdk 26`, `targetSdk 34`) for automating Free Fire MAX (`com.dts.freefiremax`) Craftland map editor steps on your own device and test account.

> **Disclaimer**: Automating game UI may violate Free Fire terms of service and risk account action. **Use a test account only.**

## Features
- **AccessibilityService (`CraftBotService`)**: Reads UI nodes (skipping all password/OTP fields), performs `tap`, `longPress`, `drag`, `typeText`, `back`, and `home` strictly inside `com.dts.freefiremax`.
- **Floating Overlay (`OverlayService`)**: Always-on-top Start / Pause / Stop buttons and live status log. Pressing **Stop** cancels execution immediately.
- **Spec Parser & Validator**: Bundles `templates/*.spec.json` and `skills/*/SKILL.md` from `Rajnishcodex/craftland-skills` in `app/src/main/assets/` and ports `map_tool.py` validation rules to Kotlin.
- **2-Point Calibration**: Converts relative Craftland grid coordinates `(x, z)` to screen pixels `(px, py)` from 2 user-recorded reference points.
- **Safety Gates**: Always pauses for human approval before `PUBLISH`, diamond spending, purchase/confirm dialogs, or cover image/text submission.
- **Optional AI Mode (Antigravity Login)**: Disabled by default. Connects to your local **AgentOS** Antigravity bridge (`http://127.0.0.1:1236` or `1238`) so you can reuse your Antigravity OAuth login (`Check Login` / `Login with Antigravity`) without needing a separate API key.

## Setup & Installation
1. Open the `CraftBot` folder in **Android Studio** (or download `app-debug.apk` from the GitHub Actions `build.yml` workflow artifacts) and install on your device.
2. Open **CraftBot** → **Home**:
   - Tap **Open Accessibility Settings** and enable **CraftBot** manually.
   - Tap **Grant Overlay Permission** and allow "Display over other apps".
3. **Sign in** to Free Fire MAX yourself (CraftBot never reads or stores passwords/OTPs).

## 2-Point Calibration Steps
1. Enable **Developer Options → Pointer Location** on your Android device (to see exact screen X/Y pixel coordinates).
2. Open Free Fire MAX → Craftland → Studio → Open a map editor.
3. Tap two known grid points (for example grid `(0, 0)` and `(10, 10)`) and note their screen X/Y pixels.
4. Open **CraftBot → Calibrate**, enter both grid + pixel pairs, and tap **Save Calibration**.

## Known TODOs
- Exact Craftland editor button coordinates (e.g., object palette drag origin, Test Play button) vary by screen resolution and game updates and are **not** hardcoded guesses. See `UiAnchors` in `SpecStepBuilder.kt` (`TODO` markers).
- `AntigravityClient.requestNextAction` targets `/api/agy/step` on the local AgentOS bridge (`TODO`: verify against your installed AgentOS bridge version).
