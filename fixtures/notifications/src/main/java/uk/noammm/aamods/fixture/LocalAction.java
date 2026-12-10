package uk.noammm.aamods.fixture;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Reply/call buttons only dismiss local fixtures; they never send messages or calls. */
public final class LocalAction extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        context.getSystemService(NotificationManager.class).cancelAll();
    }
}
