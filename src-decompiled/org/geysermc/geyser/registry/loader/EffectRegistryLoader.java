package org.geysermc.geyser.registry.loader;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import org.geysermc.geyser.GeyserImpl;

public abstract class EffectRegistryLoader<T> implements RegistryLoader<String, T> {
   public JsonObject loadFile(String input) {
      try {
         JsonObject var4;
         try (
            InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input);
            InputStreamReader reader = new InputStreamReader(stream);
         ) {
            var4 = new JsonParser().parse(reader).getAsJsonObject();
         }

         return var4;
      } catch (Exception var10) {
         throw new AssertionError("Unable to load registrations for " + input, var10);
      }
   }
}
