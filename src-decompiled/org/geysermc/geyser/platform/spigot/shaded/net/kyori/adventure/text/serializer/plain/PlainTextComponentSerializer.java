package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.plain;

import java.util.function.Consumer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.builder.AbstractBuilder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TextComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.flattener.ComponentFlattener;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.ComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.PlatformAPI;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface PlainTextComponentSerializer extends ComponentSerializer<Component, TextComponent, String> {
   static PlainTextComponentSerializer plainText() {
      return PlainTextComponentSerializerImpl.Instances.INSTANCE;
   }

   static PlainTextComponentSerializer.Builder builder() {
      return new PlainTextComponentSerializerImpl.BuilderImpl();
   }

   default TextComponent deserialize(final String input) {
      return Component.text(input);
   }

   default String serialize(final Component component) {
      StringBuilder sb = new StringBuilder();
      this.serialize(sb, component);
      return sb.toString();
   }

   void serialize(final StringBuilder sb, final Component component);

   PlainTextComponentSerializer.Builder toBuilder();

   public interface Builder extends AbstractBuilder<PlainTextComponentSerializer> {
      PlainTextComponentSerializer.Builder flattener(final ComponentFlattener flattener);
   }

   @PlatformAPI
   @Internal
   public interface Provider {
      @PlatformAPI
      @Internal
      PlainTextComponentSerializer plainTextSimple();

      @PlatformAPI
      @Internal
      Consumer<PlainTextComponentSerializer.Builder> plainText();
   }
}
