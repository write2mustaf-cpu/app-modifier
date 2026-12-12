package com.webtoapp.clone.modder;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.Toast;

import com.webtoapp.clone.CloneDiagnostics;

public class ModderCaptureActivity extends Activity {

    public static final String EXTRA_SECONDS = "modder_capture_seconds";

    private static final int REQUEST_CAPTURE = 0x4D43;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_Translucent_NoTitleBar);
        super.onCreate(savedInstanceState);
        MediaProjectionManager manager =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        if (manager == null) {
            toast("تسجيل الشاشة غير مدعوم على هذا الجهاز");
            finish();
            return;
        }
        try {
            startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE);
        } catch (Exception error) {
            CloneDiagnostics.log("Modder capture consent failed: " + error);
            toast("تعذّر طلب إذن تسجيل الشاشة");
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_CAPTURE) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        if (resultCode != RESULT_OK || data == null) {
            toast("أُلغي إذن تسجيل الشاشة");
            finish();
            return;
        }
        try {
            Intent service = new Intent(this, ModderRecordService.class);
            service.putExtra(ModderRecordService.EXTRA_RESULT_CODE, resultCode);
            service.putExtra(ModderRecordService.EXTRA_RESULT_DATA, data);
            service.putExtra(ModderRecordService.EXTRA_SECONDS, seconds());
            startForegroundService(service);
            toast("بدأ التسجيل");
        } catch (Exception error) {
            CloneDiagnostics.log("Modder record service failed to start: " + error);
            toast("تعذّر بدء التسجيل");
        }
        finish();
    }

    private int seconds() {
        Intent intent = getIntent();
        int value = intent == null ? 0 : intent.getIntExtra(EXTRA_SECONDS, 0);
        return value <= 0 ? 120 : Math.max(5, Math.min(600, value));
    }

    private void toast(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Exception error) {
            CloneDiagnostics.log("Modder capture toast failed: " + error);
        }
    }
}
