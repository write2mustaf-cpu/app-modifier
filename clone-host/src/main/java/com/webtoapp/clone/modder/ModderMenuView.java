package com.webtoapp.clone.modder;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public final class ModderMenuView {

    public interface DismissListener {
        void onDismissed();
    }

    private static ModderMenuView active;

    private final View scrim;
    private final LinearLayout panel;

    private ModderMenuView(Activity activity, View scrim, LinearLayout panel) {
        this.scrim = scrim;
        this.panel = panel;
    }

    public static boolean isShowing() {
        return active != null;
    }

    public static void dismissAll() {
        ModderMenuView menu = active;
        active = null;
        if (menu == null) return;
        ViewGroup parent = (ViewGroup) menu.scrim.getParent();
        if (parent != null) parent.removeView(menu.scrim);
    }

    public static ModderMenuView show(
            final ModderContext context,
            List<ModderConfig.MenuItem> items,
            DismissListener listener
    ) {
        dismissAll();
        final Activity activity = context.activity();
        ViewGroup root = context.root();
        if (root == null) return null;

        float density = activity.getResources().getDisplayMetrics().density;
        FrameLayout scrim = new FrameLayout(activity);
        scrim.setBackgroundColor(0x66000000);
        scrim.setClickable(true);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismissAll();
                if (listener != null) listener.onDismissed();
            }
        });

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF21F2937);
        background.setCornerRadius(18f * density);
        panel.setBackground(background);
        int padding = Math.round(10f * density);
        panel.setPadding(padding, padding, padding, padding);

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                Math.round(260f * density),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        panelParams.gravity = Gravity.CENTER;

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(panel);
        FrameLayout.LayoutParams scrollParams = new FrameLayout.LayoutParams(
                Math.round(260f * density),
                Math.round(420f * density)
        );
        scrollParams.gravity = Gravity.CENTER;
        scrim.addView(scroll, scrollParams);

        if (items.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("لا توجد عناصر — أضف إجراءات من شاشة التعديل");
            empty.setTextColor(Color.parseColor("#9CA3AF"));
            empty.setTextSize(13f);
            empty.setPadding(padding, padding, padding, padding);
            panel.addView(empty);
        }

        String lastSection = "";
        for (final ModderConfig.MenuItem item : items) {
            String section = ModderSections.of(item.action == null ? "" : item.action.type);
            if (!section.equals(lastSection)) {
                lastSection = section;
                TextView header = new TextView(activity);
                header.setText(section);
                header.setTextColor(Color.parseColor("#8B5CF6"));
                header.setTextSize(11f);
                header.setPadding(padding, Math.round(10f * density), padding, Math.round(4f * density));
                panel.addView(header);
            }
            TextView row = new TextView(activity);
            row.setText(item.label);
            row.setTextColor(Color.WHITE);
            row.setTextSize(15f);
            row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            row.setPadding(padding, Math.round(14f * density), padding, Math.round(14f * density));
            row.setBackgroundColor(0x00000000);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismissAll();
                    if (listener != null) listener.onDismissed();
                    ActionRegistry.executeOne(context, item.action);
                }
            });
            panel.addView(row);
        }

        root.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        ModderMenuView menu = new ModderMenuView(activity, scrim, panel);
        active = menu;
        return menu;
    }

    public View scrim() {
        return scrim;
    }

    public LinearLayout panel() {
        return panel;
    }
}
