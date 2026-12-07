package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json;

import java.util.function.Consumer;
import java.util.function.Supplier;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.ComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.PlatformAPI;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface JSONComponentSerializer extends ComponentSerializer<Component, Component, String> {
   static JSONComponentSerializer json() {
      return JSONComponentSerializerAccessor.Instances.INSTANCE;
   }

   static JSONComponentSerializer.Builder builder() {
      return JSONComponentSerializerAccessor.Instances.BUILDER_SUPPLIER.get();
   }

   public interface Builder {
      JSONComponentSerializer.Builder options(final OptionState flags);

      JSONComponentSerializer.Builder editOptions(final Consumer<OptionState.Builder> optionEditor);

      JSONComponentSerializer.Builder legacyHoverEventSerializer(@Nullable final LegacyHoverEventSerializer serializer);

      JSONComponentSerializer build();
   }

   @PlatformAPI
   @Internal
   public interface Provider {
      @PlatformAPI
      @Internal
      JSONComponentSerializer instance();

      @PlatformAPI
      @Internal
      Supplier<JSONComponentSerializer.Builder> builder();
   }
}
