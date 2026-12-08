package org.geysermc.geyser.network.bedrock;

import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.impl.MinecraftVersionImpl;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProtocolFilterTest {
    private static final List<MinecraftVersion> VERSIONS = List.of(
        new MinecraftVersionImpl("1.21.70", 786),
        new MinecraftVersionImpl("1.21.100", 827),
        new MinecraftVersionImpl("26.60", 2225),
        new MinecraftVersionImpl("26.63", 2225));

    private static boolean allowed(int protocol, String min, String max, String disabled) {
        return ProtocolFilter.isAllowed(VERSIONS, protocol, min, max, disabled);
    }

    @Test
    public void emptyConfigAllowsEverything() {
        assertTrue(allowed(786, "", "", ""));
        assertTrue(allowed(2225, "", "", ""));
    }

    @Test
    public void limits() {
        assertFalse(allowed(786, "1.21.100", "", ""));
        assertTrue(allowed(827, "1.21.100", "", ""));
        assertFalse(allowed(2225, "", "26.52", ""));
        assertTrue(allowed(2225, "1.21.70", "1.26.63", ""));
    }

    @Test
    public void disabled() {
        assertFalse(allowed(827, "", "", "786, 1.21.100"));
        assertFalse(allowed(786, "", "", "786, 1.21.100"));
        assertFalse(allowed(2225, "", "", "26.63"));
    }
}
