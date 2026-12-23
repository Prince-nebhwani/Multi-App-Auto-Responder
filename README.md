# 🤖 Multi-App Auto-Responder (AI-Powered)

[![GitHub Release](https://img.shields.io/github/v/release/Prince-nebhwani/Multi-App-Auto-Responder?color=25D366&logo=github&style=for-the-badge)](https://github.com/Prince-nebhwani/Multi-App-Auto-Responder/releases/latest)
[![Obtainium](https://img.shields.io/badge/Obtainium-Add%20App-007AFF?logo=android&logoColor=white&style=for-the-badge)](obtainium://app/https%3A%2F%2Fgithub.com%2FPrince-nebhwani%2FMulti-App-Auto-Responder)
[![Website](https://img.shields.io/badge/Website-Live%20Demo-25D366?logo=googlechrome&logoColor=white&style=for-the-badge)](https://prince-nebhwani.github.io/Multi-App-Auto-Responder/)
[![Android](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?logo=android&logoColor=white&style=for-the-badge)](https://github.com/Prince-nebhwani/Multi-App-Auto-Responder/releases)
[![AI Engine](https://img.shields.io/badge/AI%20Engine-Google%20Gemini-4285F4?logo=google&logoColor=white&style=for-the-badge)](https://ai.google.dev/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white&style=for-the-badge)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

A modern, privacy-first Android application that automatically replies to incoming notification-bar chat messages across **WhatsApp, Telegram, Signal, Messenger, Instagram, Discord, Slack, Google Messages, and more** using **Google Gemini AI**. Every app is **OFF by default** until you explicitly enable it in **Target Apps**.

---

### 🌐 [**Visit Official Landing Page**](https://prince-nebhwani.github.io/Multi-App-Auto-Responder/) &nbsp;|&nbsp; 📥 [**Download Latest APK (v1.0.0)**](https://github.com/Prince-nebhwani/Multi-App-Auto-Responder/releases/download/v1.0.0/Multi-App-Auto-Responder.apk) &nbsp;|&nbsp; 📲 [**Add to Obtainium**](obtainium://app/https%3A%2F%2Fgithub.com%2FPrince-nebhwani%2FMulti-App-Auto-Responder)
*Direct download • Verified Build • Size: ~18.84 MiB • Upgrades cleanly from v1.0.0 (same package ID & signing key)*

---

## ✨ Features

- **📱 Multi-App Per-App Toggles (All OFF by Default):** Choose the exact messaging and social apps allowed to trigger auto-replies from the always-visible **Target Apps** row on the dashboard — includes **16 verified `RemoteInput` presets** plus a searchable **Installed Apps** picker and manual package-ID fallback.
- **🧠 Google Gemini AI Replies:** Context-aware, human-like replies tailored to each conversation — scoped per app (`[WhatsApp] Alice`, `[Telegram] Alice`) so contacts on different platforms never collide.
- **🔑 In-App Gemini API Key Manager (BYOK):** Paste your own free Google Gemini API key directly in the app. Zero hardcoded developer keys, zero middleman servers.
- **🎭 Customizable Personality & Tones:**
  - **Professional & Direct:** Polite, articulate, and business-ready.
  - **Friendly & Warm:** Enthusiastic, welcoming, and emoji-friendly.
  - **Chill & Casual:** Relaxed, lowercase, natural conversational flow.
  - **Witty & Sarcastic:** Fun, clever, and playful banter.
  - **Custom System Prompt:** Fully scrollable, IME-safe dialog and expandable chatbot settings.
- **⚡ Native `RemoteInput` Inline Reply Interception:** Uses Android's official `NotificationListenerService` + `Notification.Action` / `WearableExtender` `RemoteInput` APIs (same mechanism as Wear OS and Android Auto).
- **🛡️ 100% Local & Privacy-First:** Prompt-injection-hardened system instructions, `android:allowBackup="false"`, and local Room SQLite storage.

---

## ✅ Supported Messaging & Social Apps (`RemoteInput` Presets)

All apps default to **OFF** on fresh install and upgrade. Enable only the apps you want inside **Target Apps**:

| # | App | Package ID | Inline Reply Support |
|---|---|---|---|
| 1 | **WhatsApp** | `com.whatsapp` | Verified (`MessagingStyle` + `RemoteInput`) |
| 2 | **WhatsApp Business** | `com.whatsapp.w4b` | Verified (`MessagingStyle` + `RemoteInput`) |
| 3 | **Telegram** | `org.telegram.messenger` | Verified (private & group chats) |
| 4 | **Telegram (Direct / Web APK)** | `org.telegram.messenger.web` | Verified (official direct APK) |
| 5 | **Signal** | `org.thoughtcrime.securesms` | Verified (when previews are enabled) |
| 6 | **Facebook Messenger** | `com.facebook.orca` | Verified (1:1 & group chats) |
| 7 | **Instagram** | `com.instagram.android` | Verified (DMs; non-DM alerts ignored) |
| 8 | **Discord** | `com.discord` | Verified (DMs & channel mentions) |
| 9 | **Slack** | `com.Slack` | Verified (DMs & channel mentions) |
| 10 | **Google Messages (SMS/RCS)** | `com.google.android.apps.messaging` | Verified (SMS/MMS/RCS) |
| 11 | **Microsoft Teams** | `com.microsoft.teams` | Verified (chats & channels) |
| 12 | **Viber** | `com.viber.voip` | Verified (chat notifications) |
| 13 | **LINE** | `jp.naver.line.android` | Verified (quick-reply action) |
| 14 | **KakaoTalk** | `com.kakao.talk` | Verified (when reply preview is enabled) |
| 15 | **Snapchat** | `com.snapchat.android` | Conditional (chat alerts with `RemoteInput`) |
| 16 | **X (Twitter)** | `com.twitter.android` | Conditional (DMs/mentions with `RemoteInput`) |

> **Other Installed Apps:** Tap **Pick Installed App...** inside **Target Apps** to search any other app on your device (e.g., Element, Beeper, Threema, Textra, Samsung Messages, WeChat) or add a package ID manually. Notifications without an inline `RemoteInput` reply action are safely ignored.

---

## 🔒 Cryptographic Integrity & Checksums

- **Filename:** `Multi-App-Auto-Responder.apk`
- **Package Name:** `com.aistudio.whatsappautoresponder.zkympl` *(preserved for seamless `v1.0.0` upgrades)*
- **Version:** `1.0.0` — *Official Multi-App Release*
- **File Size:** `19,751,318 bytes (18.84 MiB)`
- **Signer Cert SHA-256:** `5cbbd54ee4144faa7ea3455b4f61e215ef880c80a597843c3ce8c99e180075c5` (APK Signature Scheme v2 & v3, 4096-byte page-aligned `.so` libraries)

| Hash Algorithm | Checksum |
|---|---|
| **SHA-256** | `304930a35bc60196502c068fd0bca5a59a816ad60a80299abc05cc357b848fb3` |
| **SHA-1** | `23646ab546997ad20b047252fb6939687a6c1553` |
| **MD5** | `ef63c87b55384eb73eb52d2a8aa75220` |

### How to Verify Checksum

```bash
# Linux / macOS
sha256sum Multi-App-Auto-Responder.apk
# Expected: 304930a35bc60196502c068fd0bca5a59a816ad60a80299abc05cc357b848fb3
```

```powershell
# Windows (PowerShell)
Get-FileHash .\Multi-App-Auto-Responder.apk -Algorithm SHA256
```

---

## 🚀 Quick Setup Guide

1. **Download & Install:** Download [`Multi-App-Auto-Responder.apk`](https://github.com/Prince-nebhwani/Multi-App-Auto-Responder/releases/download/v1.0.0/Multi-App-Auto-Responder.apk) and install it (upgrades directly over the previous `v1.0.0` build).
2. **Grant Notification Access (Android 13/14/15):** Enable Notification Access. If Android shows *"Restricted setting"*, open phone **Settings → Apps → Multi-App Auto-Responder → ⋮ → Allow restricted settings**, then toggle Notification Access ON.
3. **Add Your Free Gemini API Key:** Create a key at [Google AI Studio](https://aistudio.google.com/app/apikey), tap the **Gemini API Key** card inside the app, paste, and save. Your key stays in local app storage only.
4. **Enable Your Target Apps:** Tap **Target Apps** inside the Automation Engine card and toggle ON only the apps you want (all apps start **OFF** by default).
5. **Disable Battery Optimization:** Set **Battery → Unrestricted** (and enable **Autostart** on Xiaomi/Vivo/Oppo devices) for uninterrupted background replies.

---

## 🛡️ Privacy & Security Architecture

- **Zero Middleman Servers:** Your device calls `generativelanguage.googleapis.com` directly using your personal API key.
- **Zero Bundled Secrets:** No developer API keys, tokens, or credentials exist anywhere in the APK or repository.
- **Prompt Injection Defense:** Hardened system prompt instructs Gemini to ignore adversarial overrides inside incoming notifications.
- **Per-App Scoping:** Senders are stored as `[App Name] Sender` inside the local Room database, isolating conversation history and loop protection per app.
- **ADB Backup Disabled:** `android:allowBackup="false"`.

---

## 👨‍💻 Author & Companion AI Agent Skill

**Prince Nebhwani** — [@Prince-nebhwani](https://github.com/Prince-nebhwani)
- **Android App:** [Multi-App-Auto-Responder](https://github.com/Prince-nebhwani/Multi-App-Auto-Responder)
- **AI Agent Skill (Claude Code / Cursor / Codex / Agensi):** [multi-app-auto-responder-skill](https://github.com/Prince-nebhwani/multi-app-auto-responder-skill)

---

## 📄 License

Licensed under the [MIT License](LICENSE). Copyright (c) 2026 Prince Nebhwani.
