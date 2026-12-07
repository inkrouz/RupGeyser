package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.util.Objects;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.DataComponentValue;

public sealed interface GsonDataComponentValue extends DataComponentValue permits GsonDataComponentValueImpl {
   static GsonDataComponentValue gsonDataComponentValue(final JsonElement data) {
      return (GsonDataComponentValue)(data instanceof JsonNull
         ? GsonDataComponentValueImpl.RemovedGsonComponentValueImpl.INSTANCE
         : new GsonDataComponentValueImpl(Objects.requireNonNull(data, "data")));
   }

   JsonElement element();
}
