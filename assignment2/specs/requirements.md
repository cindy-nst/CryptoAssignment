# Requirements — Hashing + ECDSA Mobile App (Android)

## Functional Requirements

### FR-1: SHA-256 Hashing
- **FR-1.1** The user can enter any plain-text string in a text input field.
- **FR-1.2** On button press, the app computes the SHA-256 hash of the UTF-8-encoded input.
- **FR-1.3** The resulting digest is displayed as a **lowercase hexadecimal** string (64 characters).
- **FR-1.4** If the input is empty, the app displays the SHA-256 hash of the empty string.

### FR-2: ECDSA P-256 Key Generation
- **FR-2.1** The user can trigger keypair generation with a single button press.
- **FR-2.2** The app generates a fresh ECDSA keypair using the **P-256 (secp256r1)** curve.
- **FR-2.3** The public key is displayed in **uncompressed point format** as hex (130 hex chars: `04 || X || Y`).
- **FR-2.4** The private key scalar is displayed as a **64-character hex** string.
- **FR-2.5** Keys persist in memory for the current app session.

### FR-3: ECDSA Signing
- **FR-3.1** The user can enter a message to sign in a dedicated text field.
- **FR-3.2** On sign action, the app signs the **SHA-256 digest** of the UTF-8 message with the current private key.
- **FR-3.3** The signature is displayed as a **raw (r || s) hex** string (128 hex chars).
- **FR-3.4** If no keypair exists, a toast message prompts the user to generate keys first.
- **FR-3.5** After signing, the verify fields are auto-populated with the current public key, message, and signature.

### FR-4: ECDSA Verification
- **FR-4.1** The user can paste or edit the public key (hex), message, and signature (hex) in the verify section.
- **FR-4.2** On verify action, the app checks the signature against the message and public key.
- **FR-4.3** A clear visual indicator shows **✓ VALID** (green) or **✗ INVALID** (red).
- **FR-4.4** Invalid hex inputs or malformed keys show a descriptive error message.

### FR-5: Copy to Clipboard
- **FR-5.1** Each output field (hash, public key, private key, signature) has a dedicated Copy button.
- **FR-5.2** Tapping Copy places the hex value in the device clipboard and shows a toast confirmation.

---

## Acceptance Criteria

| ID | Criterion | Pass Condition |
|----|-----------|----------------|
| AC-1 | SHA-256 known vector | `SHA256("abc")` = `ba7816bf8f01cfea414140de5dae2ec73b00361bbef0469348423f656b29bc5` |
| AC-2 | Empty string hash | `SHA256("")` = `e3b0c44298fc1c149afb4c8996fb92427ae41e4649b934ca495991b7852b855` |
| AC-3 | Key format | Generated public key starts with `04` and is exactly 130 hex chars |
| AC-4 | Private key format | Private key is exactly 64 hex chars |
| AC-5 | Signature round-trip | Sign a message → verify with same key → VALID |
| AC-6 | Tampered message | Sign a message → verify with different message → INVALID |
| AC-7 | Wrong key | Sign with key A → verify with key B → INVALID |
| AC-8 | Auto-populate | After signing, verify fields are auto-filled |
| AC-9 | Copy to clipboard | Copy button places hex value in clipboard with toast confirmation |
| AC-10 | No network | App runs entirely offline with no network calls |

---

## Non-Functional Requirements

- **NFR-1** Runs on Android Emulator (Pixel 6, API 37 / Android 17).
- **NFR-2** Minimum SDK: API 26 (Android 8.0).
- **NFR-3** Uses only Android's built-in `java.security` package — no third-party crypto libraries.
- **NFR-4** All cryptography executes on-device with no network dependency.
- **NFR-5** Single Activity architecture for simplicity and maintainability.
- **NFR-6** App language: Java.
