package uk.noammm.aamods.fixture;

/** Local placeholder required by Android 16's incoming CallStyle contract. */
public final class CallScreen extends android.app.Activity {
    @Override public void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        finish();
    }
}
