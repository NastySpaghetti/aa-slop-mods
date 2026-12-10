package uk.noammm.aamods.fixture;

import android.app.NotificationManager;
import android.app.IntentService;
import android.content.Intent;

/** Reply/call buttons only dismiss local fixtures; they never send messages or calls. */
public final class LocalAction extends IntentService {
    public LocalAction() { super("AA fixture actions"); }
    @Override public void onHandleIntent(Intent intent) {
        getSystemService(NotificationManager.class).cancelAll();
    }
}
