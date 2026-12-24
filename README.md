<div align="center">
  <h1>**This Project Has Been moved to [Luna](https://github.com/Focus098xdd/Luna/)</h1>
  <h1>LunaBoard</h1>
  <p>An iPadOS-inspired keyboard for Android: the look and feel of the iPad keyboard, as a replacement for Gboard.</p>

  <p>
    <a href="https://github.com/Focus098xdd/LunaBoard/commits/main">
      <img src="https://img.shields.io/github/last-commit/Focus098xdd/LunaBoard" alt="last commit" />
    </a>
    <a href="https://github.com/Focus098xdd/LunaBoard/issues">
      <img src="https://img.shields.io/github/issues/Focus098xdd/LunaBoard" alt="open issues" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+" />
  </p>

</div>

LunaBoard is the keyboard companion to [Luna](https://github.com/Focus098xdd/Luna), the iPadOS-inspired launcher. It is based on Luna: the same plain-Java code style, the same Inter typeface and the same iPad-style settings screen.

## ✨ Features

| Feature | Status | What it does |
|---|---|---|
| **iPad layout** | 🟢 Works | Letters, `.?123` and `#+=` layouts with the iPad's key sizes, wide return and two shift keys |
| **Phone layout** | 🟢 Works | Centered letter rows, a dedicated backspace key, blue return key, taller keys and room above the navigation bar |
| **Key flicks** | 🟢 Works | Swipe down on a key to type the grey symbol above it |
| **Accents** | 🟢 Works | Hold a key (e, a, o, n…) and slide to an accented letter |
| **Languages** | 🟢 Works | English, Thai (Kedmanee), Spanish, French (AZERTY) and German (QWERTZ); choose them in the app, switch with the globe key |
| **Shortcut bar** | 🟢 Works | Three word suggestions, plus undo, redo and paste on phones and tablets |
| **Predictive text** | 🟡 Basic | Completes words from a built-in list of common words and learns the ones you keep typing. No next-word prediction, and none for Thai |
| **Auto-correction** | 🟡 Basic | English only: fixes common slips such as `dont` → `don't` and `i` → `I` |
| **Auto-capitalization** | 🟢 Works | Capitalises sentences where the text field asks for it; double-tap shift for caps lock |
| **“.” shortcut** | 🟢 Works | Double-tap the space bar for a full stop and a space |
| **Cursor control** | 🟢 Works | Drag along the space bar to move the cursor |
| **Emoji** | 🟢 Works | Eight categories of emoji in place of the keys |
| **Return key** | 🟢 Works | Becomes Go, Search, Send, Next or Done (blue) to match the text field |
| **Light & Dark themes** | 🟢 Works | Follows the system, or fixed in LunaBoard Settings |
| **Clicks & haptics** | 🟢 Works | Optional key sounds and vibration |
| **Voice typing, swipe typing, GIFs** | ⚪ Not planned yet | Use the globe key to hop to another keyboard when you need them |

## 📋 Requirements

- **Android 7.0** or later
- Designed for **tablets**; it also works on phones, where the keys are narrower and the undo/redo/paste buttons are hidden
- No permissions. LunaBoard has no internet access, and the words it learns stay on the device

## 🚀 Getting started

1. Download or build the APK and install it.
2. Open **LunaBoard** and tap **Turn on LunaBoard**, then switch it on in the system list. Android shows a standard warning for every third-party keyboard.
3. Tap **Switch to LunaBoard** and pick it.
4. Still in the app, turn on the **Languages** you type in and set the typing options and theme.

### Using it

| To | Do this |
|---|---|
| Type a number or symbol quickly | Swipe down on the key showing it in grey |
| Type an accented letter | Hold the letter, slide to the accent, lift |
| Switch language | Tap the globe key (the space bar shows the current language) |
| Switch to another keyboard app | Hold the globe key |
| Lock caps | Double-tap shift |
| Move the cursor | Drag left or right on the space bar |
| Delete faster | Hold delete |
| Undo, redo or paste | Tap the matching shortcut at the left of the suggestion bar |

## 🛠️ Building

LunaBoard is written in plain Java (no Kotlin, no Compose, no AndroidX). You need JDK 17 or later and the Android SDK.

```sh
git clone https://github.com/Focus098xdd/LunaBoard.git
cd LunaBoard
./gradlew assembleDebug    # build the APK (app/build/outputs/apk/debug)
./gradlew installDebug     # build and install on a connected device
./gradlew test             # JVM unit tests (layouts and suggestions)
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

### Source layout

Code lives under `io.github.focus098xdd.lunaboard` (`app/src/main/java/...`):

| Package | Classes |
|---|---|
| *(root)* | `LunaBoardService` (the keyboard), `MainActivity` (LunaBoard Settings) |
| `keyboard` | `KeyboardView`, `KeyboardLayouts`, `Language`, `Key`, `KeyIcons`, `KeyboardTheme` |
| `suggest` | `SuggestionBar`, `Suggestions` |
| `emoji` | `EmojiPanel`, `EmojiCatalog` |
| `settings` | `BoardPrefs` |
| `ui` | `IosSwitch` |

### Adding a language

1. Add it to `Language` (code, names, whether it has upper case and space-separated words).
2. Give it a letters layout in `KeyboardLayouts.letters`. Latin layouts are one `latin(...)` call listing the three rows and their flick symbols.
3. Optionally add `app/src/main/assets/words_<code>.txt`, one word per line, most common first, for suggestions.

It then appears in LunaBoard Settings on its own.

## 🙏 Credits

- Based on [Luna](https://github.com/Focus098xdd/Luna)
- [Inter](https://rsms.me/inter/) by Rasmus Andersson, under the SIL Open Font License (see [`licenses/Inter-OFL.txt`](licenses/Inter-OFL.txt))
- Design inspired by Apple's iPadOS keyboard. LunaBoard is not affiliated with Apple and ships no Apple assets
