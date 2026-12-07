package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.sound;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

record SoundStopImpl(@Nullable Key sound, @Nullable Sound.Source source) implements SoundStop {
   static final SoundStopImpl ALL = new SoundStopImpl(null, null);
}
