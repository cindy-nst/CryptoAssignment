# Technical Specification — Hashing + ECDSA Mobile App (Android)

## Platform

| Item | Details |
|------|---------|
| Platform | Android |
| Language | Java |
| Minimum SDK | API 26 (Android 8.0 Oreo) |
| Target SDK | API 37 (Android 17) |
| Emulator | Pixel 6, API 37 |
| Architecture | Single Activity (MainActivity.java) |
| Build system | Gradle with Kotlin DSL (build.gradle.kts) |

---

## Architecture

```
┌─────────────────────────────────────────────┐
│              Android App                     │
│                                             │
│  ┌──────────────┐     ┌───────────────────┐ │
│  │ activity_    │     │  MainActivity     │ │
│  │ main.xml     │────▶│  (Java)           │ │
│  │ (UI Layout)  │     │                   │ │
│  └──────────────┘     └────────┬──────────┘ │
│                                │            │
│                    ┌───────────▼──────────┐ │
│                    │  java.security.*     │ │
│                    │  (Android Keystore)  │ │
│                    └──────────────────────┘ │
└─────────────────────────────────────────────┘
```

**Single Activity** — all logic lives in `MainActivity.java`. Layout defined in `activity_main.xml`. No fragments, no ViewModels for this PoC.

---

## Technology Choices

| Layer | Choice | Rationale |
|-------|--------|-----------|
| Crypto | `java.security.*` (Android built-in) | No third-party dependencies; audited, standard JCA provider |
| Hashing | `MessageDigest.getInstance("SHA-256")` | Standard JCA, available on all Android API levels |
| Key Generation | `KeyPairGenerator` + `ECGenParameterSpec("secp256r1")` | Standard P-256 curve generation |
| Signing | `Signature.getInstance("SHA256withECDSA")` | Returns DER-encoded signature |
| UI | `ScrollView` + `LinearLayout` | Simple, single-screen scrollable layout |
| Language | Java | Assignment requirement |

---

## Cryptographic Design

### SHA-256
```java
MessageDigest digest = MessageDigest.getInstance("SHA-256");
byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
// Convert to 64-char lowercase hex string
```

### ECDSA P-256 Key Generation
```java
KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
kpg.initialize(new ECGenParameterSpec("secp256r1"));
KeyPair kp = kpg.generateKeyPair();
```
- Public key exported as uncompressed point: `04 || X || Y` (65 bytes → 130 hex chars)
  - X and Y coordinates extracted from `ECPublicKey.getW()` and zero-padded to 32 bytes each
- Private key scalar extracted from PKCS#8 DER encoding (32 bytes → 64 hex chars)

### Signing
```java
Signature sig = Signature.getInstance("SHA256withECDSA");
sig.initSign(privateKey);
sig.update(message.getBytes(StandardCharsets.UTF_8));
byte[] derSig = sig.sign(); // Android returns DER format
```
Android's `SHA256withECDSA` returns a **DER-encoded** signature. This is converted to **raw r||s format** (64 bytes) for display as 128 hex chars.

### DER → Raw r||s Conversion
```
DER structure: 30 <len> 02 <rLen> <r> 02 <sLen> <s>
Raw format:    <r padded to 32 bytes> || <s padded to 32 bytes>
```
Both r and s are right-aligned into 32-byte fields. Leading zero bytes added if high bit is set (DER positive integer encoding).

### Verification
```java
// Re-import public key from hex
ECPublicKeySpec pubSpec = new ECPublicKeySpec(point, params);
PublicKey importedKey = KeyFactory.getInstance("EC").generatePublic(pubSpec);

// Convert raw r||s back to DER before verifying
byte[] derSig = rawToDer(hexToBytes(sigHex));

Signature sig = Signature.getInstance("SHA256withECDSA");
sig.initVerify(importedKey);
sig.update(message.getBytes(StandardCharsets.UTF_8));
boolean valid = sig.verify(derSig);
```

---

## Key Flows

### Sign Flow
1. User types message → taps **SIGN**
2. `MainActivity.doSign()` called
3. Check `privateKey != null` — toast if null
4. `SHA256withECDSA.sign()` → DER bytes
5. `derToRaw()` → 64 bytes → 128 hex chars
6. Display signature, auto-populate verify fields

### Verify Flow
1. User reviews/edits pubkey, message, signature → taps **VERIFY**
2. Validate hex lengths (pubkey = 130, sig = 128)
3. Parse X,Y from pubkey hex → `ECPoint`
4. `KeyFactory.generatePublic()` → `PublicKey`
5. `rawToDer()` converts signature back to DER
6. `SHA256withECDSA.verify()` → boolean
7. Show green VALID or red INVALID

---

## Error Handling

| Scenario | Handling |
|----------|----------|
| Sign before keygen | Toast: "Generate a keypair first!" |
| Invalid pubkey length | Show INVALID: "must be 130 hex chars starting with 04" |
| Invalid signature length | Show INVALID: "must be 128 hex chars" |
| Exception during verify | Show INVALID with exception message |
| Exception during keygen | Display error in public key field |

---

## File Structure

```
app/
├── src/main/
│   ├── java/com/example/cryptokit/
│   │   └── MainActivity.java        ← All app logic
│   └── res/
│       ├── layout/
│       │   └── activity_main.xml    ← UI layout
│       └── drawable/
│           ├── input_bg.xml         ← EditText background shape
│           └── output_bg.xml        ← Output TextView background shape
├── build.gradle.kts
└── AndroidManifest.xml
```

---

## Security Notes

1. **No key persistence** — `PrivateKey` and `PublicKey` objects live only in memory for the app session; never written to disk or SharedPreferences.
2. **Extractable private key** — the private scalar is displayed as hex for educational purposes only. In production, use Android Keystore with `extractable = false`.
3. **No network calls** — the app makes zero network requests. All crypto is on-device.
4. **Standard JCA provider** — Android's built-in crypto provider is used, avoiding supply-chain risks from third-party libraries.

---

## AI Assistance Notes

This project used **Claude (Anthropic)** as the AI-assisted coding tool. Key decisions reviewed and validated manually:

- Confirmed DER → raw r||s conversion logic handles leading zero bytes correctly.
- Verified PKCS#8 scalar extraction using byte pattern matching (`0x04, 0x20`).
- Confirmed `toFixed32Bytes()` correctly handles BigInteger sign byte padding.
- Tested all acceptance criteria manually on the Android emulator.
- Reviewed `rawToDer()` for correct DER structure including `ensurePositive()`.
