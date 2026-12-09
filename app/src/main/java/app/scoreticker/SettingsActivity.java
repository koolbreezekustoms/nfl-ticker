package app.scoreticker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Team, banner and permission settings. Works with touch and with a TV remote. */
public class SettingsActivity extends Activity {
    private TextView status;
    private Button teamBtn, perm, toggle, place, size, board;
    private boolean firstRun, wantBanner;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        firstRun = getIntent().getBooleanExtra("firstRun", false);
        wantBanner = getIntent().getBooleanExtra("wantBanner", false);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(56, 48, 56, 48);
        col.setBackgroundColor(Color.rgb(11, 13, 16));

        TextView title = new TextView(this);
        title.setText("NFL Ticker");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        col.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setTextColor(Color.rgb(200, 206, 212));
        status.setPadding(0, 12, 0, 24);
        col.addView(status);

        teamBtn = button(col);
        perm = button(col);
        perm.setText("Allow the banner to show over other apps");
        toggle = button(col);
        place = button(col);
        size = button(col);
        board = button(col);
        board.setText("Open the scoreboard");

        teamBtn.setOnClickListener(v -> pickTeam());
        perm.setOnClickListener(v -> askOverlayPermission());
        toggle.setOnClickListener(v -> { if (TickerService.running) stopBanner(); else startBanner(); refresh(); });
        place.setOnClickListener(v -> {
            SharedPreferences p = TickerService.prefs(this);
            p.edit().putBoolean("top", !p.getBoolean("top", false)).apply();
            restartIfRunning();
        });
        size.setOnClickListener(v -> {
            SharedPreferences p = TickerService.prefs(this);
            int cur = p.getInt("heightPct", 5);
            p.edit().putInt("heightPct", cur >= 9 ? 3 : cur + 1).apply();
            restartIfRunning();
        });
        board.setOnClickListener(v -> { startActivity(new Intent(this, ScoreboardActivity.class)); finish(); });

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(11, 13, 16));
        scroll.addView(col);
        setContentView(scroll);

        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7);
        if (TickerService.team(this).isEmpty()) pickTeam();
    }

    private Button button(LinearLayout parent) {
        Button bt = new Button(this);
        bt.setTextSize(17);
        bt.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 14);
        parent.addView(bt, lp);
        return bt;
    }

    private void pickTeam() {
        int current = -1;
        String code = TickerService.team(this);
        for (int i = 0; i < Teams.CODES.length; i++) if (Teams.CODES[i].equals(code)) current = i;
        new AlertDialog.Builder(this)
                .setTitle("Which team should the ticker follow?")
                .setSingleChoiceItems(Teams.NAMES, current, (d, which) -> {
                    TickerService.prefs(this).edit().putString("team", Teams.CODES[which]).apply();
                    d.dismiss();
                    afterTeamPicked();
                })
                .show();
    }

    private void afterTeamPicked() {
        restartIfRunning();
        if (firstRun && !wantBanner) {                       // came from the scoreboard icon: go straight there
            startActivity(new Intent(this, ScoreboardActivity.class));
            finish();
        } else if (firstRun && Settings.canDrawOverlays(this)) {
            startBanner();
            finish();
        }
    }

    private void askOverlayPermission() {
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
            } catch (Exception e2) {
                status.setText("This device has no on-screen switch for this permission. See the setup guide for the one-time computer step.");
            }
        }
    }

    private void startBanner() {
        TickerService.prefs(this).edit().putBoolean("autostart", true).apply();
        startForegroundService(new Intent(this, TickerService.class));
        TickerService.running = true;
    }

    private void stopBanner() {
        TickerService.prefs(this).edit().putBoolean("autostart", false).apply();
        stopService(new Intent(this, TickerService.class));
        TickerService.running = false;
    }

    private void restartIfRunning() {
        if (TickerService.running) startForegroundService(new Intent(this, TickerService.class));
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        // Back from the permission screen on first run: start the banner the user asked for
        if (firstRun && wantBanner && !TickerService.team(this).isEmpty() && Settings.canDrawOverlays(this) && !TickerService.running) {
            startBanner();
            finish();
            return;
        }
        refresh();
    }

    private void refresh() {
        boolean ok = Settings.canDrawOverlays(this);
        SharedPreferences p = TickerService.prefs(this);
        String team = Teams.nameOf(TickerService.team(this));
        teamBtn.setText("Team: " + (team.isEmpty() ? "choose…" : team));
        perm.setVisibility(ok ? View.GONE : View.VISIBLE);
        toggle.setEnabled(ok);
        toggle.setText(TickerService.running ? "Turn banner off" : "Turn banner on");
        place.setText("Banner position: " + (p.getBoolean("top", false) ? "top of screen" : "bottom of screen"));
        size.setText("Banner height: " + p.getInt("heightPct", 5) + "%");
        status.setText(ok
                ? "The banner floats over any app. The \"Ticker Banner\" icon turns it on and off in one tap."
                : "To float the banner over other apps, allow it once with the button below.");
    }
}
