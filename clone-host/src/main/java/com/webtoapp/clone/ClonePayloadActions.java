package com.webtoapp.clone;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ClonePayloadActions {

    private static final String DEFAULT_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    private static final String DEFAULT_MODEL = "gpt-4o-mini";
    private static final int TIMEOUT_MS = 60000;

    private ClonePayloadActions() {
    }

    public static void openPackage(Context context, String packageName) {
        if (context == null || packageName == null) return;
        String target = packageName.trim();
        if (target.isEmpty()) return;
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(target);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launch);
                return;
            }
        } catch (Exception ignored) {
        }
        try {
            Intent store = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + Uri.encode(target)));
            store.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(store);
        } catch (Exception ignored) {
        }
    }

    public static void showHtml(Activity activity, String assetName, String title) {
        if (activity == null || assetName == null || assetName.trim().isEmpty()) return;
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 8), dp(activity, 12));
        header.setBackgroundColor(Color.parseColor("#F5F5F7"));

        TextView heading = new TextView(activity);
        heading.setText(title == null || title.isEmpty() ? " " : title);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        heading.setTextColor(Color.parseColor("#1C1C1E"));
        heading.setMaxLines(1);
        header.addView(heading, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(activity);
        close.setText("\u2715");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        close.setTextColor(Color.parseColor("#1C1C1E"));
        close.setPadding(dp(activity, 12), dp(activity, 4), dp(activity, 12), dp(activity, 4));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        header.addView(close);

        WebView web = new WebView(activity);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient());
        if (assetName.endsWith(".enc")) {
            java.io.File plain = CloneSecrets.materialize(activity, assetName, CloneSecrets.activeKey());
            if (plain == null) {
                dialog.dismiss();
                return;
            }
            web.loadUrl("file://" + plain.getAbsolutePath());
        } else {
            web.loadUrl("file:///android_asset/" + assetName);
        }

        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog.setContentView(root);
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface di) {
                try {
                    web.destroy();
                } catch (Exception ignored) {
                }
            }
        });
        dialog.show();
        applyFullscreen(dialog, activity);
    }

    public static void showAiChat(Activity activity, WindowSpec.Button button) {
        if (activity == null || button == null) return;
        final String endpoint = normalizeEndpoint(button.aiEndpoint);
        final String key = button.aiKey == null ? "" : button.aiKey.trim();
        final String model = button.aiModel == null || button.aiModel.trim().isEmpty()
                ? DEFAULT_MODEL
                : button.aiModel.trim();
        final String prompt = button.aiPrompt == null ? "" : button.aiPrompt.trim();
        final String title = button.text == null || button.text.trim().isEmpty()
                ? "AI"
                : button.text.trim();

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 8), dp(activity, 12));
        header.setBackgroundColor(Color.parseColor("#F5F5F7"));

        TextView heading = new TextView(activity);
        heading.setText(title);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        heading.setTextColor(Color.parseColor("#1C1C1E"));
        heading.setMaxLines(1);
        header.addView(heading, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(activity);
        close.setText("\u2715");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        close.setTextColor(Color.parseColor("#1C1C1E"));
        close.setPadding(dp(activity, 12), dp(activity, 4), dp(activity, 12), dp(activity, 4));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        header.addView(close);

        final TextView transcript = new TextView(activity);
        transcript.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        transcript.setTextColor(Color.parseColor("#1C1C1E"));
        transcript.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));
        transcript.setTextIsSelectable(true);
        transcript.setLineSpacing(dp(activity, 4), 1f);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(transcript);

        final TextView status = new TextView(activity);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        status.setTextColor(Color.parseColor("#8E8E93"));
        status.setPadding(dp(activity, 16), 0, dp(activity, 16), dp(activity, 8));

        final EditText input = new EditText(activity);
        input.setHint("...");
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(1);
        input.setMaxLines(4);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);

        final Button send = new Button(activity);
        send.setText("\u2191");
        send.setAllCaps(false);
        send.setBackground(makeButtonBackground(activity));

        final Button copy = new Button(activity);
        copy.setText("\u2398");
        copy.setAllCaps(false);
        copy.setBackground(makeButtonBackground(activity));

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.BOTTOM);
        inputRow.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 12));
        inputRow.addView(input, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        inputRow.addView(copy, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        inputRow.addView(send, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(inputRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final List<String[]> history = new ArrayList<>();
        if (!prompt.isEmpty()) {
            history.add(new String[]{"system", prompt});
        }
        final String[] lastReply = {""};
        final Handler main = new Handler(Looper.getMainLooper());

        if (key.isEmpty()) {
            status.setText("\u26A0");
            send.setEnabled(false);
        }

        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String text = input.getText().toString().trim();
                if (text.isEmpty()) return;
                input.setText("");
                history.add(new String[]{"user", text});
                renderTranscript(transcript, history);
                status.setText("\u22EF");
                send.setEnabled(false);

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String reply;
                        String error = null;
                        try {
                            reply = requestReply(endpoint, key, model, history);
                        } catch (Exception e) {
                            reply = null;
                            error = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                        }
                        final String replyValue = reply;
                        final String errorValue = error;
                        main.post(new Runnable() {
                            @Override
                            public void run() {
                                send.setEnabled(true);
                                if (replyValue != null && !replyValue.isEmpty()) {
                                    history.add(new String[]{"assistant", replyValue});
                                    lastReply[0] = replyValue;
                                    renderTranscript(transcript, history);
                                    status.setText("");
                                } else {
                                    status.setText("\u26A0 " + (errorValue == null ? "?" : errorValue));
                                }
                            }
                        });
                    }
                }).start();
            }
        });

        copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String value = lastReply[0];
                if (value == null || value.isEmpty()) return;
                try {
                    ClipboardManager manager =
                            (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (manager != null) {
                        manager.setPrimaryClip(ClipData.newPlainText("reply", value));
                        status.setText("\u2713");
                    }
                } catch (Exception ignored) {
                }
            }
        });

        dialog.setContentView(root);
        dialog.show();
        applyFullscreen(dialog, activity);
    }

    private static void renderTranscript(TextView view, List<String[]> history) {
        StringBuilder builder = new StringBuilder();
        for (String[] entry : history) {
            if ("system".equals(entry[0])) continue;
            if (builder.length() > 0) builder.append("\n\n");
            if ("user".equals(entry[0])) {
                builder.append("\u25B8 ").append(entry[1]);
            } else {
                builder.append(entry[1]);
            }
        }
        view.setText(builder.toString());
    }

    private static String requestReply(String endpoint, String key, String model,
                                       List<String[]> history) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("model", model);
        JSONArray messages = new JSONArray();
        for (String[] entry : history) {
            JSONObject message = new JSONObject();
            message.put("role", entry[0]);
            message.put("content", entry[1]);
            messages.put(message);
        }
        payload.put("messages", messages);

        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(endpoint).openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            if (key != null && !key.isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + key);
            }

            byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }

            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            StringBuilder raw = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) raw.append(line);
                }
            }

            if (code < 200 || code >= 300) {
                String message = "HTTP " + code;
                try {
                    JSONObject error = new JSONObject(raw.toString()).optJSONObject("error");
                    if (error != null && error.optString("message").length() > 0) {
                        message = error.optString("message");
                    }
                } catch (Exception ignored) {
                }
                throw new IllegalStateException(message);
            }

            JSONObject json = new JSONObject(raw.toString());
            JSONArray choices = json.optJSONArray("choices");
            if (choices != null && choices.length() > 0) {
                JSONObject message = choices.optJSONObject(0).optJSONObject("message");
                if (message != null) {
                    String content = message.optString("content", "");
                    if (!content.isEmpty()) return content;
                }
                String text = choices.optJSONObject(0).optString("text", "");
                if (!text.isEmpty()) return text;
            }
            return raw.toString();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String normalizeEndpoint(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) return DEFAULT_ENDPOINT;
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.contains("/chat/completions") || value.contains("/responses")) return value;
        if (value.endsWith("/v1")) return value + "/chat/completions";
        return value + "/v1/chat/completions";
    }

    private static GradientDrawable makeButtonBackground(Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#0A84FF"));
        drawable.setCornerRadius(dp(context, 12));
        return drawable;
    }

    private static void applyFullscreen(Dialog dialog, Activity activity) {
        Window window = dialog.getWindow();
        if (window == null) return;
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.WHITE));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    private static int dp(Context context, int value) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
