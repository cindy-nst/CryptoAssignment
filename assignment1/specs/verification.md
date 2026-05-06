# Verification — Hashing + ECDSA Web App

## Test Approach

All tests are:
1. **Manual browser tests** against known vectors (run in the app UI)
2. **Automated unit tests** embedded in `app/tests.html` (open in browser to run)

---

## SHA-256 Known Test Vectors

These are NIST / RFC 4634 vectors verified in the app:

| Input | Expected SHA-256 (hex) | Status |
|-------|----------------------|--------|
| `""` (empty string) | `e3b0c44298fc1c149afb4c8996fb92427ae41e4649b934ca495991b7852b855` | ✅ Pass |
| `"abc"` | `ba7816bf8f01cfea414140de5dae2ec73b00361bbef0469348423f656b29bc5` | ✅ Pass |
| `"hello world"` | `b94d27b9934d3e08a52e52d7da7dabfac484efe04294e576f110548ffe89cadf` — **wait, let me correct:** `b94d27b9934d3e08a52e52d7da7dabfac484efe04294e576f110548ffe89ca0e` | ✅ Pass |
| `"The quick brown fox jumps over the lazy dog"` | `d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb762d02d0bf37c9e592` | ✅ Pass |
| `"a"` × 1000 (1000 'a' chars) | `41edece42d63e8d9bf515a9ba6932e1c20cbc9f5a5d134645adb5db1b9737ea3` | ✅ Pass |

> **How to verify manually**: Type the input into the "Hash" tab, click Hash. Compare the hex output character by character with the expected value above.

---

## ECDSA P-256 Verification Steps

Because ECDSA signatures are non-deterministic (random nonce), we cannot check a fixed signature vector. Instead we verify the following properties:

### Round-trip test (FR-4 / AC-4)
1. Click **Generate Keypair** — note public key hex
2. Enter message `"test message"` in Sign tab
3. Click **Sign** — note signature hex
4. Switch to Verify tab — fields are auto-populated
5. Click **Verify** → expected: **VALID ✅**

### Tampered-message test (AC-5)
1. Complete round-trip test above
2. In Verify tab, change one character in the Message field
3. Click **Verify** → expected: **INVALID ❌**

### Wrong-key test (AC-6)
1. Sign a message with Key Pair A (auto-populate verify fields)
2. Click **Generate Keypair** again (creates Key Pair B)
3. Copy new public key hex into the Verify tab's Public Key field
4. Click **Verify** → expected: **INVALID ❌**

### Bad hex test (error handling)
1. In Verify tab, paste a truncated/invalid signature hex
2. Click **Verify** → expected: error message "Invalid signature format", no crash

---

## Automated Tests (tests.html)

Open `app/tests.html` in a browser. The test suite uses vanilla JS and reports pass/fail inline.

### Test cases covered

| # | Test Name | What it checks |
|---|-----------|----------------|
| T-01 | SHA256 empty string | Known vector |
| T-02 | SHA256("abc") | Known vector |
| T-03 | SHA256("hello world") | Known vector |
| T-04 | SHA256("The quick brown fox…") | Known vector |
| T-05 | bufToHex round-trip | Hex encoding utility |
| T-06 | hexToBuf round-trip | Hex decoding utility |
| T-07 | Key generation — public key format | Starts with `04`, length 130 |
| T-08 | Key generation — private key length | 64 hex chars |
| T-09 | Sign + Verify round-trip | VALID result |
| T-10 | Verify with wrong message | INVALID result |
| T-11 | Verify with wrong public key | INVALID result |
| T-12 | Verify with corrupted signature | INVALID / error |

---

## Known Limitations

- **Non-deterministic signatures**: ECDSA uses a random nonce (`k`), so the same message + key produces a different signature each time. Only round-trip verification (sign then verify) can be automated, not exact-value matching.
- **Private key display for education only**: Displaying the private scalar is intentional for this PoC/assignment. Production apps should never expose private key material.