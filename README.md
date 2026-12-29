<div align="center">
  <img src="app/src/main/res/drawable/cts_extended_logo.png" width="160" height="160" alt="CTS Next Logo">
  <h1>CTS Next</h1>
  <p>A fast, privacy-first Circle to Search fork for Android with manual Ask-only search, unified text &amp; image copy tools, on-demand tap-to-crop image detection, and zero-root native LSPosed trigger support.</p>
</div>

---

**CTS Next** is an open-source Android utility that lets you copy text, crop images, translate, scan QR codes, or run visual/text searches from any screen. Built on top of **CTS-Extended** (a fork of [AKS-Labs/CircleToSearch](https://github.com/AKS-Labs/CircleToSearch)), CTS Next focuses on speed, manual control, and a cleaner Material 3 workflow—with zero root permissions required inside the app.

---

## What's New in CTS Next

- **Zero-Root Native System Trigger (LSPosed)**: Hooks `system_server` (`android`) so holding the navigation pill or using Quick Tap launches CTS Next natively using Android's OS screenshot pipeline—keeping stock `FLAG_SECURE` banking/privacy protection intact and requiring zero `su` access for the app.
- **Instant Live Toggle**: Switch between CTS Next and stock Google Circle to Search anytime from **Triggers → Native CTS Trigger** with no reboot.
- **Adaptive Option 2A Mini-Dock (Pin Removed)**: Replaced the cluttered toolbar and removed Accessibility-dependent Pin in favor of one compact Material 3 pill with crisp icons and micro-labels (`Text`, `Select`, `Image`, `Share`, `Save`, `Search`).
- **Dual Text & Image Actions on Any Drawn Shape**: Drawing any circle or box detects OCR text inside it live—offering 1-tap **Copy text**, Google CTS-style **Select text** handles, and **Copy image** to clipboard (which survives closing the overlay).
- **Strict Manual Ask-Only Search**: Everything stays local until you explicitly tap **Search**—no automatic uploads or accidental searches.
- **On-Demand Tap-to-Crop Image Detector**: Toggleable bottom-bar **Image** picker (configured in **Triggers → Overlay Tools**) that stays sticky across multiple crops in a session—tap any photo, YouTube thumbnail, or image in Android Recents for an instant edge-snapped crop.
- **Faster Launch & Snappier Animations**: Moved cookie clearing and cache cleanup off the main thread, eliminated redundant full-screen bitmap copies, and trimmed overlay/selection animation durations.

---

## Usage & Setup

All core **CTS Next** features—Option 2A Mini-Dock, dual text/image copy, Tap-to-Crop Image Detector, offline OCR & translation, and Ask-only search—work identically for both **Non-Root** and **Root** users. Only the system trigger method differs.

### For Non-Root Users

1. **Install CTS Next** from the latest release APK.
2. **Choose a Trigger Method** (no root required):
   - **Default Digital Assistant (Recommended)**: Set CTS Next as your device's default digital assistant app in Android Settings to launch via home/nav-bar long-press or corner swipe.
   - **Quick Settings Tile**: Add the CTS Next tile to your Android Quick Settings panel.
   - **In-App Triggers**: Open **Triggers** to enable the Floating Bubble, volume-key combos, or status-bar/bottom-edge gestures (requires Accessibility permission).
   - **Automation**: Trigger via broadcast `com.codingsenpi.ctsextended.action.TRIGGER_SEARCH` from Tasker, MacroDroid, or gesture apps.
3. **Xiaomi HyperOS / MIUI Users**:
   - Install [**HyperCTS Bridge**](https://github.com/codingsenpi/HyperCTS-Bridge), grant it **Display pop-up windows while running in the background**, and long-press the navigation pill to launch CTS Next directly.

### For Root / LSPosed Users (Native System Trigger)

> **Important:** Keep root/superuser access **OFF** for CTS Next in KernelSU / Magisk. The app contains zero `su` or shell calls—LSPosed handles the `system_server` hook cleanly while keeping banking apps under stock `FLAG_SECURE` behavior.

1. **Install CTS Next** and leave superuser permission **disabled** for it.
2. **Enable in LSPosed Manager**: Open **LSPosed Manager → Modules → CTS Next**, enable the module, and check **only `System Framework` (`android`)** in the scope list.
3. **Reboot once** so `system_server` loads the hook.
4. **Activate in App**: Open **CTS Next → Triggers** and turn **Native CTS Trigger** **ON** (you can leave Floating Bubble and Accessibility **OFF**).
5. **Trigger Natively**: Hold the navigation pill or use Quick Tap to open CTS Next directly. Flip **Native CTS Trigger** **OFF** anytime to fall back to stock Google Circle to Search on the next trigger—no reboot needed.

---

## Core Features (Inherited from CTS-Extended)

- **Direct Multi-Engine & AI Visual Search**: Upload crops directly inside the WebView (no third-party image host) to **Google Lens**, **Bing**, **Yandex**, **TinEye**, **Duck.ai**, and **Brave Leo** with customizable AI prompts.
- **Privacy & Performance Modes**: Choose between **Ask before searching**, **Instant search**, or **Offline only**, with optional tab preloading and per-tab Desktop mode.
- **Configurable In-App Text Search**: Search selected text across toggleable engines (**Google**, **Bing**, **DuckDuckGo**, **Brave**, **Ecosia**, **Perplexity**, **Yandex**, **Qwant**, **Startpage**, **Mojeek**, **Wikipedia**, **Kagi**, **Duck.ai**, **Brave AI**) or a **Custom (`%s`)** URL.
- **100% On-Device OCR, Translation & Smart Entities**: Instant capture-time Tesseract OCR, offline screen translation, QR/barcode scanning, and Smart Entity chips (links, emails, phone numbers, UPI).

---

## Upstream & License

**CTS Next** is a fork of **CTS-Extended**, which is based on [**AKS-Labs/CircleToSearch**](https://github.com/AKS-Labs/CircleToSearch).  
Licensed under the [GNU General Public License v3.0](LICENSE).
