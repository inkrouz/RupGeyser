package org.geysermc.geyser.registry.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Map.Entry;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.translator.level.event.LevelEventTranslator;
import org.geysermc.geyser.translator.level.event.PlaySoundEventTranslator;
import org.geysermc.geyser.translator.level.event.SoundEventEventTranslator;
import org.geysermc.geyser.translator.level.event.SoundLevelEventTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEventType;

public class SoundEventsRegistryLoader extends EffectRegistryLoader<Map<LevelEvent, LevelEventTranslator>> {
   public Map<LevelEvent, LevelEventTranslator> load(String input) {
      this.loadFile(input);
      JsonObject effectsJson = this.loadFile(input);
      Map<LevelEvent, LevelEventTranslator> soundEffects = new Object2ObjectOpenHashMap<>();

      for (Entry<String, JsonElement> entry : effectsJson.entrySet()) {
         JsonObject node = entry.getValue().getAsJsonObject();

         try {
            String type = node.get("type").getAsString();
            LevelEvent javaEffect = null;
            LevelEventTranslator transformer = null;
            switch (type) {
               case "soundLevel":
                  javaEffect = LevelEventType.valueOf(entry.getKey());
                  org.cloudburstmc.protocol.bedrock.data.LevelEventType levelEventType = org.cloudburstmc.protocol.bedrock.data.LevelEvent.valueOf(
                     node.get("name").getAsString()
                  );
                  int data = node.has("data") ? node.get("data").getAsInt() : 0;
                  transformer = new SoundLevelEventTranslator(levelEventType, data);
                  break;
               case "soundEvent":
                  javaEffect = LevelEventType.valueOf(entry.getKey());
                  SoundEvent soundEvent = SoundEvent.valueOf(node.get("name").getAsString());
                  String identifier = node.has("identifier") ? node.get("identifier").getAsString() : "";
                  int extraData = node.has("extraData") ? node.get("extraData").getAsInt() : -1;
                  transformer = new SoundEventEventTranslator(soundEvent, identifier, extraData);
                  break;
               case "playSound":
                  javaEffect = LevelEventType.valueOf(entry.getKey());
                  String name = node.get("name").getAsString();
                  float volume = node.has("volume") ? node.get("volume").getAsFloat() : 1.0F;
                  boolean pitchSub = node.has("pitch_sub") && node.get("pitch_sub").getAsBoolean();
                  float pitchMul = node.has("pitch_mul") ? node.get("pitch_mul").getAsFloat() : 1.0F;
                  float pitchAdd = node.has("pitch_add") ? node.get("pitch_add").getAsFloat() : 0.0F;
                  boolean relative = !node.has("relative") || node.get("relative").getAsBoolean();
                  transformer = new PlaySoundEventTranslator(name, volume, pitchSub, pitchMul, pitchAdd, relative);
            }

            if (javaEffect != null) {
               soundEffects.put(javaEffect, transformer);
            }
         } catch (Exception var18) {
            GeyserImpl.getInstance().getLogger().warning("Failed to map sound effect " + entry.getKey() + " : " + var18);
         }
      }

      return soundEffects;
   }
}
