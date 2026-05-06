# Technical Specification — Hashing + ECDSA Web App

## Architecture

```
┌─────────────────────────────────────────────┐
│               Browser (static page)          │
│                                             │
│  ┌──────────────┐     ┌───────────────────┐ │
│  │   UI Layer   │────▶│  Crypto Module    │ │
│  │  (HTML/CSS)  │     │ (Web Crypto API)  │ │
│  └──────────────┘     └───────────────────┘ │
│         │                      │            │
│         ▼                      ▼            │
│  ┌──────────────┐     ┌───────────────────┐ │
│  │ Event Handlers│    │  Hex Utilities    │ │
│  │  (vanilla JS) │    │ (encode/decode)   │ │
│  └──────────────┘     └───────────────────┘ │
└─────────────────────────────────────────────┘
```

**Single-file static app** — `app/index.html` contains all HTML, CSS, and JavaScript inline. No build step, no bundler, no dependencies beyond the browser itself.

---

## Technology Choices

| Layer | Choice | Rationale |
|-------|--------|-----------|
| Crypto | `window.crypto.subtle` (Web Crypto API) | Browser-native, audited, constant-time primitives; no supply-chain risk |
| Language | Vanilla JavaScript (ES2022) | Zero dependencies; async/await for SubtleCrypto |
| UI | HTML5 + CSS custom properties | No framework overhead for a focused PoC |
| Encoding | Custom `bufToHex` / `hexToBuf` helpers | Avoids third-party encoding libs |

---

## Cryptographic Design

### SHA-256
```
digest = SubtleCrypto.digest("SHA-256", TextEncoder("utf-8").encode(input))
output = bufToHex(digest)   // 64 lowercase hex chars
```

### ECDSA P-256 Key Generation
```
[privateKey, publicKey] = SubtleCrypto.generateKey(
  { name: "ECDSA", namedCurve: "P-256" },
  extractable: true,
  usages: ["sign", "verify"]
)
```
- Private key exported as `"pkcs8"`, then the 32-byte scalar is extracted from bytes [36..68] of the DER wrapper.
- Public key exported as `"raw"` (65 bytes: `04 || X || Y`), displayed as 130-char hex.

### Signing
```
sigDER = SubtleCrypto.sign(
  { name: "ECDSA", hash: "SHA-256" },
  privateKey,
  TextEncoder("utf-8").encode(message)
)
```
The Web Crypto API returns the signature in **IEEE P1363 raw format** (r || s, 64 bytes). Displayed as 128-char hex.

### Verification
```
valid = SubtleCrypto.verify(
  { name: "ECDSA", hash: "SHA-256" },
  importedPublicKey,
  hexToBuf(signatureHex),
  TextEncoder("utf-8").encode(message)
)
```
Public key is re-imported from the raw hex before each verification, enabling cross-session and copy-paste verification.

---

## Key Flows

### Sign Flow
1. User enters message → clicks **Sign**
2. JS reads current in-memory `CryptoKey` (private)
3. `crypto.subtle.sign(...)` returns 64-byte ArrayBuffer
4. Convert to hex → display in Signature field
5. Auto-populate Verify panel with current pubkey + message + signature

### Verify Flow
1. User pastes/edits pubkey hex, message, signature hex → clicks **Verify**
2. Validate hex lengths (pubkey = 130 chars starting with `04`; sig = 128 chars)
3. `crypto.subtle.importKey("raw", pubkeyBytes, ...)` 
4. `crypto.subtle.verify(...)` → boolean
5. Display VALID (green) / INVALID (red) badge

---

## Error Handling

| Scenario | Handling |
|----------|----------|
| Sign before keygen | Sign button disabled; tooltip: "Generate a keypair first" |
| Invalid pubkey hex on verify | Catch import error → show "Invalid public key format" |
| Invalid signature hex (wrong length / non-hex) | Pre-validate length & charset before SubtleCrypto call |
| SubtleCrypto unavailable | Show banner: "Web Crypto API not available — use HTTPS or a modern browser" |
| Empty message signing | Allowed — signs the empty string's digest |

All errors surface as inline UI messages; no `alert()` or `console.error` for user-facing failures.

---

## Security Notes

1. **No key persistence** — private key `CryptoKey` objects live only in JS memory for the page session; they are never serialized to `localStorage`, `sessionStorage`, or any network endpoint.
2. **Extractable keys** — keys are marked `extractable: true` solely to display the private scalar as hex for educational purposes. In production, set `extractable: false`.
3. **Web Crypto is constant-time** — the browser's native implementation avoids timing side-channels unlike pure-JS implementations.
4. **No external resources** — the page has no CDN scripts, no analytics, no fonts loaded from the network.
5. **Content-Security-Policy note** — if served over HTTP, add `Content-Security-Policy: default-src 'none'; script-src 'self' 'unsafe-inline'` for additional XSS protection.

---

## AI Assistance Notes

This project used **Claude** as the AI-assisted coding tool. Key decisions reviewed and validated manually:

- Confirmed `"raw"` export format produces uncompressed `04||X||Y` point (65 bytes).
- Verified PKCS#8 offset (36 bytes) to extract the raw private scalar from the DER wrapper.
- Reviewed all hex helper functions for off-by-one and endianness correctness.
- Confirmed Web Crypto `ECDSA` uses `SHA-256` hash internally when `hash: "SHA-256"` is passed — no double-hashing needed.
- All known-vector tests were run manually against NIST and RFC test vectors.