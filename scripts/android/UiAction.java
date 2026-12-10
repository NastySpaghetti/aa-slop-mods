import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.UiAutomation;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.SparseArray;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.ArrayList;
import java.util.List;

/** Local test-VM accessibility helper, not part of the module APK.
 * Uses public accessibility actions after shell-owned UiAutomation connection.
 * Clicks exactly one observed text match; does not guess coordinates or accept ambiguity.
 */
public final class UiAction {
    private static void collect(AccessibilityNodeInfo node, String pkg, String text, List<AccessibilityNodeInfo> matches) {
        if (node == null) return;
        if (pkg.contentEquals(node.getPackageName() == null ? "" : node.getPackageName()) &&
            text.contentEquals(node.getText() == null ? "" : node.getText())) matches.add(node);
        for (int i = 0; i < node.getChildCount(); i++) collect(node.getChild(i), pkg, text, matches);
    }

    public static void main(String[] args) throws Exception {
        // Android 16 accessibility callbacks construct a main-looper handler even
        // though this shell process has no Android application entry point.
        if (Looper.getMainLooper() == null) Looper.prepareMainLooper();
        if (args.length != 3 || !(args[0].equals("inspect") || args[0].equals("click"))) {
            throw new IllegalArgumentException("Usage: UiAction inspect|click PACKAGE EXACT_TEXT");
        }
        HandlerThread thread = new HandlerThread("aa-vm-ui");
        thread.start();
        Class<?> connectionType = Class.forName("android.app.IUiAutomationConnection");
        Object connection = Class.forName("android.app.UiAutomationConnection").getDeclaredConstructor().newInstance();
        UiAutomation ui = (UiAutomation) UiAutomation.class.getDeclaredConstructor(Looper.class, connectionType)
            .newInstance(thread.getLooper(), connection);
        try {
            UiAutomation.class.getDeclaredMethod("connect").invoke(ui);
            AccessibilityServiceInfo info = ui.getServiceInfo();
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
            ui.setServiceInfo(info);
            List<AccessibilityNodeInfo> matches = new ArrayList<>();
            SparseArray<List<AccessibilityWindowInfo>> displays = ui.getWindowsOnAllDisplays();
            for (int i = 0; i < displays.size(); i++) {
                for (AccessibilityWindowInfo window : displays.valueAt(i)) {
                    int before = matches.size();
                    collect(window.getRoot(), args[1], args[2], matches);
                    if (matches.size() != before) System.out.println("match package=" + args[1] + " display=" + displays.keyAt(i) + " window=" + window.getId());
                }
            }
            System.out.println("matches=" + matches.size());
            if (args[0].equals("click")) {
                if (matches.size() != 1) throw new IllegalStateException("Expected exactly one target");
                AccessibilityNodeInfo match = matches.get(0);
                if (!match.isEnabled() || !match.isVisibleToUser() || !match.isClickable()) {
                    throw new IllegalStateException("Target is not an enabled visible clickable node");
                }
                System.out.println("clicked=" + match.performAction(AccessibilityNodeInfo.ACTION_CLICK));
            }
        } finally {
            UiAutomation.class.getDeclaredMethod("disconnect").invoke(ui);
            thread.quitSafely();
        }
    }
}
