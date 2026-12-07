package org.geysermc.geyser.registry.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.LevelEventType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.type.ParticleMapping;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ParticleType;

public class ParticleTypesRegistryLoader extends EffectRegistryLoader<Map<ParticleType, ParticleMapping>> {
   public Map<ParticleType, ParticleMapping> load(String input) {
      JsonObject particlesJson = this.loadFile(input);
      Map<ParticleType, ParticleMapping> particles = new Object2ObjectOpenHashMap<>();

      try {
         for (Entry<String, JsonElement> entry : particlesJson.entrySet()) {
            String key = entry.getKey().toUpperCase(Locale.ROOT);
            JsonElement bedrockId = entry.getValue().getAsJsonObject().get("bedrockId");
            JsonElement eventType = entry.getValue().getAsJsonObject().get("eventType");
            if (eventType == null && bedrockId == null) {
               GeyserImpl.getInstance().getLogger().debug("Skipping particle mapping " + key + " because no Bedrock equivalent exists.");
            } else {
               LevelEventType type = null;
               if (eventType != null) {
                  try {
                     type = org.cloudburstmc.protocol.bedrock.data.ParticleType.valueOf(eventType.getAsString().toUpperCase(Locale.ROOT));
                  } catch (IllegalArgumentException var11) {
                     type = LevelEvent.valueOf(eventType.getAsString().toUpperCase(Locale.ROOT));
                  }
               }

               particles.put(ParticleType.valueOf(key), new ParticleMapping(type, bedrockId == null ? null : bedrockId.getAsString()));
            }
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      }

      return particles;
   }
}
