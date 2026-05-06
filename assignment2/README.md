# CryptoKit — Android Mobile App (Assignment 2)

A local Android mobile application demonstrating SHA-256 hashing and ECDSA P-256 key generation, signing, and verification. All cryptography runs on-device using Android's built-in `java.security` package — no third-party libraries, no network calls.

---

## Requirements

| Tool | Version |
|------|---------|
| Android Studio | Panda 4 (2025.3.4) or later |
| JDK | 17 (bundled with Android Studio) |
| Android Emulator | Pixel 6, API 37 (Android 17) |
| Minimum Android SDK | API 26 (Android 8.0) |

---

## Setup & Run Steps

### Step 1 — Clone / Open Project
Open Android Studio and select **Open**, then navigate to the `CryptoKit` project folder.

### Step 2 — Wait for Gradle Sync
Android Studio will automatically sync Gradle dependencies. Wait for the progress bar at the bottom to complete.

### Step 3 — Start the Emulator
1. Go to **Tools → Device Manager**
2. Click **▶ Play** next to **Pixel 6 (API 37)**
3. Wait for the Android home screen to appear

### Step 4 — Run the App
Click the **green ▶ Run button** at the top of Android Studio (or press **Ctrl+R**).

The app will build, install, and launch on the emulator automatically.

---

## How to Use the App

### SHA-256 Hashing
1. Tap the input field under **SHA-256 HASH**
2. Type any text
3. Tap **HASH**
4. The 64-character hex digest appears below

### Key Generation
1. Tap **GENERATE KEYPAIR**
2. Public key (130 hex chars, starts with `04`) and private key (64 hex chars) appear
3. Use **Copy Public Key / Copy Private Key** to copy to clipboard

### Sign a Message
1. Generate a keypair first
2. Type a message under **SIGN MESSAGE**
3. Tap **SIGN**
4. The 128-char hex signature (raw r||s format) appears
5. The Verify fields are auto-populated

### Verify a Signature
1. Review/edit the public key, message, and signature in the **VERIFY SIGNATURE** section
2. Tap **VERIFY**
3. Result shows **✓ VALID** (green) or **✗ INVALID** (red)

---

## Project Structure

```
CryptoKit/
├── README.md
├── specs/
│   ├── requirements.md     ← Functional requirements + acceptance criteria
│   ├── tech-spec.md        ← Architecture, crypto design, security notes
│   └── verification.md     ← Test vectors, manual test steps, evidence
└── app/
    └── src/main/
        ├── java/com/example/cryptokit/
        │   └── MainActivity.java    ← All app logic (Java)
        └── res/
            ├── layout/
            │   └── activity_main.xml
            └── drawable/
                ├── input_bg.xml
                └── output_bg.xml
```

---

## Dependencies

| Dependency | Source |
|-----------|--------|
| `java.security.*` | Android built-in (JCA) |
| `androidx.appcompat` | AndroidX (bundled) |

No third-party crypto libraries used.

---

## AI Tool Used

**Claude (Anthropic)** was used as the AI-assisted coding tool for this assignment. All generated code was reviewed, tested, and validated manually on the Android emulator.
