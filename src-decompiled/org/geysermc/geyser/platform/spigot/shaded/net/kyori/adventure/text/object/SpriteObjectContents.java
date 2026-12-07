package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;

public sealed interface SpriteObjectContents extends ObjectContents permits SpriteObjectContentsImpl {
   Key DEFAULT_ATLAS = Key.key("minecraft:blocks");

   Key atlas();

   Key sprite();
}
