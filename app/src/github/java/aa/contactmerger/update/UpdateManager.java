package aa.contactmerger.update;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import aa.contactmerger.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Looks for a newer GitHub release of the application and installs its APK.
 *
 * <p>Android only accepts the new APK as an update if it has the same package name
 * and is signed with the same key as the installed version, and the user confirms
 * the installation (except for self-updates allowed by Android 12 and later).</p>
 */
public final class UpdateManager {

    /** Whether the application looks for updates itself (see the Google Play edition). */
    public static final boolean AVAILABLE = true;

    public static final String REPOSITORY = "Alfly-Alyx/AA-ContactMerger";
    private static final String LATEST_RELEASE_URL =
            "https://api.github.com/repos/" + REPOSITORY + "/releases/latest";

    private static final String TAG = "UpdateManager";
    private static final String PREFERENCES = "updates";
    private static final String KEY_LAST_CHECK = "last_check";
    private static final String KEY_IGNORED_TAG = "ignored_tag";
    private static final long CHECK_INTERVAL_MS = 60L * 60 * 1000;
    private static final int TIMEOUT_MS = 15_000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    /** Avoids two automatic checks, and two dialogs, when the activity restarts quickly. */
    private static final AtomicBoolean AUTOMATIC_CHECK_RUNNING = new AtomicBoolean();

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());

    public UpdateManager(Activity activity) {
        this.activity = activity;
    }

    /**
     * Called each time the application comes to the foreground. Checks at most once
     * an hour (counted from the last successful check), silently, and only offers a
     * release the user did not skip.
     */
    public void checkAutomatically() {
        long elapsed = System.currentTimeMillis() - preferences().getLong(KEY_LAST_CHECK, 0);
        if (elapsed >= 0 && elapsed < CHECK_INTERVAL_MS) {
            return;
        }
        if (AUTOMATIC_CHECK_RUNNING.compareAndSet(false, true)) {
            check(false);
        }
    }

    /** Checks now and reports the result, including "up to date" and errors. */
    public void checkManually() {
        Toast.makeText(activity, R.string.update_checking, Toast.LENGTH_SHORT).show();
        check(true);
    }

    private void check(final boolean manual) {
        EXECUTOR.execute(() -> {
            try {
                checkInBackground(manual);
            } finally {
                if (!manual) {
                    AUTOMATIC_CHECK_RUNNING.set(false);
                }
            }
        });
    }

    private void checkInBackground(final boolean manual) {
        final ReleaseInfo release;
        try {
            release = ReleaseInfo.fromGitHubJson(fetchLatestRelease());
            preferences().edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply();
        } catch (Exception e) {
            Log.w(TAG, "Update check failed", e);
            if (manual) {
                main.post(() -> toast(R.string.update_check_failed));
            }
            return;
        }
        main.post(() -> onReleaseFound(release, manual));
    }

    private String fetchLatestRelease() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(LATEST_RELEASE_URL).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code);
            }
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private void onReleaseFound(ReleaseInfo release, boolean manual) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Version installed = Version.parse(installedVersionName());
        boolean newer = release != null && release.version.isNewerThan(installed);
        if (!newer) {
            if (manual) {
                toast(R.string.update_up_to_date);
            }
            return;
        }
        if (!manual && release.tag.equals(preferences().getString(KEY_IGNORED_TAG, null))) {
            return;
        }
        String notes = release.notes == null ? "" : release.notes.trim();
        String message = activity.getString(R.string.update_available_message,
                release.version.toString(), installed == null ? "?" : installed.toString());
        if (!notes.isEmpty()) {
            message += "\n\n" + notes;
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.update_available_title)
                .setMessage(message)
                .setPositiveButton(R.string.update_install, (d, w) -> startInstall(release))
                .setNegativeButton(R.string.update_later, null)
                .setNeutralButton(R.string.update_skip, (d, w) ->
                        preferences().edit().putString(KEY_IGNORED_TAG, release.tag).apply())
                .show();
    }

    private void startInstall(final ReleaseInfo release) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.update_permission_title)
                    .setMessage(R.string.update_permission_message)
                    .setPositiveButton(R.string.update_open_settings, (d, w) ->
                            activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + activity.getPackageName()))))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return;
        }

        final ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(release.apkSize <= 0);
        progress.setMax(1000);
        LinearLayout container = new LinearLayout(activity);
        int padding = (int) (24 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(R.string.update_downloading)
                .setView(container)
                .setCancelable(false)
                .show();

        final Context app = activity.getApplicationContext();
        EXECUTOR.execute(() -> {
            try {
                downloadAndInstall(app, release, fraction ->
                        main.post(() -> progress.setProgress((int) (fraction * 1000))));
                main.post(dialog::dismiss);
            } catch (Exception e) {
                Log.w(TAG, "Update download failed", e);
                main.post(() -> {
                    dialog.dismiss();
                    toast(R.string.update_download_failed);
                });
            }
        });
    }

    private interface ProgressCallback {
        void onProgress(float fraction);
    }

    /** Streams the APK into a {@link PackageInstaller} session and commits it. */
    private static void downloadAndInstall(Context context, ReleaseInfo release, ProgressCallback callback)
            throws IOException {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        }
        int sessionId = installer.createSession(params);
        boolean committed = false;
        try (PackageInstaller.Session session = installer.openSession(sessionId)) {
            HttpURLConnection connection = (HttpURLConnection) new URL(release.apkUrl).openConnection();
            try {
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP " + code);
                }
                long total = connection.getContentLength();
                if (total <= 0) {
                    total = release.apkSize;
                }
                long written = 0;
                try (InputStream in = connection.getInputStream();
                     OutputStream out = session.openWrite("update.apk", 0, total > 0 ? total : -1)) {
                    byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                        written += read;
                        if (total > 0) {
                            callback.onProgress(Math.min(1f, written / (float) total));
                        }
                    }
                    session.fsync(out);
                }
                if (release.apkSize > 0 && written != release.apkSize) {
                    throw new IOException("Incomplete download: " + written + " of " + release.apkSize);
                }
            } finally {
                connection.disconnect();
            }

            Intent intent = new Intent(context, InstallResultReceiver.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent pending = PendingIntent.getBroadcast(context, sessionId, intent, flags);
            session.commit(pending.getIntentSender());
            committed = true;
        } finally {
            if (!committed) {
                installer.abandonSession(sessionId);
            }
        }
    }

    private String installedVersionName() {
        try {
            return activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private SharedPreferences preferences() {
        return activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private void toast(int text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }
}
