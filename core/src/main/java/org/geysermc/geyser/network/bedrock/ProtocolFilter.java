package org.geysermc.geyser.network.bedrock;

import org.geysermc.geyser.api.util.MinecraftVersion;

import java.util.List;

/**
 * Applies the "protocols" section of the config. Free of Geyser state so it can be tested on its own.
 */
final class ProtocolFilter {

    static boolean isAllowed(List<MinecraftVersion> supported, int protocol, String min, String max, String disabled) {
        boolean inRange = false;
        for (MinecraftVersion version : supported) {
            if (version.protocolVersion() != protocol) {
                continue;
            }
            String name = version.versionString();
            if ((min.isBlank() || compare(name, min) >= 0) && (max.isBlank() || compare(name, max) <= 0)) {
                inRange = true;
            }
        }
        if (!inRange) {
            return false;
        }

        for (String entry : disabled.split(",")) {
            String value = entry.trim();
            if (value.isEmpty()) {
                continue;
            }
            if (value.equals(Integer.toString(protocol))) {
                return false;
            }
            for (MinecraftVersion version : supported) {
                if (version.protocolVersion() == protocol && compare(version.versionString(), value) == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Compares version names part by part. "1.26.63" is read as "26.63".
     */
    static int compare(String first, String second) {
        int[] a = parse(first);
        int[] b = parse(second);
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int result = Integer.compare(i < a.length ? a[i] : 0, i < b.length ? b[i] : 0);
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    private static int[] parse(String version) {
        String value = version.trim();
        if (value.startsWith("1.26.")) {
            value = value.substring(2);
        }
        String[] parts = value.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                numbers[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                numbers[i] = 0;
            }
        }
        return numbers;
    }

    private ProtocolFilter() {
    }
}
