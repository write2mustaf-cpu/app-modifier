package com.webtoapp.clone;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;

public final class CloneDiagnostics {

    private static final String FILE_NAME = "clone_runtime.log";
    private static final long MAX_BYTES = 512L * 1024L;

    private static final int RECENT_LIMIT = 200;
    private static final Deque<String> RECENT = new ArrayDeque<>();

    static volatile String lastStage = "";
    static volatile String lastTrace = "";

    private CloneDiagnostics() {
    }

    public static void log(String message) {
        String line = timestamp() + "  " + (message == null ? "" : message);
        lastStage = line;
        synchronized (RECENT) {
            RECENT.addLast(line);
            while (RECENT.size() > RECENT_LIMIT) RECENT.removeFirst();
        }
        android.util.Log.d("CloneDiagnostics", line);
    }

    public static String recent() {
        StringBuilder builder = new StringBuilder();
        synchronized (RECENT) {
            for (String line : RECENT) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    public static void record(Context context, String stage, Throwable error) {
        lastStage = stage == null ? "" : stage;
        StringWriter buffer = new StringWriter();
        PrintWriter writer = new PrintWriter(buffer);
        writer.println(timestamp() + " stage=" + lastStage);
        if (error != null) {
            error.printStackTrace(writer);
        }
        writer.flush();
        lastTrace = buffer.toString();
        if (context == null) return;
        FileWriter out = null;
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (file.length() > MAX_BYTES) {
                file.delete();
            }
            out = new FileWriter(file, true);
            out.write(lastTrace);
            out.write('\n');
        } catch (Throwable ignored) {
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static String read(Context context) {
        if (context == null) return "";
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) return "";
        try {
            byte[] data = new byte[(int) Math.min(file.length(), MAX_BYTES)];
            java.io.FileInputStream input = new java.io.FileInputStream(file);
            try {
                int read = input.read(data);
                return read <= 0 ? "" : new String(data, 0, read, "UTF-8");
            } finally {
                input.close();
            }
        } catch (Throwable error) {
            return "";
        }
    }

    private static String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
    }
}
