package uk.noammm.aamods.fixture;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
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
        if (kind.equals("message")) {
            manager.notify(kind.hashCode(), message());
            Log.i("AAFixture", "Posted message from " + getPackageName());
            finish();
            return;
        }
        PendingIntent dismiss = action("dismiss", false);
        Person sender = new Person.Builder().setName("Fixture sender").setImportant(true).build();
        Notification.Builder notification = new Notification.Builder(this, "fixture")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AA synthetic " + kind)
            .setContentText("Local compatibility test only").setAutoCancel(true);
        switch (kind) {
            case "call":
                notification.setCategory(Notification.CATEGORY_CALL).setOngoing(true)
                    .setFullScreenIntent(PendingIntent.getActivity(this, 1, new Intent(this, CallScreen.class),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT), true)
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

    private Notification message() {
        androidx.core.app.Person sender = new androidx.core.app.Person.Builder().setName("Fixture sender").build();
        androidx.core.app.RemoteInput reply = new androidx.core.app.RemoteInput.Builder("reply").setLabel("Local fixture reply").build();
        androidx.core.app.NotificationCompat.Action replyAction = new androidx.core.app.NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send, "Local reply", action("reply", true))
            .addRemoteInput(reply).setSemanticAction(androidx.core.app.NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
            .setShowsUserInterface(false).build();
        androidx.core.app.NotificationCompat.Action readAction = new androidx.core.app.NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_view, "Mark as read", action("read", false))
            .setSemanticAction(androidx.core.app.NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_READ)
            .setShowsUserInterface(false).build();
        return new androidx.core.app.NotificationCompat.Builder(this, "fixture")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AA synthetic message")
            .setCategory(Notification.CATEGORY_MESSAGE).setAutoCancel(true)
            .setStyle(new androidx.core.app.NotificationCompat.MessagingStyle(sender)
                .addMessage("Synthetic AA compatibility message", System.currentTimeMillis(), sender))
            .addAction(replyAction).addAction(readAction).build();
    }

    private PendingIntent action(String action, boolean mutable) {
        return PendingIntent.getService(this, action.hashCode(), new Intent(this, LocalAction.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | (mutable ? PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_IMMUTABLE));
    }
}
