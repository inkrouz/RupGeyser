package org.geysermc.geyser.util;

import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.SoundMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.Sound;

public final class SoundUtils {
   @Nullable
   public static SoundEvent toSoundEvent(String sound) {
      try {
         return SoundEvent.valueOf(sound.toUpperCase(Locale.ROOT).replace(".", "_"));
      } catch (Exception var2) {
         return null;
      }
   }

   public static String translatePlaySound(String javaIdentifier) {
      String soundIdentifier = removeMinecraftNamespace(javaIdentifier);
      SoundMapping soundMapping = Registries.SOUNDS.get(soundIdentifier);
      if (soundMapping != null && soundMapping.playsound() != null) {
         return soundMapping.playsound();
      } else {
         GeyserImpl.getInstance().getLogger().debug("[PlaySound] Defaulting to sound server gave us for " + javaIdentifier);
         return soundIdentifier;
      }
   }

   private static String removeMinecraftNamespace(String identifier) {
      return identifier.startsWith("minecraft:") ? identifier.substring("minecraft:".length()) : identifier;
   }

   private static void playSound(GeyserSession session, String bedrockName, Vector3f position, float volume, float pitch) {
      PlaySoundPacket playSoundPacket = new PlaySoundPacket();
      playSoundPacket.setSound(bedrockName);
      playSoundPacket.setPosition(position);
      playSoundPacket.setVolume(volume);
      playSoundPacket.setPitch(pitch);
      session.sendUpstreamPacket(playSoundPacket);
   }

   public static void playSound(GeyserSession session, Sound javaSound, Vector3f position, float volume, float pitch) {
      String soundIdentifier = removeMinecraftNamespace(javaSound.getName());
      SoundMapping soundMapping = Registries.SOUNDS.get(soundIdentifier);
      if (soundMapping == null) {
         session.getGeyser().getLogger().debug("[Builtin] Sound mapping for " + soundIdentifier + " not found; assuming custom.");
         playSound(session, soundIdentifier, position, volume, pitch);
      } else if (soundMapping.playsound() != null) {
         playSound(session, soundMapping.playsound(), position, volume, pitch * soundMapping.pitchAdjust());
      } else if (soundMapping.levelEvent()) {
         LevelEventPacket levelEventPacket = new LevelEventPacket();
         levelEventPacket.setPosition(position);
         levelEventPacket.setData(0);
         levelEventPacket.setType(LevelEvent.valueOf(soundMapping.bedrock()));
         session.sendUpstreamPacket(levelEventPacket);
      } else {
         LevelSoundEventPacket soundPacket = new LevelSoundEventPacket();
         SoundEvent sound = toSoundEvent(soundMapping.bedrock());
         if (sound == null) {
            sound = toSoundEvent(soundIdentifier);
         }

         if (sound == null) {
            session.getGeyser()
               .getLogger()
               .debug(
                  "[Builtin] Sound for original '"
                     + soundIdentifier
                     + "' to mappings '"
                     + soundMapping.bedrock()
                     + "' was not a playable level sound, or has yet to be mapped to an enum in SoundEvent."
               );
         } else {
            soundPacket.setSound(sound);
            soundPacket.setPosition(position);
            soundPacket.setIdentifier(soundMapping.identifier());
            if (sound == SoundEvent.NOTE) {
               soundPacket.setExtraData(soundMapping.extraData() + (int)Math.round(Math.log10((double)pitch) / Math.log10(2.0) * 12.0) + 12);
            } else if (sound == SoundEvent.PLACE && soundMapping.extraData() == -1) {
               if (!soundMapping.identifier().equals(":")) {
                  int javaId = BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.get().getOrDefault(soundMapping.identifier(), 0);
                  soundPacket.setExtraData(session.getBlockMappings().getBedrockBlockId(javaId));
               } else {
                  session.getGeyser().getLogger().debug("PLACE sound mapping identifier was invalid! Please report: " + soundMapping);
               }

               soundPacket.setIdentifier(":");
            } else {
               soundPacket.setExtraData(soundMapping.extraData());
            }

            soundPacket.setBabySound(false);
            soundPacket.setRelativeVolumeDisabled(false);
            session.sendUpstreamPacket(soundPacket);
         }
      }
   }

   public static String readSoundEvent(NbtMap data, String context) {
      Object soundEventObject = data.get("sound_event");
      String soundEvent;
      if (soundEventObject instanceof NbtMap map) {
         soundEvent = map.getString("sound_id");
      } else if (soundEventObject instanceof String string) {
         soundEvent = string;
      } else {
         soundEvent = "";
         GeyserImpl.getInstance()
            .getLogger()
            .debug("Sound event for " + context + " was of an unexpected type! Expected string or NBT map, got " + soundEventObject);
      }

      return soundEvent;
   }

   private SoundUtils() {
   }
}
