package uk.noammm.aamods;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Host subprocess for exercising real pipe, exit and timeout behavior without su.
public final class RootCommandProbe {
    public static void main(String[] args) throws Exception {
        String script = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
        Matcher marker = Pattern.compile("echo (AAMODS_ROOT_[a-f0-9]+)").matcher(script);
        if (!marker.find()) throw new AssertionError("Missing root identity probe");
        if (args[0].equals("denied")) System.exit(1);
        System.out.println(marker.group(1));
        System.out.flush();
        if (args[0].equals("timeout")) Thread.sleep(30_000);
        if (args[0].equals("failed")) System.exit(7);
        if (args[0].equals("noisy")) {
            for (int i = 0; i < 30_000; i++) System.out.println("command output discarded");
        }
    }
}
