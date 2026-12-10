package uk.noammm.aamods.fixture;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.service.media.MediaBrowserService;
import java.util.Collections;
import java.util.List;

/** Local fixture only: a browsable, silent media app with no network permission. */
public final class FixtureMediaService extends MediaBrowserService {
    private static MediaSession session;

    static synchronized MediaSession session(Context context) {
        if (session == null) {
            session = new MediaSession(context.getApplicationContext(), "AA fixture");
            session.setCallback(new MediaSession.Callback() {
                @Override public void onPlay() { state(PlaybackState.STATE_PLAYING); }
                @Override public void onPause() { state(PlaybackState.STATE_PAUSED); }
                @Override public void onStop() { state(PlaybackState.STATE_STOPPED); }
            });
            session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "Synthetic fixture track")
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "Local test only")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, 120000).build());
            state(PlaybackState.STATE_PAUSED);
            session.setActive(true);
        }
        return session;
    }

    private static void state(int state) {
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_STOP)
            .setState(state, 0, 0).build());
    }

    @Override public void onCreate() {
        super.onCreate();
        setSessionToken(session(this).getSessionToken());
    }
    @Override public BrowserRoot onGetRoot(String client, int uid, Bundle hints) {
        return new BrowserRoot("fixture", null);
    }
    @Override public void onLoadChildren(String root, Result<List<MediaBrowser.MediaItem>> result) {
        result.sendResult(Collections.emptyList());
    }
}
