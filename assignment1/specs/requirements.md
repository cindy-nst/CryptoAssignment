# Requirements — Hashing + ECDSA Web App

## Functional Requirements

### FR-1: SHA-256 Hashing
- **FR-1.1** The user can enter any plain-text string in a text input field.
- **FR-1.2** On action (button click or real-time), the app computes the SHA-256 hash of the UTF-8-encoded input.
- **FR-1.3** The resulting digest is displayed as a **lowercase hexadecimal** string (64 characters).
- **FR-1.4** If the input is empty, the app displays the SHA-256 hash of the empty string (`e3b0c44298fc1c149afb...`).

### FR-2: ECDSA P-256 Key Generation
- **FR-2.1** The user can trigger keypair generation with a single button press.
- **FR-2.2** The app generates a fresh ECDSA keypair using the **P-256 (secp256r1)** curve.
- **FR-2.3** The public key is displayed in **uncompressed point format** encoded as hex (130 hex chars: `04 || X || Y`).
- **FR-2.4** The private key scalar is displayed as a **64-character hex** string.
- **FR-2.5** Keys persist in the UI session until a new pair is generated.

### FR-3: ECDSA Signing
- **FR-3.1** The user can enter a message to sign in a dedicated text field.
- **FR-3.2** On sign action, the app signs the **SHA-256 digest** of the UTF-8 message with the current private key.
- **FR-3.3** The signature is displayed as a **raw (r || s) hex** string (128 hex chars).
- **FR-3.4** If no keypair exists, signing is disabled with a clear prompt to generate keys first.

### FR-4: ECDSA Verification
- **FR-4.1** The user can paste or edit the public key (hex), message, and signature (hex) into verification fields.
- **FR-4.2** On verify action, the app checks the signature against the message and public key.
- **FR-4.3** A clear visual indicator shows **VALID** (green) or **INVALID** (red) result.
- **FR-4.4** Invalid hex inputs or malformed keys produce a descriptive error message, not a silent failure.

---

## Acceptance Criteria

| ID | Criterion | Pass Condition |
|----|-----------|----------------|
| AC-1 | SHA-256 known vector | `SHA256("abc")` = `ba7816bf8f01cfea414140de5dae2ec73b00361bbef0469348423f656b29bc5` (64 hex chars) |
| AC-2 | Empty string hash | `SHA256("")` = `e3b0c44298fc1c149afb4c8996fb92427ae41e4649b934ca495991b7852b855` |
| AC-3 | Key format | Generated public key starts with `04` and is exactly 130 hex chars |
| AC-4 | Signature round-trip | Sign a message, then verify with the same key → VALID |
| AC-5 | Tampered message | Sign a message, verify with a different message → INVALID |
| AC-6 | Wrong key | Sign with key A, verify with key B → INVALID |
| AC-7 | Hex output | All outputs are lowercase hex with no spaces or prefixes |
| AC-8 | No network | App runs entirely offline; no external fetch calls at runtime |
| AC-9 | Copy to clipboard | Each output field has a copy button that places the hex value in clipboard |

---

## Non-Functional Requirements

- **NFR-1** Runs as a static HTML file (no build step required) **or** via a simple local dev server.
- **NFR-2** No server-side code; all cryptography executes in the browser.
- **NFR-3** Uses only the browser-native **Web Crypto API** (`window.crypto.subtle`) — no third-party crypto libraries.
- **NFR-4** Works in latest Chrome, Firefox, and Edge.
- **NFR-5** Reproducible: opening `index.html` directly in a browser is sufficient to run the app.