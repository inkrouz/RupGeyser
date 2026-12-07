package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json;

import java.io.IOException;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.HoverEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.Codec;

public interface LegacyHoverEventSerializer {
   HoverEvent.ShowItem deserializeShowItem(Component input) throws IOException;

   Component serializeShowItem(HoverEvent.ShowItem input) throws IOException;

   HoverEvent.ShowEntity deserializeShowEntity(Component input, Codec.Decoder<Component, String, ? extends RuntimeException> componentDecoder) throws IOException;

   Component serializeShowEntity(HoverEvent.ShowEntity input, Codec.Encoder<Component, String, ? extends RuntimeException> componentEncoder) throws IOException;
}
