package com.webtoapp.clone;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class ActivationGuard {

    public static final String OK = "OK";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String EXPIRED = "EXPIRED";
    public static final String NOT_STARTED = "NOT_STARTED";
    public static final String USED_UP = "USED_UP";

    public static class Code {
        public String value = "";
        public long startsAt = 0L;
        public long expiresAt = 0L;
        public int usageLimit = 0;
        public long timeLimitMs = 0L;
        public boolean showRemainingDays = false;
    }

    public static class Match {
        public String reason = NOT_FOUND;
        public Code code;

        public boolean ok() {
            return OK.equals(reason);
        }
    }

    public static final String REMOTE_TRUST_SYSTEM = "SYSTEM";
    public static final String REMOTE_TRUST_PINNED = "PINNED";

    public static class Remote {
        public boolean enabled = false;
        public String verifyUrl = "";
        public String offlinePolicy = "ALLOW_CACHED";
        public int timeoutMs = 10000;
        public String publicKeyBase64 = "";
        public boolean deliverUrl = false;
        public boolean encryptUrl = false;
        public String aesKeyBase64 = "";
        public boolean deviceBound = false;
        public String trustMode = REMOTE_TRUST_SYSTEM;
        public String pinnedCertificate = "";
        public String pinnedCertHost = "";
    }

    public static class State {
        public String codeHash = "";
        public String code = "";
        public long activatedAt = 0L;
        public int uses = 0;
        public long firstLaunchAt = 0L;
        public long validUntil = 0L;
        public boolean showRemainingDays = false;
    }

    public static List<Code> parseCodes(JSONArray array) {
        List<Code> codes = new ArrayList<>();
        if (array == null) return codes;
        for (int i = 0; i < array.length(); i++) {
            Object item = array.opt(i);
            Code code = new Code();
            if (item instanceof JSONObject) {
                JSONObject json = (JSONObject) item;
                code.value = json.optString("code", "");
                code.startsAt = json.optLong("startsAt", 0L);
                code.expiresAt = json.optLong("expiresAt", 0L);
                code.usageLimit = Math.max(0, json.optInt("usageLimit", 0));
                code.timeLimitMs = Math.max(0L, json.optLong("timeLimitMs", 0L));
                code.showRemainingDays = json.optBoolean("showRemainingDays", false);
            } else {
                code.value = String.valueOf(item);
            }
            if (!code.value.trim().isEmpty()) codes.add(code);
        }
        return codes;
    }

    public static Match match(String input, List<Code> codes, long nowMillis, State state) {
        Match result = new Match();
        if (input == null || codes == null || codes.isEmpty()) return result;
        String normalized = normalizedCode(input);
        for (Code code : codes) {
            if (!matchesCode(normalized, code.value)) continue;
            if (code.startsAt > 0 && nowMillis < code.startsAt) {
                result.reason = NOT_STARTED;
                return result;
            }
            if (code.expiresAt > 0 && nowMillis > code.expiresAt) {
                result.reason = EXPIRED;
                return result;
            }
            if (code.usageLimit > 0 && state != null
                    && state.codeHash.equals(hashOf(code.value))
                    && state.uses >= code.usageLimit) {
                result.reason = USED_UP;
                return result;
            }
            result.reason = OK;
            result.code = code;
            return result;
        }
        return result;
    }

    public static boolean matchesCode(String input, String configured) {
        String normalized = normalizedCode(configured);
        String normalizedInput = normalizedCode(input);
        String rawInput = rawCode(input).toLowerCase(Locale.ROOT);
        if (constantTimeEquals(normalizedInput, normalized)) return true;
        if (constantTimeEquals(rawInput, normalized.toLowerCase(Locale.ROOT))) return true;
        if (constantTimeEquals(CloneConfig.sha256(normalizedInput),
                configured.trim().toLowerCase(Locale.ROOT))) return true;
        return constantTimeEquals(rawInput, CloneConfig.sha256(normalized));
    }

    public static String rawCode(String raw) {
        if (raw == null) return "";
        StringBuilder builder = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch != '-' && ch != ' ') builder.append(ch);
        }
        return builder.toString().trim();
    }

    public static String normalizedCode(String raw) {
        if (raw == null) return "";
        StringBuilder builder = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch != '-' && ch != ' ') builder.append(ch);
        }
        return builder.toString().trim().toUpperCase(Locale.ROOT);
    }

    public static boolean constantTimeEquals(String first, String second) {
        if (first == null || second == null) return false;
        if (first.length() != second.length()) return false;
        int result = 0;
        for (int i = 0; i < first.length(); i++) {
            result |= first.charAt(i) ^ second.charAt(i);
        }
        return result == 0;
    }

    public static String hashOf(String code) {
        return CloneConfig.sha256(normalizedCode(code));
    }

    public static class Store {
        private static final String PREFS = "clone_activation_state";
        private static final String KEY_FILE = "clone_activation.key";

        public static State load(Context context) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String payload = prefs.getString("state", "");
            String signature = prefs.getString("state_sig", "");
            if (payload.isEmpty() || signature.isEmpty()) return new State();
            if (!verify(context, payload, signature)) {
                prefs.edit().remove("state").remove("state_sig").apply();
                return new State();
            }
            try {
                JSONObject json = new JSONObject(payload);
                State state = new State();
                state.codeHash = json.optString("codeHash", "");
                state.code = json.optString("code", "");
                state.activatedAt = json.optLong("activatedAt", 0L);
                state.uses = json.optInt("uses", 0);
                state.firstLaunchAt = json.optLong("firstLaunchAt", 0L);
                state.validUntil = json.optLong("validUntil", 0L);
                state.showRemainingDays = json.optBoolean("showRemainingDays", false);
                return state;
            } catch (Exception e) {
                return new State();
            }
        }

        public static long touchFirstLaunch(Context context, long nowMillis) {
            State state = load(context);
            if (state.firstLaunchAt > 0) return state.firstLaunchAt;
            state.firstLaunchAt = nowMillis;
            save(context, state);
            return nowMillis;
        }

        public static void save(Context context, State state) {
            try {
                JSONObject json = new JSONObject();
                json.put("codeHash", state.codeHash);
                json.put("code", state.code);
                json.put("activatedAt", state.activatedAt);
                json.put("uses", state.uses);
                json.put("firstLaunchAt", state.firstLaunchAt);
                json.put("validUntil", state.validUntil);
                json.put("showRemainingDays", state.showRemainingDays);
                String payload = json.toString();
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putString("state", payload)
                        .putString("state_sig", sign(context, payload))
                        .apply();
            } catch (Exception ignored) {
            }
        }

        public static void clear(Context context) {
            State previous = load(context);
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .remove("state")
                    .remove("state_sig")
                    .apply();
            if (previous.firstLaunchAt > 0) {
                State kept = new State();
                kept.firstLaunchAt = previous.firstLaunchAt;
                save(context, kept);
            }
        }

        private static String sign(Context context, String payload) {
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(key(context), "HmacSHA256"));
                return Base64.encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)),
                        Base64.NO_WRAP);
            } catch (Exception e) {
                return "";
            }
        }

        private static boolean verify(Context context, String payload, String signature) {
            String expected = sign(context, payload);
            if (expected.isEmpty()) return false;
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
        }

        private static byte[] key(Context context) {
            File file = new File(context.getFilesDir(), KEY_FILE);
            if (file.isFile()) {
                try {
                    byte[] existing = new byte[32];
                    java.io.FileInputStream input = new java.io.FileInputStream(file);
                    int read = input.read(existing);
                    input.close();
                    if (read == 32) return existing;
                } catch (Exception ignored) {
                }
            }
            byte[] fresh = new byte[32];
            new SecureRandom().nextBytes(fresh);
            try {
                FileOutputStream output = new FileOutputStream(file);
                output.write(fresh);
                output.close();
            } catch (Exception ignored) {
            }
            return fresh;
        }
    }

    public static String deviceId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("clone_activation_state", Context.MODE_PRIVATE);
        String existing = prefs.getString("device_id", "");
        if (!existing.isEmpty()) return existing;
        String generated = java.util.UUID.randomUUID().toString();
        prefs.edit().putString("device_id", generated).apply();
        return generated;
    }

}
