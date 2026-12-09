package app.scoreticker;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;

/** "NFL Ticker" icon: opens straight to the full-screen scoreboard. */
public class ScoreboardActivity extends Activity {
    private WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (TickerService.team(this).isEmpty()) {           // first run: pick a team, then come back here
            startActivity(new Intent(this, SettingsActivity.class).putExtra("firstRun", true));
            finish();
            return;
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        TickerService.setUp(web, this, true);
        root.addView(web, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Button gear = new Button(this);
        gear.setText("⚙");
        gear.setTextSize(20);
        gear.setTextColor(Color.WHITE);
        gear.setBackgroundColor(0x55000000);
        gear.setContentDescription("Ticker settings");
        gear.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(140, 120);
        glp.gravity = Gravity.TOP | Gravity.END;
        root.addView(gear, glp);

        setContentView(root);
        web.loadUrl("file:///android_asset/ticker.html?mode=tv&team=" + TickerService.team(this));
        hideBars();
    }

    @Override protected void onResume() {
        super.onResume();
        // Team may have changed in settings
        if (web != null && !String.valueOf(web.getUrl()).endsWith("team=" + TickerService.team(this))) {
            web.loadUrl("file:///android_asset/ticker.html?mode=tv&team=" + TickerService.team(this));
        }
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    @SuppressWarnings("deprecation")
    private void hideBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
