package com.webtoapp.clone.modder;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;

public final class ModderLock {

    private static boolean unlocked;

    private ModderLock() {
    }

    public static boolean isLocked(ModderConfig config) {
        if (unlocked) return false;
        return config != null && config.lockPassword != null && !config.lockPassword.trim().isEmpty();
    }

    public static void guard(final ModderContext context, final Runnable action) {
        if (action == null) return;
        if (!isLocked(context.config())) {
            action.run();
            return;
        }
        try {
            final EditText input = new EditText(context.activity());
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setHint("كلمة المرور");
            input.setGravity(Gravity.CENTER);
            LinearLayout container = new LinearLayout(context.activity());
            container.setPadding(48, 24, 48, 0);
            container.addView(input);

            new AlertDialog.Builder(context.activity())
                    .setTitle("الزر مقفل")
                    .setView(container)
                    .setPositiveButton("فتح", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String typed = input.getText() == null ? "" : input.getText().toString().trim();
                            if (typed.equals(context.config().lockPassword.trim())) {
                                unlocked = true;
                                CloneDiagnostics.log("lock: unlocked for this process");
                                action.run();
                            } else {
                                CloneDiagnostics.log("lock: wrong password");
                                Toast.makeText(context.activity(), "كلمة المرور غير صحيحة",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        } catch (Throwable error) {
            CloneDiagnostics.log("lock: dialog failed: " + error);
        }
    }

    public static void resetForTest() {
        unlocked = false;
    }
}
