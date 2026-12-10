package uk.noammm.aamods.fixture;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.app.RemoteInput;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

/** Deterministic local notifications for projection tests. No accounts or network. */
public final class NotificationActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        NotificationManager manager = getSystemService(NotificationManager.class);
        String kind = getIntent().getStringExtra("kind");
        if (kind == null) kind = "message";
        if (kind.equals("cancel")) {
            manager.cancelAll();
            finish();
            return;
        }
        manager.createNotificationChannel(new NotificationChannel("fixture", "Synthetic compatibility tests",
            NotificationManager.IMPORTANCE_HIGH));
        PendingIntent dismiss = action("dismiss", false);
        Person sender = new Person.Builder().setName("Fixture sender").setImportant(true).build();
        Notification.Builder notification = new Notification.Builder(this, "fixture")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AA synthetic " + kind)
            .setContentText("Local compatibility test only").setAutoCancel(true);
        switch (kind) {
            case "message":
                RemoteInput reply = new RemoteInput.Builder("reply").setLabel("Local fixture reply").build();
                PendingIntent replyAction = action("reply", true);
                notification.setCategory(Notification.CATEGORY_MESSAGE)
                    .setStyle(new Notification.MessagingStyle(sender)
                        .addMessage("Synthetic AA compatibility message", System.currentTimeMillis(), sender))
                    .addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_send, "Local reply", replyAction)
                        .addRemoteInput(reply).setSemanticAction(Notification.Action.SEMANTIC_ACTION_REPLY).build());
                break;
            case "call":
                notification.setCategory(Notification.CATEGORY_CALL).setOngoing(true)
                    .setStyle(Notification.CallStyle.forIncomingCall(sender, dismiss, action("accept", false)));
                break;
            case "media":
                notification.setCategory(Notification.CATEGORY_TRANSPORT).setOngoing(true)
                    .setStyle(new Notification.MediaStyle().setMediaSession(FixtureMediaService.session(this).getSessionToken()));
                break;
            case "navigation":
                notification.setCategory(Notification.CATEGORY_NAVIGATION).setOngoing(true);
                break;
            default:
                throw new IllegalArgumentException("Unknown fixture kind: " + kind);
        }
        manager.notify(kind.hashCode(), notification.build());
        Log.i("AAFixture", "Posted " + kind + " from " + getPackageName());
        finish();
    }

    private PendingIntent action(String action, boolean mutable) {
        return PendingIntent.getBroadcast(this, action.hashCode(), new Intent(this, LocalAction.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | (mutable ? PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_IMMUTABLE));
    }
}
