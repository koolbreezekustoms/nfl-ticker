package app.scoreticker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/** Turns the ticker back on after the TV restarts, if it was on before. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) return;
        if (TickerService.prefs(c).getBoolean("autostart", false) && Settings.canDrawOverlays(c)) {
            c.startForegroundService(new Intent(c, TickerService.class));
        }
    }
}
