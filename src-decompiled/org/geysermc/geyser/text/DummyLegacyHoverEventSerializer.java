package org.geysermc.geyser.text;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.HoverEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.Codec;

public final class DummyLegacyHoverEventSerializer implements LegacyHoverEventSerializer {
   private final HoverEvent.ShowEntity dummyShowEntity = HoverEvent.ShowEntity.showEntity(
      Key.key("geysermc", "dummyshowitem"), UUID.nameUUIDFromBytes("entitiesareprettyneat".getBytes(StandardCharsets.UTF_8))
   );
   private final HoverEvent.ShowItem dummyShowItem = HoverEvent.ShowItem.showItem(Key.key("geysermc", "dummyshowentity"), 0);

   @NonNull
   @Override
   public HoverEvent.ShowItem deserializeShowItem(@NonNull Component input) {
      return this.dummyShowItem;
   }

   @NonNull
   @Override
   public HoverEvent.ShowEntity deserializeShowEntity(@NonNull Component input, Codec.Decoder<Component, String, ? extends RuntimeException> componentDecoder) {
      return this.dummyShowEntity;
   }

   @NonNull
   @Override
   public Component serializeShowItem(@NonNull HoverEvent.ShowItem input) {
      return Component.empty();
   }

   @NonNull
   @Override
   public Component serializeShowEntity(@NonNull HoverEvent.ShowEntity input, Codec.Encoder<Component, String, ? extends RuntimeException> componentEncoder) {
      return Component.empty();
   }
}
