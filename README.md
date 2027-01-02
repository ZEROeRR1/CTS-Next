<div align="center">
  <img src="app/src/main/res/drawable/cts_next_logo.png" width="160" height="160" alt="CTS Next Logo">
  <h1>CTS Next</h1>
  <p>A fast, privacy-first Circle to Search fork for Android with manual Ask-only search, unified text &amp; image copy tools, on-demand tap-to-crop image detection, and zero-root native LSPosed trigger support.</p>
</div>

---

**CTS Next** is an open-source Android utility that lets you copy text, crop images, translate, scan QR codes, or run visual/text searches from any screen. Built on top of [**CTS-Extended**](https://github.com/codingsenpi/CTS-Extended) (a fork of [**AKS-Labs/CircleToSearch**](https://github.com/AKS-Labs/CircleToSearch)), CTS Next focuses on speed, manual control, and a cleaner Material 3 workflow—with zero root permissions required inside the app.

---

## What's New in CTS Next
- **Added a very smooth lightweight animation to exit and entry**
- **Added option to copy translated text**
- **Move search bar to top & vice versa by swipe up and down on search bar**
- **Added specific region translate**
- **performance optimization**
- **Native search behaviour**
- **Ui changed to match native Google cts**
- **Zero-Root LSPosed Trigger:** Native nav-pill & Quick Tap launch, `FLAG_SECURE` intact.
- **Live Trigger Toggle:** Switch between CTS Next and stock Google CTS without rebooting.
- **Compact Mini-Dock:** Pin removed; single Material 3 pill (`Text`, `Select`, `Translate`, `Image`, `Share`, `Save`, `Search`).
- **Region-Only Translate:** Translate just the selected box.
- **Strict Ask-Only Search:** Local until you tap **Search**.
- **added image picker** auto pick and crop image ,no need to fiddle around 
- **Hold-to-Arm Image Picker:** Hold to crop, tap to switch images, scribble/draw to exit.
- **Auto-Close Actions:** Overlay closes automatically after copy, share, save, QR, or entity taps.
- **Faster & Cleaner:** Trimmed animations and async cache sweep.

---

## Usage & Setup

All core **CTS Next** features—Option 2A Mini-Dock, dual text/image copy, Tap-to-Crop Image Detector, offline OCR & translation, and Ask-only search—work identically for both **Non-Root** and **Root** users. Only the system trigger method differs.

### For Non-Root Users

1. **Install CTS Next** from the latest release APK.
2. **Choose a Trigger Method** (no root required):
   - **Default Digital Assistant (Recommended)**: Set CTS Next as your device's default digital assistant app in Android Settings to launch via home/nav-bar long-press or corner swipe.
   - **Quick Settings Tile**: Add the CTS Next tile to your Android Quick Settings panel.
   - **In-App Triggers**: Open **Triggers** to enable the Floating Bubble, volume-key combos, or status-bar/bottom-edge gestures (requires Accessibility permission).
   - **Automation**: Trigger via broadcast `com.ctsnext.app.action.TRIGGER_SEARCH` from Tasker, MacroDroid, or gesture apps.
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

**CTS Next** is a fork of [**CTS-Extended**](https://github.com/codingsenpi/CTS-Extended), which is based on [**AKS-Labs/CircleToSearch**](https://github.com/AKS-Labs/CircleToSearch).  
Licensed under the [GNU General Public License v3.0](LICENSE).
