package com.webtoapp.clone;

import android.content.Context;
import android.util.Base64;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.X509EncodedKeySpec;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public final class RemoteActivationClient {

    private static final int NONCE_BYTES = 16;
    private static final int AES_GCM_IV_BYTES = 12;
    private static final int AES_GCM_TAG_BYTES = 16;
    private static final int AES_KEY_BYTES = 32;
    private static final int FINGERPRINT_HEX_LENGTH = 64;

    private RemoteActivationClient() {
    }

    public static final class Result {
        public final boolean ok;
        public final boolean offline;
        public final String message;
        public final String url;

        Result(boolean ok, boolean offline, String message, String url) {
            this.ok = ok;
            this.offline = offline;
            this.message = message == null ? "" : message;
            this.url = url == null ? "" : url;
        }

        static Result success(String url) {
            return new Result(true, false, "", url);
        }

        static Result rejected(String message) {
            return new Result(false, false, message, "");
        }

        static Result unreachable() {
            return new Result(false, true, "", "");
        }
    }

    public static Result verify(ActivationGuard.Remote remote, String code, Context context) {
        if (remote == null || !remote.enabled) return Result.rejected("");
        String url = remote.verifyUrl == null ? "" : remote.verifyUrl.trim();
        if (url.isEmpty()) return Result.rejected("");
        if (!url.toLowerCase(Locale.ROOT).startsWith("https://")) return Result.rejected("");

        PublicKey publicKey = parsePublicKey(remote.publicKeyBase64);
        if (publicKey == null) return Result.rejected("");

        if (remote.encryptUrl && decodeAesKey(remote.aesKeyBase64) == null) {
            return Result.rejected("");
        }

        String pinnedFingerprint = null;
        if (ActivationGuard.REMOTE_TRUST_PINNED.equalsIgnoreCase(remote.trustMode)) {
            pinnedFingerprint = resolveFingerprint(remote.pinnedCertificate);
            String host = hostOf(url);
            if (pinnedFingerprint == null || host == null) return Result.rejected("");
            if (remote.pinnedCertHost == null || remote.pinnedCertHost.isEmpty()
                    || !remote.pinnedCertHost.equalsIgnoreCase(host)) {
                return Result.rejected("");
            }
        }

        String nonce = generateNonce();
        long timestamp = System.currentTimeMillis();
        String body = buildRequestBody(remote, code, context, nonce, timestamp);

        String raw;
        try {
            raw = executeRequest(url, body, remote.timeoutMs, pinnedFingerprint);
        } catch (Exception e) {
            return Result.unreachable();
        }
        if (raw == null) return Result.unreachable();

        JSONObject response;
        try {
            response = new JSONObject(raw);
        } catch (Exception e) {
            return Result.rejected("");
        }

        boolean ok = response.optBoolean("ok", false);
        long expiresAt = response.optLong("expiresAt", 0L);
        int remainingUses = response.optInt("remainingUses", -1);
        String responseNonce = response.optString("nonce", "");
        String signature = response.optString("sig", "");
        String deliveredUrl = response.optString("url", "");
        String message = response.optString("message", "");

        String canonical = canonicalPayload(
                ok, expiresAt, remainingUses, responseNonce, remote.deliverUrl, deliveredUrl);
        if (!verifySignature(publicKey, canonical, responseNonce, nonce, signature)) {
            return Result.rejected("");
        }

        if (!ok) return Result.rejected(message);
        if (expiresAt > 0 && expiresAt <= System.currentTimeMillis()) {
            return Result.rejected(message);
        }

        if (!remote.deliverUrl) return Result.success("");
        if (remote.encryptUrl) {
            String plaintext = decryptUrl(deliveredUrl, remote.aesKeyBase64);
            return plaintext == null ? Result.rejected("") : Result.success(plaintext);
        }
        return Result.success(deliveredUrl);
    }

    static String buildRequestBody(
            ActivationGuard.Remote remote,
            String code,
            Context context,
            String nonce,
            long timestamp
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append('{')
                .append("\"code\":").append(JSONObject.quote(code == null ? "" : code))
                .append(",\"deviceId\":").append(JSONObject.quote(ActivationGuard.deviceId(context)))
                .append(",\"packageName\":").append(JSONObject.quote(context.getPackageName()))
                .append(",\"nonce\":").append(JSONObject.quote(nonce))
                .append(",\"ts\":").append(timestamp)
                .append(",\"deviceBound\":").append(remote.deviceBound)
                .append('}');
        return builder.toString();
    }

    static String canonicalPayload(
            boolean ok,
            long expiresAt,
            int remainingUses,
            String nonce,
            boolean includeUrl,
            String url
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append('{')
                .append("\"ok\":").append(ok)
                .append(",\"expiresAt\":").append(expiresAt)
                .append(",\"remainingUses\":").append(remainingUses)
                .append(",\"nonce\":").append(JSONObject.quote(nonce == null ? "" : nonce));
        if (includeUrl) {
            builder.append(",\"url\":").append(JSONObject.quote(url == null ? "" : url));
        }
        builder.append('}');
        return builder.toString();
    }

    static boolean verifySignature(
            PublicKey publicKey,
            String canonicalPayload,
            String responseNonce,
            String expectedNonce,
            String signatureBase64
    ) {
        if (publicKey == null || canonicalPayload == null) return false;
        if (signatureBase64 == null || signatureBase64.isEmpty()) return false;
        if (responseNonce == null || !responseNonce.equals(expectedNonce)) return false;
        try {
            Signature verifier = Signature.getInstance("SHA256withECDSA");
            verifier.initVerify(publicKey);
            verifier.update(canonicalPayload.getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.decode(signatureBase64, Base64.DEFAULT));
        } catch (Exception e) {
            return false;
        }
    }

    static PublicKey parsePublicKey(String base64) {
        if (base64 == null) return null;
        String trimmed = base64.trim();
        if (trimmed.isEmpty()) return null;
        try {
            String cleaned = trimmed
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.decode(cleaned, Base64.DEFAULT);
            return KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception e) {
            return null;
        }
    }

    static String decryptUrl(String encryptedBase64, String aesKeyBase64) {
        if (encryptedBase64 == null || encryptedBase64.isEmpty()) return null;
        byte[] key = decodeAesKey(aesKeyBase64);
        if (key == null) return null;
        try {
            byte[] combined = Base64.decode(encryptedBase64, Base64.DEFAULT);
            if (combined.length < AES_GCM_IV_BYTES + AES_GCM_TAG_BYTES) return null;
            byte[] iv = new byte[AES_GCM_IV_BYTES];
            System.arraycopy(combined, 0, iv, 0, AES_GCM_IV_BYTES);
            byte[] ciphertext = new byte[combined.length - AES_GCM_IV_BYTES];
            System.arraycopy(combined, AES_GCM_IV_BYTES, ciphertext, 0, ciphertext.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(AES_GCM_TAG_BYTES * 8, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    static byte[] decodeAesKey(String aesKeyBase64) {
        if (aesKeyBase64 == null || aesKeyBase64.trim().isEmpty()) return null;
        try {
            byte[] key = Base64.decode(aesKeyBase64.trim(), Base64.DEFAULT);
            return key.length == AES_KEY_BYTES ? key : null;
        } catch (Exception e) {
            return null;
        }
    }

    static String resolveFingerprint(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        String trimmed = raw.trim();
        if (trimmed.contains("BEGIN CERTIFICATE")) return fingerprintOfPem(trimmed);
        return normalizeFingerprint(trimmed);
    }

    static String fingerprintOfPem(String pem) {
        try {
            String cleaned = pem
                    .replace("-----BEGIN CERTIFICATE-----", "")
                    .replace("-----END CERTIFICATE-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.decode(cleaned, Base64.DEFAULT);
            X509Certificate certificate = (X509Certificate) CertificateFactory
                    .getInstance("X.509")
                    .generateCertificate(new java.io.ByteArrayInputStream(der));
            return sha256Hex(certificate.getEncoded());
        } catch (Exception e) {
            return null;
        }
    }

    static String normalizeFingerprint(String raw) {
        String cleaned = raw.trim();
        if (cleaned.toLowerCase(Locale.ROOT).startsWith("sha256 fingerprint=")) {
            cleaned = cleaned.substring(cleaned.indexOf('=') + 1).trim();
        }
        if (cleaned.toLowerCase(Locale.ROOT).startsWith("sha256//")) {
            cleaned = cleaned.substring("sha256//".length()).trim();
        }
        cleaned = cleaned.replace(":", "").replace(" ", "")
                .replace("\n", "").replace("\r", "").replace("\t", "")
                .toUpperCase(Locale.ROOT);
        if (cleaned.length() != FINGERPRINT_HEX_LENGTH) return null;
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F'))) return null;
        }
        return cleaned;
    }

    static String sha256Hex(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte b : digest) builder.append(String.format(Locale.ROOT, "%02X", b));
            return builder.toString();
        } catch (Exception e) {
            return "";
        }
    }

    static String hostOf(String url) {
        try {
            String host = new URL(url).getHost();
            return host == null || host.isEmpty() ? null : host;
        } catch (Exception e) {
            return null;
        }
    }

    private static String generateNonce() {
        byte[] bytes = new byte[NONCE_BYTES];
        new SecureRandom().nextBytes(bytes);
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private static String executeRequest(
            String url,
            String body,
            int timeoutMs,
            String pinnedFingerprint
    ) throws Exception {
        int timeout = Math.max(3000, timeoutMs);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            if (pinnedFingerprint != null && connection instanceof HttpsURLConnection) {
                SSLContext sslContext = SSLContext.getInstance("TLS");
                TrustManager[] trustManagers = {new PinnedTrustManager(pinnedFingerprint)};
                sslContext.init(null, trustManagers, new SecureRandom());
                ((HttpsURLConnection) connection).setSSLSocketFactory(sslContext.getSocketFactory());
            }
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            OutputStream output = connection.getOutputStream();
            output.write(body.getBytes(StandardCharsets.UTF_8));
            output.close();

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) return null;

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            String line = reader.readLine();
            while (line != null) {
                builder.append(line);
                line = reader.readLine();
            }
            reader.close();
            return builder.toString();
        } finally {
            connection.disconnect();
        }
    }

    static final class PinnedTrustManager implements X509TrustManager {

        private final String expectedFingerprint;

        PinnedTrustManager(String expectedFingerprint) {
            this.expectedFingerprint = expectedFingerprint;
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType)
                throws CertificateException {
            throw new CertificateException("Client certificate authentication is not supported");
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType)
                throws CertificateException {
            if (chain == null || chain.length == 0) {
                throw new CertificateException("Empty server certificate chain");
            }
            X509Certificate leaf = chain[0];
            leaf.checkValidity();
            String actual = sha256Hex(leaf.getEncoded());
            if (!actual.equalsIgnoreCase(expectedFingerprint)) {
                throw new CertificateException("Server certificate fingerprint mismatch");
            }
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
