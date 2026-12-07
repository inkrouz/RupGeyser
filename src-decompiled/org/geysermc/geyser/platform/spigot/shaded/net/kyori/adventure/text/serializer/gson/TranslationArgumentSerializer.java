package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Objects;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ComponentLike;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslationArgument;

final class TranslationArgumentSerializer extends TypeAdapter<TranslationArgument> {
   private final Gson gson;

   static TypeAdapter<TranslationArgument> create(final Gson gson) {
      return new TranslationArgumentSerializer(gson).nullSafe();
   }

   private TranslationArgumentSerializer(final Gson gson) {
      this.gson = gson;
   }

   public void write(final JsonWriter out, final TranslationArgument value) throws IOException {
      Object raw = value.value();
      Objects.requireNonNull(raw);
      switch (raw) {
         case Boolean b:
            out.value(b);
            break;
         case Number number:
            out.value(number);
            break;
         case Component ignored:
            this.gson.toJson(raw, SerializerFactory.COMPONENT_TYPE, out);
            break;
         default:
            throw new IllegalStateException("Unable to serialize translatable argument of type " + raw.getClass() + ": " + raw);
      }
   }

   public TranslationArgument read(final JsonReader in) throws IOException {
      return switch (in.peek()) {
         case BOOLEAN -> TranslationArgument.bool(in.nextBoolean());
         case NUMBER -> TranslationArgument.numeric((Number)this.gson.fromJson(in, Number.class));
         default -> TranslationArgument.component((ComponentLike)this.gson.fromJson(in, SerializerFactory.COMPONENT_TYPE));
      };
   }
}
