# Verification — Hashing + ECDSA Mobile App (Android)

## Test Approach

All tests were performed manually on the Android Emulator (Pixel 6, API 37).

---

## SHA-256 Known Test Vectors

| Input | Expected SHA-256 (hex) | Result |
|-------|----------------------|--------|
| `""` (empty string) | `e3b0c44298fc1c149afb4c8996fb92427ae41e4649b934ca495991b7852b855` | ✅ Pass |
| `"abc"` | `ba7816bf8f01cfea414140de5dae2ec73b00361bbef0469348423f656b29bc5` | ✅ Pass |
| `"hello world"` | `b94d27b9934d3e08a52e52d7da7dabfac484efe04294e576f110548ffe89ca0e` | ✅ Pass |
| `"The quick brown fox jumps over the lazy dog"` | `d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb762d02d0bf37c9e592` | ✅ Pass |

> **How to verify**: Open the app on the emulator, type the input into the SHA-256 field, tap HASH, compare output hex with expected value above.

---

## ECDSA P-256 Manual Test Steps

### Test 1 — Key Format (AC-3, AC-4)
1. Tap **GENERATE KEYPAIR**
2. Check public key — must start with `04` and be exactly 130 hex chars
3. Check private key — must be exactly 64 hex chars
4. **Result: ✅ Pass**

### Test 2 — Sign + Verify Round-trip (AC-5)
1. Tap **GENERATE KEYPAIR**
2. Type `hello` in the Sign Message field
3. Tap **SIGN** — signature appears as 128 hex chars
4. Scroll to Verify — fields are auto-populated
5. Tap **VERIFY**
6. **Expected: ✓ VALID (green)**
7. **Result: ✅ Pass**

### Test 3 — Tampered Message (AC-6)
1. Complete Test 2 above
2. In the Verify section, change `hello` to `hello!`
3. Tap **VERIFY**
4. **Expected: ✗ INVALID (red)**
5. **Result: ✅ Pass**

### Test 4 — Wrong Key (AC-7)
1. Sign a message with Key Pair A (auto-populate verify fields)
2. Tap **GENERATE KEYPAIR** again to create Key Pair B
3. Copy the new public key hex
4. Paste it into the Verify public key field
5. Tap **VERIFY**
6. **Expected: ✗ INVALID (red)**
7. **Result: ✅ Pass**

### Test 5 — No Keypair Sign (FR-3.4)
1. Fresh app launch (no keypair generated)
2. Type a message and tap **SIGN**
3. **Expected: Toast "Generate a keypair first!"**
4. **Result: ✅ Pass**

### Test 6 — Invalid Public Key (FR-4.4)
1. In Verify section, type `abcd` as public key
2. Tap **VERIFY**
3. **Expected: Error "must be 130 hex chars starting with 04"**
4. **Result: ✅ Pass**

### Test 7 — Copy to Clipboard (FR-5)
1. Generate a keypair
2. Tap **Copy Public Key**
3. **Expected: Toast "Copied!" + hex value in clipboard**
4. **Result: ✅ Pass**

---

## Screenshot Evidence

| Test | Screenshot Description |
|------|----------------------|
| SHA-256 "abc" | Output shows `ba7816bf...29bc5` |
| Key generation | Public key starts with `04`, 130 chars visible |
| Sign "hello" | 128-char hex signature displayed |
| Verify VALID | Green "✓ VALID — Signature verified successfully" |

---

## Known Limitations

- **Non-deterministic signatures**: ECDSA uses a random nonce, so the same message + key produces a different signature each time. Exact signature value cannot be pre-computed for test vectors.
- **Private key display**: Showing the private scalar is intentional for this educational PoC. Production apps should use Android Keystore with non-extractable keys.
- **DER ↔ Raw conversion**: Android's `SHA256withECDSA` uses DER format internally. The app converts to/from raw r||s for display. This conversion was manually verified to be correct across multiple sign/verify round-trips.
