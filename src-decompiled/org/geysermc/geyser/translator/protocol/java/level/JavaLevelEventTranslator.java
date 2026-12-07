package org.geysermc.geyser.translator.protocol.java.level;

import java.util.Collections;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.ParticleType;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundUpdateSoundDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventGenericPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.cloudburstmc.protocol.bedrock.packet.RecordStartedPacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnParticleEffectPacket;
import org.cloudburstmc.protocol.bedrock.packet.StopSoundPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket.Type;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.level.JukeboxSong;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.SoundMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.level.event.LevelEventTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.geyser.util.SoundUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.BonemealGrowEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.BreakBlockEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.BreakPotionEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.ComposterEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.DragonFireballEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEventType;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.RecordEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.SculkBlockChargeEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.SmokeEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.TrialSpawnerDetectEventData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.UnknownLevelEventData;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;

@Translator(
   packet = ClientboundLevelEventPacket.class
)
public class JavaLevelEventTranslator extends PacketTranslator<ClientboundLevelEventPacket> {
   public void translate(GeyserSession session, ClientboundLevelEventPacket packet) {
      if (packet.getEvent() instanceof LevelEventType levelEvent) {
         if (levelEvent == LevelEventType.SOUND_PLAY_JUKEBOX_SONG) {
            RecordEventData recordEventData = (RecordEventData)packet.getData();
            JukeboxSong jukeboxSong = session.getRegistryCache().registry(JavaRegistries.JUKEBOX_SONG).byId(recordEventData.getRecordId());
            if (jukeboxSong != null) {
               Vector3i origin = packet.getPosition();
               Vector3f pos = Vector3f.from((float)origin.getX() + 0.5F, (float)origin.getY() + 0.5F, (float)origin.getZ() + 0.5F);
               SoundMapping mapping = Registries.SOUNDS.get(jukeboxSong.soundEvent().replace("minecraft:", ""));
               SoundEvent soundEvent = null;
               if (mapping != null) {
                  String bedrock = mapping.bedrock();
                  if (bedrock != null && !bedrock.isEmpty()) {
                     soundEvent = SoundUtils.toSoundEvent(bedrock);
                  }
               }

               if (GameProtocol.is26_50orHigher(session.protocolVersion())) {
                  String bedrockSound = SoundUtils.translatePlaySound(jukeboxSong.soundEvent());
                  long id = session.getWorldCache().addPlayingRecord(packet.getPosition());
                  PlaySoundPacket playSoundPacket = new PlaySoundPacket();
                  playSoundPacket.setServerSoundHandle(id);
                  playSoundPacket.setPosition(pos);
                  playSoundPacket.setSound(bedrockSound);
                  playSoundPacket.setPitch(1.0F);
                  playSoundPacket.setVolume(4.0F);
                  session.sendUpstreamPacket(playSoundPacket);
                  RecordStartedPacket recordStartedPacket = new RecordStartedPacket();
                  recordStartedPacket.setBlockPos(origin);
                  recordStartedPacket.setServerSoundHandle(id);
                  session.sendUpstreamPacket(recordStartedPacket);
               } else if (soundEvent != null) {
                  LevelSoundEventPacket levelSoundEvent = new LevelSoundEventPacket();
                  levelSoundEvent.setIdentifier("");
                  levelSoundEvent.setSound(soundEvent);
                  levelSoundEvent.setPosition(pos);
                  levelSoundEvent.setRelativeVolumeDisabled(packet.isBroadcast());
                  levelSoundEvent.setExtraData(-1);
                  levelSoundEvent.setBabySound(false);
                  session.sendUpstreamPacket(levelSoundEvent);
               } else {
                  String bedrockSound = SoundUtils.translatePlaySound(jukeboxSong.soundEvent());
                  PlaySoundPacket playSoundPacket = new PlaySoundPacket();
                  playSoundPacket.setPosition(pos);
                  playSoundPacket.setSound(bedrockSound);
                  playSoundPacket.setPitch(1.0F);
                  playSoundPacket.setVolume(4.0F);
                  session.sendUpstreamPacket(playSoundPacket);
                  session.getWorldCache().addActiveRecord(origin, bedrockSound);
               }

               TextPacket textPacket = new TextPacket();
               textPacket.setType(Type.JUKEBOX_POPUP);
               textPacket.setNeedsTranslation(true);
               textPacket.setXuid("");
               textPacket.setPlatformChatId("");
               textPacket.setSourceName(null);
               textPacket.setMessage("record.nowPlaying");
               textPacket.setParameters(Collections.singletonList(jukeboxSong.description()));
               session.sendUpstreamPacket(textPacket);
            }
         } else {
            LevelEventTranslator transformer = Registries.SOUND_LEVEL_EVENTS.get(packet.getEvent());
            if (transformer != null) {
               transformer.translate(session, packet);
            } else {
               Vector3i originx = packet.getPosition();
               Vector3f posx = Vector3f.from((float)originx.getX() + 0.5F, (float)originx.getY() + 0.5F, (float)originx.getZ() + 0.5F);
               LevelEventPacket effectPacket = new LevelEventPacket();
               effectPacket.setPosition(posx);
               effectPacket.setData(0);
               switch (levelEvent) {
                  case PARTICLES_AND_SOUND_BRUSH_BLOCK_COMPLETE:
                     effectPacket.setType(ParticleType.BRUSH_DUST);
                     session.playSoundEvent(SoundEvent.BRUSH_COMPLETED, posx);
                     break;
                  case COMPOSTER_FILL:
                     effectPacket.setType(LevelEvent.PARTICLE_CROP_GROWTH);
                     ComposterEventData composterEventData = (ComposterEventData)packet.getData();
                     LevelSoundEventPacket soundEventPacketx = new LevelSoundEventPacket();
                     switch (composterEventData) {
                        case FILL:
                           soundEventPacketx.setSound(SoundEvent.COMPOSTER_FILL);
                           break;
                        case FILL_SUCCESS:
                           soundEventPacketx.setSound(SoundEvent.COMPOSTER_FILL_LAYER);
                     }

                     soundEventPacketx.setPosition(posx);
                     soundEventPacketx.setIdentifier("");
                     soundEventPacketx.setExtraData(-1);
                     soundEventPacketx.setBabySound(false);
                     soundEventPacketx.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacketx);
                     break;
                  case LAVA_FIZZ: {
                     effectPacket.setType(LevelEvent.PARTICLE_EVAPORATE);
                     effectPacket.setPosition(posx.add(-0.5F, 0.7F, -0.5F));
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.EXTINGUISH_FIRE);
                     soundEventPacket.setPosition(posx);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     break;
                  }
                  case REDSTONE_TORCH_BURNOUT: {
                     effectPacket.setType(LevelEvent.PARTICLE_EVAPORATE);
                     effectPacket.setPosition(posx.add(-0.5F, 0.0F, -0.5F));
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.EXTINGUISH_FIRE);
                     soundEventPacket.setPosition(posx);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     break;
                  }
                  case END_PORTAL_FRAME_FILL: {
                     effectPacket.setType(LevelEvent.PARTICLE_EVAPORATE);
                     effectPacket.setPosition(posx.add(-0.5F, 0.3125F, -0.5F));
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.BLOCK_END_PORTAL_FRAME_FILL);
                     soundEventPacket.setPosition(posx);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     break;
                  }
                  case PARTICLES_SHOOT_SMOKE:
                  case PARTICLES_SHOOT_WHITE_SMOKE:
                     if (levelEvent == LevelEventType.PARTICLES_SHOOT_SMOKE) {
                        effectPacket.setType(LevelEvent.PARTICLE_SHOOT);
                     } else {
                        effectPacket.setType(LevelEvent.PARTICLE_SHOOT_WHITE_SMOKE);
                     }

                     SmokeEventData smokeEventData = (SmokeEventData)packet.getData();
                     int data = 0;
                     switch (smokeEventData.getDirection()) {
                        case DOWN:
                           data = 4;
                           posx = posx.add(0.0F, -0.9F, 0.0F);
                           break;
                        case UP:
                           data = 4;
                           posx = posx.add(0.0F, 0.5F, 0.0F);
                           break;
                        case NORTH:
                           data = 1;
                           posx = posx.add(0.0F, -0.2F, -0.7F);
                           break;
                        case SOUTH:
                           data = 7;
                           posx = posx.add(0.0F, -0.2F, 0.7F);
                           break;
                        case WEST:
                           data = 3;
                           posx = posx.add(-0.7F, -0.2F, 0.0F);
                           break;
                        case EAST:
                           data = 5;
                           posx = posx.add(0.7F, -0.2F, 0.0F);
                     }

                     effectPacket.setPosition(posx);
                     effectPacket.setData(data);
                     break;
                  case PARTICLES_DESTROY_BLOCK:
                     effectPacket.setType(LevelEvent.PARTICLE_DESTROY_BLOCK);
                     BreakBlockEventData breakBlockEventData = (BreakBlockEventData)packet.getData();
                     effectPacket.setData(session.getBlockMappings().getBedrockBlockId(breakBlockEventData.getBlockState()));
                     break;
                  case PARTICLES_SPELL_POTION_SPLASH:
                  case PARTICLES_INSTANT_POTION_SPLASH: {
                     effectPacket.setType(LevelEvent.PARTICLE_POTION_SPLASH);
                     effectPacket.setPosition(posx.add(0.0F, -0.5F, 0.0F));
                     BreakPotionEventData splashPotionData = (BreakPotionEventData)packet.getData();
                     effectPacket.setData(splashPotionData.getPotionId());
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.GLASS);
                     soundEventPacket.setPosition(posx);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     break;
                  }
                  case PARTICLES_EYE_OF_ENDER_DEATH:
                     effectPacket.setType(LevelEvent.PARTICLE_EYE_OF_ENDER_DEATH);
                     break;
                  case PARTICLES_MOBBLOCK_SPAWN:
                     effectPacket.setType(LevelEvent.PARTICLE_MOB_BLOCK_SPAWN);
                     break;
                  case PARTICLES_AND_SOUND_PLANT_GROWTH:
                     effectPacket.setType(LevelEvent.PARTICLE_CROP_GROWTH);
                     BonemealGrowEventData growEventData = (BonemealGrowEventData)packet.getData();
                     effectPacket.setData(growEventData.getParticleCount());
                     break;
                  case PARTICLES_EGG_CRACK:
                     effectPacket.setType(ParticleType.VILLAGER_HAPPY);
                     break;
                  case PARTICLES_DRAGON_FIREBALL_SPLASH:
                     effectPacket.setType(LevelEvent.PARTICLE_EYE_OF_ENDER_DEATH);
                     DragonFireballEventData fireballEventData = (DragonFireballEventData)packet.getData();
                     if (fireballEventData == DragonFireballEventData.HAS_SOUND) {
                        LevelSoundEventPacket soundEventPacketx = new LevelSoundEventPacket();
                        soundEventPacketx.setSound(SoundEvent.EXPLODE);
                        soundEventPacketx.setPosition(posx);
                        soundEventPacketx.setIdentifier("");
                        soundEventPacketx.setExtraData(-1);
                        soundEventPacketx.setBabySound(false);
                        soundEventPacketx.setRelativeVolumeDisabled(false);
                        session.sendUpstreamPacket(soundEventPacketx);
                     }
                     break;
                  case PARTICLES_DRAGON_BLOCK_BREAK:
                     effectPacket.setType(ParticleType.DRAGON_DESTROY_BLOCK);
                     break;
                  case PARTICLES_WATER_EVAPORATING:
                     effectPacket.setType(LevelEvent.PARTICLE_EVAPORATE_WATER);
                     effectPacket.setPosition(posx.add(-0.5F, 0.5F, -0.5F));
                     break;
                  case ANIMATION_END_GATEWAY_SPAWN: {
                     effectPacket.setType(LevelEvent.PARTICLE_EXPLOSION);
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.EXPLODE);
                     soundEventPacket.setPosition(posx);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     break;
                  }
                  case ANIMATION_SPAWN_COBWEB:
                     effectPacket.setType(LevelEvent.ANIMATION_SPAWN_COBWEB);
                     break;
                  case ANIMATION_VAULT_ACTIVATE:
                     effectPacket.setType(LevelEvent.ANIMATION_VAULT_ACTIVATE);
                     break;
                  case ANIMATION_VAULT_DEACTIVATE:
                     effectPacket.setType(LevelEvent.ANIMATION_VAULT_DEACTIVATE);
                     break;
                  case ANIMATION_VAULT_EJECT_ITEM:
                     effectPacket.setType(LevelEvent.ANIMATION_VAULT_EJECT_ITEM);
                     break;
                  case ANIMATION_TRIAL_SPAWNER_EJECT_ITEM: {
                     Random random = ThreadLocalRandom.current();
                     PlaySoundPacket playSoundPacket = new PlaySoundPacket();
                     playSoundPacket.setSound("trial_spawner.eject_item");
                     playSoundPacket.setPosition(posx);
                     playSoundPacket.setVolume(1.0F);
                     playSoundPacket.setPitch(0.8F + random.nextFloat() * 0.3F);
                     session.sendUpstreamPacket(playSoundPacket);
                     return;
                  }
                  case DRIPSTONE_DRIP:
                     effectPacket.setType(LevelEvent.PARTICLE_DRIPSTONE_DRIP);
                     break;
                  case PARTICLES_ELECTRIC_SPARK:
                     effectPacket.setType(LevelEvent.PARTICLE_ELECTRIC_SPARK);
                     break;
                  case PARTICLES_AND_SOUND_WAX_ON:
                     effectPacket.setType(LevelEvent.PARTICLE_WAX_ON);
                     break;
                  case PARTICLES_WAX_OFF:
                     effectPacket.setType(LevelEvent.PARTICLE_WAX_OFF);
                     break;
                  case PARTICLES_SCRAPE:
                     effectPacket.setType(LevelEvent.PARTICLE_SCRAPE);
                     break;
                  case PARTICLES_SCULK_CHARGE: {
                     SculkBlockChargeEventData eventData = (SculkBlockChargeEventData)packet.getData();
                     LevelEventGenericPacket levelEventPacket = new LevelEventGenericPacket();
                     if (eventData.getCharge() > 0) {
                        levelEventPacket.setType(LevelEvent.SCULK_CHARGE);
                        levelEventPacket.setTag(
                           NbtMap.builder()
                              .putInt("x", packet.getPosition().getX())
                              .putInt("y", packet.getPosition().getY())
                              .putInt("z", packet.getPosition().getZ())
                              .putShort("charge", (short)eventData.getCharge())
                              .putShort("facing", this.encodeFacing(eventData.getBlockFaces()))
                              .build()
                        );
                     } else {
                        levelEventPacket.setType(LevelEvent.SCULK_CHARGE_POP);
                        levelEventPacket.setTag(
                           NbtMap.builder()
                              .putInt("x", packet.getPosition().getX())
                              .putInt("y", packet.getPosition().getY())
                              .putInt("z", packet.getPosition().getZ())
                              .build()
                        );
                     }

                     session.sendUpstreamPacket(levelEventPacket);
                     return;
                  }
                  case PARTICLES_SCULK_SHRIEK: {
                     LevelEventGenericPacket levelEventPacket = new LevelEventGenericPacket();
                     levelEventPacket.setType(LevelEvent.PARTICLE_SCULK_SHRIEK);
                     levelEventPacket.setTag(
                        NbtMap.builder()
                           .putInt("originX", packet.getPosition().getX())
                           .putInt("originY", packet.getPosition().getY())
                           .putInt("originZ", packet.getPosition().getZ())
                           .build()
                     );
                     session.sendUpstreamPacket(levelEventPacket);
                     LevelSoundEventPacket soundEventPacket = new LevelSoundEventPacket();
                     soundEventPacket.setSound(SoundEvent.SCULK_SHRIEKER_SHRIEK);
                     soundEventPacket.setPosition(packet.getPosition().toFloat());
                     soundEventPacket.setExtraData(-1);
                     soundEventPacket.setIdentifier("");
                     soundEventPacket.setBabySound(false);
                     soundEventPacket.setRelativeVolumeDisabled(false);
                     session.sendUpstreamPacket(soundEventPacket);
                     return;
                  }
                  case PARTICLES_TRIAL_SPAWNER_DETECT_PLAYER: {
                     TrialSpawnerDetectEventData eventData = (TrialSpawnerDetectEventData)packet.getData();
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_DETECTION);
                     effectPacket.setPosition(posx.sub(0.5F, 0.75F, 0.5F));
                     effectPacket.setData(eventData.getDetectedPlayers());
                     break;
                  }
                  case PARTICLES_TRIAL_SPAWNER_DETECT_PLAYER_OMINOUS:
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_DETECTION_CHARGED);
                     effectPacket.setPosition(posx.sub(0.5F, 0.75F, 0.5F));
                     spawnOminousTrialSpawnerParticles(session, posx);
                     break;
                  case PARTICLES_TRIAL_SPAWNER_BECOME_OMINOUS:
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_BECOME_CHARGED);
                     effectPacket.setPosition(posx.sub(0.5F, 0.5F, 0.5F));
                     spawnOminousTrialSpawnerParticles(session, posx);
                     break;
                  case PARTICLES_TRIAL_SPAWNER_SPAWN_MOB_AT: {
                     UnknownLevelEventData eventData = (UnknownLevelEventData)packet.getData();
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_SPAWNING);
                     effectPacket.setData(eventData.getData());
                     break;
                  }
                  case PARTICLES_TRIAL_SPAWNER_SPAWN: {
                     UnknownLevelEventData eventData = (UnknownLevelEventData)packet.getData();
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_SPAWNING);
                     effectPacket.setData(eventData.getData());
                     Random random = ThreadLocalRandom.current();
                     PlaySoundPacket playSoundPacket = new PlaySoundPacket();
                     playSoundPacket.setSound("trial_spawner.spawn_mob");
                     playSoundPacket.setPosition(posx);
                     playSoundPacket.setVolume(1.0F);
                     playSoundPacket.setPitch(0.8F + random.nextFloat() * 0.3F);
                     session.sendUpstreamPacket(playSoundPacket);
                     break;
                  }
                  case PARTICLES_TRIAL_SPAWNER_SPAWN_ITEM:
                     effectPacket.setType(LevelEvent.PARTICLE_TRIAL_SPAWNER_EJECTING);
                     break;
                  case SOUND_STOP_JUKEBOX_SONG:
                     if (GameProtocol.is26_50orHigher(session.protocolVersion())) {
                        Long id = session.getWorldCache().removePlayingRecord(originx);
                        if (id != null) {
                           ClientboundUpdateSoundDataPacket updateSoundDataPacket = new ClientboundUpdateSoundDataPacket();
                           updateSoundDataPacket.setServerSoundHandle(id);
                           session.sendUpstreamPacket(updateSoundDataPacket);
                        }
                     } else {
                        String bedrockSound = session.getWorldCache().removeActiveRecord(originx);
                        if (bedrockSound == null) {
                           LevelSoundEventPacket levelSoundEvent = new LevelSoundEventPacket();
                           levelSoundEvent.setIdentifier("");
                           levelSoundEvent.setSound(SoundEvent.STOP_RECORD);
                           levelSoundEvent.setPosition(posx);
                           levelSoundEvent.setRelativeVolumeDisabled(false);
                           levelSoundEvent.setExtraData(-1);
                           levelSoundEvent.setBabySound(false);
                           session.sendUpstreamPacket(levelSoundEvent);
                        } else {
                           StopSoundPacket stopSound = new StopSoundPacket();
                           stopSound.setSoundName(bedrockSound);
                           session.sendUpstreamPacket(stopSound);
                        }
                     }

                     return;
                  default:
                     GeyserImpl.getInstance().getLogger().debug("Unhandled level event: " + packet.getEvent());
                     return;
               }

               session.sendUpstreamPacket(effectPacket);
            }
         }
      }
   }

   private short encodeFacing(Set<Direction> blockFaces) {
      short facing = 0;
      if (blockFaces.contains(Direction.DOWN)) {
         facing = (short)(facing | 1);
      }

      if (blockFaces.contains(Direction.UP)) {
         facing = (short)(facing | 2);
      }

      if (blockFaces.contains(Direction.SOUTH)) {
         facing = (short)(facing | 4);
      }

      if (blockFaces.contains(Direction.WEST)) {
         facing = (short)(facing | 8);
      }

      if (blockFaces.contains(Direction.NORTH)) {
         facing = (short)(facing | 16);
      }

      if (blockFaces.contains(Direction.EAST)) {
         facing = (short)(facing | 32);
      }

      return facing;
   }

   private static void spawnOminousTrialSpawnerParticles(GeyserSession session, Vector3f pos) {
      int dimensionId = DimensionUtils.javaToBedrock(session);
      SpawnParticleEffectPacket stringPacket = new SpawnParticleEffectPacket();
      stringPacket.setIdentifier("minecraft:trial_spawner_detection_ominous");
      stringPacket.setDimensionId(dimensionId);
      stringPacket.setPosition(pos.sub(0.5F, 0.75F, 0.5F));
      stringPacket.setMolangVariablesJson(Optional.empty());
      stringPacket.setUniqueEntityId(-1L);
      session.sendUpstreamPacket(stringPacket);
   }
}
