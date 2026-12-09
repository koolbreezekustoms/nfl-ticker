package app.scoreticker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Draws the ticker as a thin strip over whatever app is on screen. */
public class TickerService extends Service {
    static final String PREFS = "ticker";
    static final String ACTION_STOP = "app.scoreticker.STOP";
    private static final String CHANNEL = "ticker";
    static boolean running;

    private WindowManager wm;
    private WebView web;

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    static String team(Context c) {
        return prefs(c).getString("team", "");
    }

    /** Shared WebView setup for the banner and the full-screen board. */
    static void setUp(WebView w, Context c, boolean openLinks) {
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowUniversalAccessFromFileURLs(true); // lets the bundled page read the score feeds
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        w.setBackgroundColor(0xFF0B0D10);
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (openLinks && u != null && "https".equals(u.getScheme())) {
                    try {
                        c.startActivity(new Intent(Intent.ACTION_VIEW, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Exception ignored) { }
                }
                return true; // the board itself never navigates away
            }
        });
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Ticker banner", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, ScoreboardActivity.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 1,
                new Intent(this, TickerService.class).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle("NFL Ticker banner is on")
                .setContentText("Tap to open the scoreboard")
                .setSmallIcon(R.drawable.icon)
                .setContentIntent(open)
                .addAction(new Notification.Action.Builder(null, "Turn off", stop).build())
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }
        wm = getSystemService(WindowManager.class);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            prefs(this).edit().putBoolean("autostart", false).apply();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        show();
        running = true;
        return START_STICKY;
    }

    private void show() {
        removeStrip();
        SharedPreferences p = prefs(this);
        boolean top = p.getBoolean("top", false);
        int pct = p.getInt("heightPct", 5);

        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        int h = Math.max(40, Math.min(dm.heightPixels, dm.widthPixels) * pct / 100);

        web = new WebView(this);
        setUp(web, this, false);
        web.setFocusable(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE);
        lp.gravity = top ? Gravity.TOP : Gravity.BOTTOM;
        wm.addView(web, lp);
        web.loadUrl("file:///android_asset/ticker.html?mode=strip&team=" + team(this) + "&edge=" + (top ? "top" : "bottom"));
    }

    private void removeStrip() {
        if (web != null) {
            try { wm.removeView(web); } catch (Exception ignored) { }
            web.destroy();
            web = null;
        }
    }

    @Override public void onDestroy() {
        removeStrip();
        running = false;
        super.onDestroy();
    }
}
