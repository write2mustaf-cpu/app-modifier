package com.webtoapp.clone;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Html;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class CloneWindowView {

    public interface Listener {
        void onButtonClick(WindowSpec spec, WindowSpec.Button button);
    }

    private final Context context;
    private final WindowSpec spec;
    private final Listener listener;
    private TextView countdownView;
    private EditText inputView;
    private View contentRoot;

    public CloneWindowView(Context context, WindowSpec spec, Listener listener) {
        this.context = context;
        this.spec = spec;
        this.listener = listener;
    }

    public static View create(Context context, WindowSpec spec, Listener listener) {
        return new CloneWindowView(context, spec, listener).build();
    }

    public View build() {
        int surface = spec.hasColorBackground()
                ? spec.background
                : (spec.isDark() ? 0xFF1C1B1F : 0xFFFFFFFF);
        int onSurface = spec.hasColorText()
                ? spec.textColor
                : (spec.isDark() ? 0xFFEDE7F6 : 0xFF1C1B1F);
        int secondary = spec.isDark() ? 0xFFB0A9C0 : 0xFF5A5665;
        int accent = spec.hasAccent()
                ? spec.accent
                : (spec.isDark() ? 0xFFD0BCFF : 0xFF6750A4);

        FrameLayout shell = new FrameLayout(context);
        GradientDrawable background = new GradientDrawable();
        background.setColor(surface);
        background.setCornerRadius(dp(spec.cornerRadiusDp));
        shell.setBackground(background);
        shell.setClipToOutline(true);

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        column.setPadding(padding, dp(16), padding, dp(16));

        if (spec.countdownVisible || spec.autoCloseSeconds > 0) {
            countdownView = new TextView(context);
            countdownView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            countdownView.setTextColor(secondary);
            countdownView.setGravity(Gravity.END);
            countdownView.setText(countdownLabel(spec.autoCloseSeconds));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            params.topMargin = dp(10);
            params.rightMargin = dp(16);
            shell.addView(countdownView, params);
        }

        boolean hasIcon = spec.showIcon && !spec.iconAsset.isEmpty();
        boolean iconInline = hasIcon && "LEFT".equalsIgnoreCase(spec.iconPosition)
                && !TextUtils.isEmpty(spec.title);

        if (hasIcon && !iconInline) {
            ImageView icon = buildIcon(context, spec);
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(dp(spec.iconSizeDp), dp(spec.iconSizeDp));
            params.gravity = Gravity.CENTER_HORIZONTAL;
            params.bottomMargin = dp(12);
            column.addView(icon, params);
        }

        if (!TextUtils.isEmpty(spec.title)) {
            TextView title = new TextView(context);
            title.setText(spec.title);
            title.setTextColor(onSurface);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setGravity(iconInline ? Gravity.START : Gravity.CENTER_HORIZONTAL);

            if (iconInline) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);

                ImageView icon = buildIcon(context, spec);
                int size = Math.min(dp(spec.iconSizeDp), dp(64));
                LinearLayout.LayoutParams iconParams =
                        new LinearLayout.LayoutParams(size, size);
                iconParams.rightMargin = dp(12);
                row.addView(icon, iconParams);
                row.addView(title, new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(8);
                column.addView(row, params);
            } else {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(8);
                column.addView(title, params);
            }
        }

        if (!TextUtils.isEmpty(spec.content)) {
            TextView body = new TextView(context);
            if (spec.contentIsHtml) {
                body.setText(Html.fromHtml(spec.content, Html.FROM_HTML_MODE_COMPACT));
                body.setMovementMethod(LinkMovementMethod.getInstance());
            } else {
                body.setText(spec.content);
            }
            body.setTextColor(spec.contentIsHtml ? onSurface : secondary);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            body.setLineSpacing(dp(3), 1f);

            ScrollView scroll = new ScrollView(context);
            scroll.setFillViewport(true);
            scroll.addView(body, new ScrollView.LayoutParams(
                    ScrollView.LayoutParams.MATCH_PARENT,
                    ScrollView.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    spec.heightPercent > 0 ? 0 : LinearLayout.LayoutParams.WRAP_CONTENT);
            if (spec.heightPercent > 0) params.weight = 1f;
            params.bottomMargin = dp(12);
            column.addView(scroll, params);
        }

        if (spec.hasInput()) {
            inputView = new EditText(context);
            inputView.setHint(spec.inputHint);
            inputView.setSingleLine(true);
            inputView.setTextColor(onSurface);
            inputView.setHintTextColor(secondary);
            inputView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            GradientDrawable field = new GradientDrawable();
            field.setCornerRadius(dp(12));
            field.setColor(spec.isDark() ? 0xFF2B2930 : 0xFFF3EDF7);
            field.setStroke(dp(1), spec.isDark() ? 0xFF49454F : 0xFFCAC4D0);
            inputView.setBackground(field);
            inputView.setPadding(dp(12), dp(10), dp(12), dp(10));
            if (spec.inputSecret) {
                inputView.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(12);
            column.addView(inputView, params);
        }

        if (!spec.buttons.isEmpty()) {
            LinearLayout actions = new LinearLayout(context);
            actions.setOrientation(spec.buttons.size() > 2
                    ? LinearLayout.VERTICAL
                    : LinearLayout.HORIZONTAL);
            for (int index = 0; index < spec.buttons.size(); index++) {
                final WindowSpec.Button item = spec.buttons.get(index);
                Button view = buildButton(item, accent, secondary, onSurface, surface);
                LinearLayout.LayoutParams params = spec.buttons.size() > 2
                        ? new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT)
                        : new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (spec.buttons.size() > 2) {
                    params.bottomMargin = index == spec.buttons.size() - 1 ? 0 : dp(8);
                } else if (index > 0) {
                    params.leftMargin = dp(8);
                }
                actions.addView(view, params);
            }
            column.addView(actions, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                spec.heightPercent > 0 ? FrameLayout.LayoutParams.MATCH_PARENT
                        : FrameLayout.LayoutParams.WRAP_CONTENT);
        shell.addView(column, columnParams);
        contentRoot = shell;
        return shell;
    }

    private Button buildButton(WindowSpec.Button item, int accent, int secondary,
                               int onSurface, int surface) {
        Button view = new Button(context);
        view.setText(item.text);
        view.setAllCaps(false);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(14));

        if ("PRIMARY".equalsIgnoreCase(item.style)) {
            background.setColor(accent);
            view.setTextColor(spec.isDark() ? 0xFF1C1B1F : Color.WHITE);
        } else if ("DANGER".equalsIgnoreCase(item.style)) {
            background.setColor(0xFFB3261E);
            view.setTextColor(Color.WHITE);
        } else if ("TONAL".equalsIgnoreCase(item.style)) {
            background.setColor(spec.isDark() ? 0xFF2B2930 : 0xFFE8DEF8);
            view.setTextColor(onSurface);
        } else {
            background.setColor(0x00000000);
            background.setStroke(dp(1), spec.isDark() ? 0xFF49454F : 0xFFCAC4D0);
            view.setTextColor(secondary);
        }

        view.setBackground(background);
        view.setMinHeight(dp(44));
        view.setMinimumHeight(dp(44));
        view.setPadding(dp(12), 0, dp(12), 0);
        view.setGravity(Gravity.CENTER);
        view.setOnClickListener(v -> {
            if (listener != null) listener.onButtonClick(spec, item);
        });
        return view;
    }

    public void updateCountdown(int secondsLeft) {
        if (countdownView != null) {
            countdownView.setText(countdownLabel(secondsLeft));
        }
    }

    private String countdownLabel(int seconds) {
        String template = spec.countdownText;
        if (template == null || template.isEmpty()) return seconds + "s";
        if (template.contains("%d")) return template.replace("%d", String.valueOf(seconds));
        return template;
    }

    public String inputText() {
        return inputView == null ? "" : inputView.getText().toString().trim();
    }

    public void showInputError(String message) {
        if (inputView != null) inputView.setError(message);
    }

    public View root() {
        return contentRoot;
    }


    private ImageView buildIcon(Context context, WindowSpec spec) {
        ImageView icon = new ImageView(context);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            icon.setImageBitmap(android.graphics.BitmapFactory.decodeStream(
                    context.getAssets().open(spec.iconAsset)));
        } catch (Exception e) {
            icon.setVisibility(View.GONE);
        }
        return icon;
    }

    private int dp(int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    public static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    public static void applySize(Context context, android.view.Window window, WindowSpec spec) {
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int width = Math.max(dp(context, 200), (screenWidth * spec.widthPercent) / 100);
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
