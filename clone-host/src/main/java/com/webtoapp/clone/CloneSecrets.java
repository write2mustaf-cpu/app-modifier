package com.webtoapp.clone;

import android.content.Context;
import android.util.Base64;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class CloneSecrets {

    private static final String KDF = "PBKDF2WithHmacSHA1";
    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private static volatile SecretKey activeKey;

    private CloneSecrets() {
    }

    public static void setActiveKey(SecretKey key) {
        activeKey = key;
    }

    public static SecretKey activeKey() {
        return activeKey;
    }

    public static SecretKey unwrapDataKey(String code, String saltBase64, int iterations,
                                          java.util.List<String> wrappedKeys) {
        if (wrappedKeys == null || wrappedKeys.isEmpty()) return null;
        SecretKey codeKey = derive(code, saltBase64, iterations);
        if (codeKey == null) return null;
        for (String wrapped : wrappedKeys) {
            String encoded = decryptString(codeKey, wrapped);
            if (encoded == null) continue;
            try {
                byte[] raw = Base64.decode(encoded, Base64.NO_WRAP);
                if (raw.length != 32) continue;
                return new SecretKeySpec(raw, "AES");
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public static SecretKey derive(String code, String saltBase64, int iterations) {
        if (code == null || code.trim().isEmpty() || saltBase64 == null || saltBase64.isEmpty()) {
            return null;
        }
        try {
            byte[] salt = Base64.decode(saltBase64, Base64.NO_WRAP);
            PBEKeySpec spec = new PBEKeySpec(
                    code.trim().toCharArray(),
                    salt,
                    iterations > 0 ? iterations : 200000,
                    256
            );
            byte[] raw = SecretKeyFactory.getInstance(KDF).generateSecret(spec).getEncoded();
            spec.clearPassword();
            return new SecretKeySpec(raw, "AES");
        } catch (Exception e) {
            CloneDiagnostics.record(null, "secrets.derive", e);
            return null;
        }
    }

    public static String decryptString(SecretKey key, String payloadBase64) {
        if (key == null || payloadBase64 == null || payloadBase64.isEmpty()) return null;
        try {
            return new String(decrypt(key, Base64.decode(payloadBase64, Base64.NO_WRAP)), "UTF-8");
        } catch (Exception e) {
            CloneDiagnostics.record(null, "secrets.decryptString", e);
            return null;
        }
    }

    public static byte[] decrypt(SecretKey key, byte[] blob) throws Exception {
        if (blob == null || blob.length <= IV_BYTES) throw new IllegalArgumentException("short blob");
        byte[] iv = new byte[IV_BYTES];
        System.arraycopy(blob, 0, iv, 0, IV_BYTES);
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(blob, IV_BYTES, blob.length - IV_BYTES);
    }

    public static File materialize(Context context, String assetName, SecretKey key) {
        if (context == null || assetName == null || key == null) return null;
        try {
            File dir = new File(context.getCacheDir(), "clone_payloads");
            if (!dir.exists() && !dir.mkdirs()) return null;
            String base = assetName.substring(assetName.lastIndexOf('/') + 1);
            File target = new File(dir, base.replace(".enc", ""));
            if (target.exists() && target.length() > 0) return target;

            InputStream stream = context.getAssets().open(assetName);
            byte[] blob;
            try {
                blob = readAll(stream);
            } finally {
                stream.close();
            }
            byte[] plain = decrypt(key, blob);

            File temp = new File(dir, target.getName() + ".tmp");
            FileOutputStream out = new FileOutputStream(temp);
            try {
                out.write(plain);
            } finally {
                out.close();
            }
            if (!temp.renameTo(target)) {
                temp.delete();
                return null;
            }
            return target;
        } catch (Exception e) {
            CloneDiagnostics.record(null, "secrets.materialize", e);
            return null;
        }
    }

    public static byte[] randomIv() {
        byte[] iv = new byte[IV_BYTES];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    private static byte[] readAll(InputStream stream) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = stream.read(buffer)) > 0) out.write(buffer, 0, read);
        return out.toByteArray();
    }
}
