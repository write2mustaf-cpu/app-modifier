package com.webtoapp.clone;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class ClonePanelActivity extends Activity {

    private Handler handler;
    private CloneWindow window;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_Translucent_NoTitleBar);
        super.onCreate(savedInstanceState);

        handler = new Handler(Looper.getMainLooper());
        CloneOverlayService.startIfAllowed(this);

        CloneConfig config = loadConfig();
        WindowSpec spec = ClonePanelSpec.primary(config);
        if (spec == null) {
            finish();
            return;
        }

        window = CloneWindow.show(this, spec, 90, handler, new CloneWindow.ActionHandler() {
            @Override
            public void onLaunchTarget() {
                finish();
            }

            @Override
            public void onNextWindow(WindowSpec ignored) {
                WindowSpec next = ClonePanelSpec.next(config);
                if (next == null) {
                    finish();
                    return;
                }
                window = CloneWindow.show(
                        ClonePanelActivity.this, next, 90, handler, this);
            }

            @Override
            public boolean onSubmit(CloneWindow source, WindowSpec sourceSpec, String input) {
                return false;
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (window != null) {
            try {
                window.dismiss();
            } catch (Exception ignored) {
            }
        }
        super.onDestroy();
    }

    private CloneConfig loadConfig() {
        java.io.InputStream stream = null;
        try {
            stream = getAssets().open("clone_config.json");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) > 0) out.write(buffer, 0, read);
            String json = new String(out.toByteArray(), "UTF-8");

            CloneConfig probe = CloneConfig.parse(json);
            if (probe == null) return null;

            ActivationGuard.State state = ActivationGuard.Store.load(this);
            if (state.code == null || state.code.trim().isEmpty()) return probe;

            javax.crypto.SecretKey key = CloneSecrets.unwrapDataKey(
                    state.code.trim(), probe.secretSalt, probe.secretIterations, probe.secretWrappedKeys);
            if (key == null) return probe;

            CloneSecrets.setActiveKey(key);
            CloneConfig unlocked = CloneConfig.parse(json, key);
            return unlocked != null ? unlocked : probe;
        } catch (Exception e) {
            CloneDiagnostics.record(this, "panel.config", e);
            return null;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
