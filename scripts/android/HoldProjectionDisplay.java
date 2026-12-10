import android.content.Context;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.os.Looper;

/** Synthetic timeout fixture for an isolated rooted VM, never part of the APK.
 * Holds a public display with the native name, then releases it after 30 seconds.
 * This exercises the developer reconnect guard without changing module code.
 */
public final class HoldProjectionDisplay {
    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        Object thread = activityThread.getDeclaredMethod("systemMain").invoke(null);
        Context context = (Context) activityThread.getDeclaredMethod("getSystemContext").invoke(thread);
        DisplayManager manager = context.getSystemService(DisplayManager.class);
        VirtualDisplay display = manager.createVirtualDisplay("CarVirtualDeviceActivityVD", 1, 1, 160, null,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC | DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY);
        if (display == null) throw new IllegalStateException("Fixture display was not created");
        System.out.println("fixture-display-ready id=" + display.getDisplay().getDisplayId());
        try {
            Thread.sleep(30_000);
        } finally {
            display.release();
            System.out.println("fixture-display-released");
        }
        System.exit(0);
    }
}
