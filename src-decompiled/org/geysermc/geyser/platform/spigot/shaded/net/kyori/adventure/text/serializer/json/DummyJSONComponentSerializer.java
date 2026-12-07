package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json;

import java.util.function.Consumer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jspecify.annotations.Nullable;

final class DummyJSONComponentSerializer implements JSONComponentSerializer {
   static final JSONComponentSerializer INSTANCE = new DummyJSONComponentSerializer();
   private static final String UNSUPPORTED_MESSAGE = "No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?";

   public Component deserialize(final String input) {
      throw new UnsupportedOperationException(
         "No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?"
      );
   }

   public String serialize(final Component component) {
      throw new UnsupportedOperationException(
         "No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?"
      );
   }

   static final class BuilderImpl implements JSONComponentSerializer.Builder {
      @Override
      public JSONComponentSerializer.Builder options(final OptionState flags) {
         return this;
      }

      @Override
      public JSONComponentSerializer.Builder editOptions(final Consumer<OptionState.Builder> optionEditor) {
         return this;
      }

      @Override
      public JSONComponentSerializer.Builder legacyHoverEventSerializer(@Nullable final LegacyHoverEventSerializer serializer) {
         return this;
      }

      @Override
      public JSONComponentSerializer build() {
         return DummyJSONComponentSerializer.INSTANCE;
      }
   }
}
