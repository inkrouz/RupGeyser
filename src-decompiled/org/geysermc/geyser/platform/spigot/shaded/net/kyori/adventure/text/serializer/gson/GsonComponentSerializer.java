package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.builder.AbstractBuilder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.PlatformAPI;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface GsonComponentSerializer extends JSONComponentSerializer {
   static GsonComponentSerializer gson() {
      return GsonComponentSerializerImpl.Instances.INSTANCE;
   }

   static GsonComponentSerializer colorDownsamplingGson() {
      return GsonComponentSerializerImpl.Instances.LEGACY_INSTANCE;
   }

   static GsonComponentSerializer.Builder builder() {
      return new GsonComponentSerializerImpl.BuilderImpl();
   }

   Gson serializer();

   UnaryOperator<GsonBuilder> populator();

   Component deserializeFromTree(final JsonElement input);

   JsonElement serializeToTree(final Component component);

   GsonComponentSerializer.Builder toBuilder();

   public interface Builder extends AbstractBuilder<GsonComponentSerializer>, JSONComponentSerializer.Builder {
      GsonComponentSerializer.Builder options(final OptionState flags);

      GsonComponentSerializer.Builder editOptions(final Consumer<OptionState.Builder> optionEditor);

      GsonComponentSerializer.Builder legacyHoverEventSerializer(@Nullable final LegacyHoverEventSerializer serializer);

      GsonComponentSerializer build();
   }

   @PlatformAPI
   @Internal
   public interface Provider {
      @PlatformAPI
      @Internal
      GsonComponentSerializer gson();

      @PlatformAPI
      @Internal
      GsonComponentSerializer gsonLegacy();

      @PlatformAPI
      @Internal
      Consumer<GsonComponentSerializer.Builder> builder();
   }
}
