package com.example.cryptokit;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    // State
    private PrivateKey privateKey;
    private PublicKey publicKey;

    // UI
    private EditText etHashInput, etSignInput, etVerifyPubKey, etVerifyMessage, etVerifySig;
    private TextView tvHashOutput, tvPublicKey, tvPrivateKey, tvSignOutput, tvVerifyResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        etHashInput     = findViewById(R.id.etHashInput);
        etSignInput     = findViewById(R.id.etSignInput);
        etVerifyPubKey  = findViewById(R.id.etVerifyPubKey);
        etVerifyMessage = findViewById(R.id.etVerifyMessage);
        etVerifySig     = findViewById(R.id.etVerifySig);
        tvHashOutput    = findViewById(R.id.tvHashOutput);
        tvPublicKey     = findViewById(R.id.tvPublicKey);
        tvPrivateKey    = findViewById(R.id.tvPrivateKey);
        tvSignOutput    = findViewById(R.id.tvSignOutput);
        tvVerifyResult  = findViewById(R.id.tvVerifyResult);

        // Button listeners
        findViewById(R.id.btnHash).setOnClickListener(v -> doHash());
        findViewById(R.id.btnGenKey).setOnClickListener(v -> doGenKey());
        findViewById(R.id.btnSign).setOnClickListener(v -> doSign());
        findViewById(R.id.btnVerify).setOnClickListener(v -> doVerify());
        findViewById(R.id.btnCopyHash).setOnClickListener(v ->
                copyToClipboard(tvHashOutput.getText().toString()));
        findViewById(R.id.btnCopyPubKey).setOnClickListener(v ->
                copyToClipboard(tvPublicKey.getText().toString()));
        findViewById(R.id.btnCopyPrivKey).setOnClickListener(v ->
                copyToClipboard(tvPrivateKey.getText().toString()));
        findViewById(R.id.btnCopySign).setOnClickListener(v ->
                copyToClipboard(tvSignOutput.getText().toString()));
    }

    // ── SHA-256 ──────────────────────────────────────────────────────────────
    private void doHash() {
        try {
            String input = etHashInput.getText().toString();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            tvHashOutput.setText(bytesToHex(hash));
        } catch (Exception e) {
            tvHashOutput.setText("Error: " + e.getMessage());
        }
    }

    // ── KEY GENERATION ───────────────────────────────────────────────────────
    private void doGenKey() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
            kpg.initialize(new ECGenParameterSpec("secp256r1"));
            KeyPair kp = kpg.generateKeyPair();
            privateKey = kp.getPrivate();
            publicKey  = kp.getPublic();

            // Public key: uncompressed point 04||X||Y (65 bytes → 130 hex chars)
            ECPublicKey ecPub = (ECPublicKey) publicKey;
            ECPoint point = ecPub.getW();
            byte[] x = toFixed32Bytes(point.getAffineX().toByteArray());
            byte[] y = toFixed32Bytes(point.getAffineY().toByteArray());
            byte[] uncompressed = new byte[65];
            uncompressed[0] = 0x04;
            System.arraycopy(x, 0, uncompressed, 1, 32);
            System.arraycopy(y, 0, uncompressed, 33, 32);
            tvPublicKey.setText(bytesToHex(uncompressed));

            // Private key: raw 32-byte scalar from PKCS#8 encoding
            byte[] pkcs8 = privateKey.getEncoded();
            byte[] scalar = extractPrivateScalar(pkcs8);
            tvPrivateKey.setText(bytesToHex(scalar));

        } catch (Exception e) {
            tvPublicKey.setText("Error: " + e.getMessage());
        }
    }

    // ── SIGN ─────────────────────────────────────────────────────────────────
    private void doSign() {
        if (privateKey == null) {
            Toast.makeText(this, "Generate a keypair first!", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String message = etSignInput.getText().toString();

            // Sign with SHA256withECDSA (returns DER format)
            Signature sig = Signature.getInstance("SHA256withECDSA");
            sig.initSign(privateKey);
            sig.update(message.getBytes(StandardCharsets.UTF_8));
            byte[] derSig = sig.sign();

            // Convert DER → raw r||s (64 bytes → 128 hex chars)
            byte[] rawSig = derToRaw(derSig);
            String sigHex = bytesToHex(rawSig);

            tvSignOutput.setText(sigHex);

            // Auto-fill verify fields
            etVerifyPubKey.setText(tvPublicKey.getText().toString());
            etVerifyMessage.setText(message);
            etVerifySig.setText(sigHex);

        } catch (Exception e) {
            tvSignOutput.setText("Error: " + e.getMessage());
        }
    }

    // ── VERIFY ───────────────────────────────────────────────────────────────
    private void doVerify() {
        String pubHex = etVerifyPubKey.getText().toString().trim().toLowerCase();
        String message = etVerifyMessage.getText().toString();
        String sigHex  = etVerifySig.getText().toString().trim().toLowerCase();

        // Validate inputs
        if (pubHex.length() != 130 || !pubHex.startsWith("04")) {
            showResult(false, "Invalid public key — must be 130 hex chars starting with 04");
            return;
        }
        if (sigHex.length() != 128) {
            showResult(false, "Invalid signature — must be 128 hex chars");
            return;
        }

        try {
            // Re-import public key from hex
            byte[] pubBytes = hexToBytes(pubHex);
            BigInteger x = new BigInteger(1, Arrays.copyOfRange(pubBytes, 1, 33));
            BigInteger y = new BigInteger(1, Arrays.copyOfRange(pubBytes, 33, 65));
            ECPoint point = new ECPoint(x, y);

            // Get P-256 params from current public key or generate fresh
            ECParameterSpec params = getP256Params();
            ECPublicKeySpec pubSpec = new ECPublicKeySpec(point, params);
            KeyFactory kf = KeyFactory.getInstance("EC");
            PublicKey importedKey = kf.generatePublic(pubSpec);

            // Convert raw r||s → DER for Android Signature API
            byte[] rawSig = hexToBytes(sigHex);
            byte[] derSig = rawToDer(rawSig);

            // Verify
            Signature sig = Signature.getInstance("SHA256withECDSA");
            sig.initVerify(importedKey);
            sig.update(message.getBytes(StandardCharsets.UTF_8));
            boolean valid = sig.verify(derSig);

            showResult(valid, valid
                    ? "Signature verified successfully"
                    : "Signature does not match");

        } catch (Exception e) {
            showResult(false, "Error: " + e.getMessage());
        }
    }

    // ── UI Helpers ───────────────────────────────────────────────────────────
    private void showResult(boolean valid, String msg) {
        tvVerifyResult.setVisibility(View.VISIBLE);
        if (valid) {
            tvVerifyResult.setText("✓ VALID\n" + msg);
            tvVerifyResult.setTextColor(0xFF00E676);
            tvVerifyResult.setBackgroundColor(0x1400E676);
        } else {
            tvVerifyResult.setText("✗ INVALID\n" + msg);
            tvVerifyResult.setTextColor(0xFFFF1744);
            tvVerifyResult.setBackgroundColor(0x14FF1744);
        }
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CryptoKit", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    // ── Crypto Helpers ───────────────────────────────────────────────────────
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2)
            out[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        return out;
    }

    // Ensure exactly 32 bytes (trim leading zero byte or left-pad)
    private static byte[] toFixed32Bytes(byte[] input) {
        byte[] out = new byte[32];
        if (input.length >= 32) {
            System.arraycopy(input, input.length - 32, out, 0, 32);
        } else {
            System.arraycopy(input, 0, out, 32 - input.length, input.length);
        }
        return out;
    }

    // Extract raw 32-byte private scalar from PKCS#8 DER encoding
    private static byte[] extractPrivateScalar(byte[] pkcs8) {
        for (int i = pkcs8.length - 32; i >= 2; i--) {
            if (pkcs8[i - 2] == 0x04 && pkcs8[i - 1] == 32) {
                return Arrays.copyOfRange(pkcs8, i, i + 32);
            }
        }
        // Fallback: last 32 bytes
        return Arrays.copyOfRange(pkcs8, pkcs8.length - 32, pkcs8.length);
    }

    // DER signature → raw r||s (64 bytes)
    private static byte[] derToRaw(byte[] der) {
        int rLen = der[3] & 0xFF;
        byte[] r = Arrays.copyOfRange(der, 4, 4 + rLen);
        int sOffset = 4 + rLen + 2;
        int sLen = der[4 + rLen + 1] & 0xFF;
        byte[] s = Arrays.copyOfRange(der, sOffset, sOffset + sLen);
        byte[] raw = new byte[64];
        // Right-align r and s into 32 bytes each
        int rStart = Math.max(0, r.length - 32);
        int rDest  = Math.max(0, 32 - r.length);
        System.arraycopy(r, rStart, raw, rDest, r.length - rStart);
        int sStart = Math.max(0, s.length - 32);
        int sDest  = 32 + Math.max(0, 32 - s.length);
        System.arraycopy(s, sStart, raw, sDest, s.length - sStart);
        return raw;
    }

    // Raw r||s (64 bytes) → DER signature
    private static byte[] rawToDer(byte[] raw) {
        byte[] r = ensurePositive(Arrays.copyOfRange(raw, 0, 32));
        byte[] s = ensurePositive(Arrays.copyOfRange(raw, 32, 64));
        int totalLen = 2 + r.length + 2 + s.length;
        byte[] der = new byte[2 + totalLen];
        der[0] = 0x30;
        der[1] = (byte) totalLen;
        der[2] = 0x02;
        der[3] = (byte) r.length;
        System.arraycopy(r, 0, der, 4, r.length);
        der[4 + r.length] = 0x02;
        der[5 + r.length] = (byte) s.length;
        System.arraycopy(s, 0, der, 6 + r.length, s.length);
        return der;
    }

    // Prepend 0x00 if high bit is set (keeps integer positive in DER)
    private static byte[] ensurePositive(byte[] b) {
        if ((b[0] & 0x80) != 0) {
            byte[] out = new byte[b.length + 1];
            System.arraycopy(b, 0, out, 1, b.length);
            return out;
        }
        return b;
    }

    // Get P-256 ECParameterSpec
    private ECParameterSpec getP256Params() throws Exception {
        if (publicKey != null) {
            return ((ECPublicKey) publicKey).getParams();
        }
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        return ((ECPublicKey) kpg.generateKeyPair().getPublic()).getParams();
    }
}