package com.tciexp.ba.commons;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Process;
import android.util.Log;

import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Catches any uncaught crash and opens {@link CrashActivity} (which runs in its own ":crash" process),
 * showing the exact error, where it happened in our code, and the full stack trace.
 *
 * The report is also saved to a file first. If the crash screen cannot open at the moment of the
 * crash, it is shown the next time the app starts.
 */
public final class CrashHandler implements Thread.UncaughtExceptionHandler {

    static final String TAG = "APP_CRASH";
    static final String CRASH_PROCESS_SUFFIX = ":crash";
    private static final String REPORT_FILE = "last_crash_report.txt";
    /** A second crash within this window means something is looping: use the normal handler. */
    private static final long CRASH_LOOP_WINDOW_MS = 3000;
    private static long lastCrashAt = 0;

    private final Context app;
    private final Thread.UncaughtExceptionHandler previous;

    private CrashHandler(Context app, Thread.UncaughtExceptionHandler previous) {
        this.app = app;
        this.previous = previous;
    }

    /** Call from Application.onCreate in the main process. */
    public static void install(Context context) {
        Context app = context.getApplicationContext();
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        if (!(previous instanceof CrashHandler)) {
            Thread.setDefaultUncaughtExceptionHandler(new CrashHandler(app, previous));
        }
        // A crash report that could not be shown last time: show it now.
        if (reportFile(app).exists()) {
            Log.w(TAG, "Showing crash report saved from the previous run");
            openCrashScreen(app);
        }
    }

    /** true when running inside CrashActivity's own process. */
    public static boolean isCrashProcess() {
        return currentProcessName().endsWith(CRASH_PROCESS_SUFFIX);
    }

    @Override
    public void uncaughtException(Thread thread, Throwable e) {
        Log.e(TAG, "Uncaught crash on thread " + thread.getName(), e);
        long now = System.currentTimeMillis();
        boolean looping = now - lastCrashAt < CRASH_LOOP_WINDOW_MS;
        lastCrashAt = now;

        try {
            saveReport(app, thread, e);
        } catch (Throwable t) {
            Log.e(TAG, "Could not save crash report", t);
        }
        try {
            FirebaseCrashlytics.getInstance().recordException(e); // sent on next app start
        } catch (Throwable ignored) {
        }

        if (!looping) {
            try {
                openCrashScreen(app);
            } catch (Throwable t) {
                Log.e(TAG, "Could not open crash screen", t);
            }
        }
        Process.killProcess(Process.myPid());
        System.exit(10);
    }

    static void openCrashScreen(Context app) {
        Intent intent = new Intent(app, CrashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        app.startActivity(intent);
    }

    // ---------- report file (shared between the app process and the :crash process) ----------

    static File reportFile(Context c) {
        return new File(c.getFilesDir(), REPORT_FILE);
    }

    /** Returns {title, where, details} or null when there is no saved report. */
    static String[] readReport(Context c) {
        File f = reportFile(c);
        if (!f.exists()) return null;
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String title = r.readLine();
            String where = r.readLine();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            return new String[]{title, where, sb.toString()};
        } catch (Exception e) {
            Log.e(TAG, "Could not read crash report", e);
            return null;
        }
    }

    static void deleteReport(Context c) {
        //noinspection ResultOfMethodCallIgnored
        reportFile(c).delete();
    }

    private static void saveReport(Context app, Thread thread, Throwable e) throws Exception {
        Throwable root = rootCause(e);
        String title = root.getClass().getName()
                + (root.getMessage() != null ? ": " + root.getMessage() : "");
        String text = oneLine(title) + "\n" + oneLine(firstAppFrame(e)) + "\n" + buildDetails(app, thread, e);
        try (FileOutputStream out = new FileOutputStream(reportFile(app))) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        }
    }

    private static String oneLine(String s) {
        return s.replace('\r', ' ').replace('\n', ' ');
    }

    private static Throwable rootCause(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        return t;
    }

    /** The first stack line inside our own code (com.tciexp), checking the root cause first. */
    private static String firstAppFrame(Throwable e) {
        Throwable root = rootCause(e);
        String found = findAppFrame(root);
        if (found == null && root != e) found = findAppFrame(e);
        return found != null ? found : "Not in app code (see full details)";
    }

    private static String findAppFrame(Throwable t) {
        for (StackTraceElement el : t.getStackTrace()) {
            if (el.getClassName().startsWith("com.tciexp")) {
                return el.getClassName() + "." + el.getMethodName()
                        + " (" + el.getFileName() + ":" + el.getLineNumber() + ")";
            }
        }
        return null;
    }

    private static String buildDetails(Context app, Thread thread, Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));

        String version = "?";
        try {
            version = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
        }

        return "Time:    " + new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US).format(new Date()) + "\n"
                + "App:     " + app.getPackageName() + " v" + version + "\n"
                + "Device:  " + Build.MANUFACTURER + " " + Build.MODEL
                + " (Android " + Build.VERSION.RELEASE + ", API " + Build.VERSION.SDK_INT + ")\n"
                + "Thread:  " + thread.getName() + "\n\n"
                + sw;
    }

    private static String currentProcessName() {
        if (Build.VERSION.SDK_INT >= 28) {
            String name = Application.getProcessName();
            if (name != null) return name;
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream("/proc/self/cmdline"), StandardCharsets.UTF_8))) {
            String line = r.readLine();
            return line == null ? "" : line.trim().replace("\u0000", "");
        } catch (Exception e) {
            return "";
        }
    }
}
