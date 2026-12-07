package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import org.jspecify.annotations.Nullable;

final class GsonHacks {
   private GsonHacks() {
   }

   static boolean isNullOrEmpty(@Nullable final JsonElement element) {
      return element == null
         || element.isJsonNull()
         || element.isJsonArray() && element.getAsJsonArray().size() == 0
         || element.isJsonObject() && element.getAsJsonObject().entrySet().isEmpty();
   }

   static boolean readBoolean(final JsonReader in) throws IOException {
      JsonToken peek = in.peek();

      return switch (peek) {
         case null, default -> throw new JsonParseException("Token of type " + peek + " cannot be interpreted as a boolean");
         case BOOLEAN -> in.nextBoolean();
         case STRING -> Boolean.parseBoolean(in.nextString());
         case NUMBER -> in.nextString().equals("1");
      };
   }

   static String readString(final JsonReader in) throws IOException {
      JsonToken peek = in.peek();

      return switch (peek) {
         case null, default -> throw new JsonParseException("Token of type " + peek + " cannot be interpreted as a string");
         case STRING, NUMBER -> in.nextString();
         case BOOLEAN -> String.valueOf(in.nextBoolean());
      };
   }
}
