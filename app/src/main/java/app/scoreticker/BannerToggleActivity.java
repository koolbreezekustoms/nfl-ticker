package app.scoreticker;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

/** "Ticker Banner" icon: one tap turns the floating banner on, the next tap turns it off. */
public class BannerToggleActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (TickerService.team(this).isEmpty() || !Settings.canDrawOverlays(this)) {
            // First time: pick a team and allow the banner, then it starts from there.
            startActivity(new Intent(this, SettingsActivity.class).putExtra("firstRun", true).putExtra("wantBanner", true));
        } else if (TickerService.running) {
            TickerService.prefs(this).edit().putBoolean("autostart", false).apply();
            stopService(new Intent(this, TickerService.class));
            TickerService.running = false;
            Toast.makeText(this, "Ticker banner off", Toast.LENGTH_SHORT).show();
        } else {
            TickerService.prefs(this).edit().putBoolean("autostart", true).apply();
            startForegroundService(new Intent(this, TickerService.class));
            TickerService.running = true;
            Toast.makeText(this, "Ticker banner on", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
