# CryptoKit — SHA-256 & ECDSA P-256 Web App

A local, static web application demonstrating SHA-256 hashing and ECDSA P-256 key generation, signing, and verification. All cryptography runs in the browser via the Web Crypto API — no server, no dependencies.

---

## Quick Start

### Option 1 — Open directly in browser (simplest)

```bash
open app/index.html       # macOS
xdg-open app/index.html   # Linux
start app/index.html      # Windows
```

Or just drag `app/index.html` into any modern browser window.

> **Note**: The Web Crypto API requires either a `file://` context, `localhost`, or HTTPS. Direct file opening works in Chrome and Edge. Firefox may require `localhost`.

### Option 2 — Local HTTP server (recommended for Firefox)

**Python 3:**
```bash
cd app
python3 -m http.server 8080
# Open http://localhost:8080
```

**Node.js (npx):**
```bash
cd app
npx serve .
# Open the URL shown in terminal
```

**VS Code Live Server**: Right-click `index.html` → Open with Live Server.

---

## Running Tests

```bash
open app/tests.html       # macOS
xdg-open app/tests.html   # Linux
```

Or serve over localhost (same as above) and navigate to `/tests.html`.

All 16 tests should show **PASS** in green.

---

## Project Structure

```
.
├── README.md
├── specs/
│   ├── requirements.md     ← Functional requirements + acceptance criteria
│   ├── tech-spec.md        ← Architecture, crypto design, security notes
│   └── verification.md     ← Test vectors, manual test steps
└── app/
    ├── index.html          ← Main application (single-file, no build step)
    └── tests.html          ← Automated test suite (open in browser)
```

---

## Dependencies

| Dependency | Version | Source |
|-----------|---------|--------|
| Web Crypto API | Browser-native | `window.crypto.subtle` |
| Google Fonts (Syne, Space Mono) | CDN | Optional — app degrades gracefully offline |

**Runtime**: No npm packages, no bundler, no build step.

---

## Features

| Feature | Details |
|---------|---------|
| SHA-256 hashing | Real-time, UTF-8 input, lowercase hex output |
| ECDSA key generation | P-256 curve, uncompressed public key (04\|\|X\|\|Y hex) |
| ECDSA signing | SHA-256 message digest, raw r\|\|s P1363 signature hex |
| ECDSA verification | Import pubkey from hex, clear VALID/INVALID feedback |
| Copy to clipboard | One-click copy on every output field |
| Auto-populate verify | "Send to Verify Tab" button after signing |

---

## Browser Compatibility

| Browser | Minimum Version |
|---------|----------------|
| Chrome | 60+ |
| Firefox | 75+ |
| Edge | 79+ |
| Safari | 11+ |

---

## AI Tool Used

**Claude (Anthropic)** was used as the AI-assisted coding tool. Key contributions reviewed and validated manually:

- PKCS#8 byte offset (36) for extracting the raw P-256 private scalar
- P1363 vs DER signature format clarification (Web Crypto returns P1363 raw)
- CSS animations and layout
- Test vector correctness confirmed against NIST/RFC references

See `specs/tech-spec.md` for full details on design decisions.