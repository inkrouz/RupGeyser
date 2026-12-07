package org.geysermc.geyser.translator.protocol.java.level;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.ParticleType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventGenericPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.SpawnParticleEffectPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ParticleMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.BlockParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ColorParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.DustParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ItemParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.Particle;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.TrailParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.VibrationParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.BlockPositionSource;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.EntityPositionSource;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelParticlesPacket;

@Translator(
   packet = ClientboundLevelParticlesPacket.class
)
public class JavaLevelParticlesTranslator extends PacketTranslator<ClientboundLevelParticlesPacket> {
   private static final int MAX_PARTICLES = 100;

   public void translate(GeyserSession session, ClientboundLevelParticlesPacket packet) {
      Function<Vector3f, BedrockPacket> particleCreateFunction = createParticle(session, packet.getParticle());
      if (particleCreateFunction != null) {
         if (packet.getAmount() == 0) {
            Vector3f position = Vector3f.from(packet.getX(), packet.getY(), packet.getZ());
            session.sendUpstreamPacket(particleCreateFunction.apply(position));
         } else {
            Random random = ThreadLocalRandom.current();
            int amount = Math.min(100, packet.getAmount());

            for (int i = 0; i < amount; i++) {
               double offsetX = random.nextGaussian() * (double)packet.getOffsetX();
               double offsetY = random.nextGaussian() * (double)packet.getOffsetY();
               double offsetZ = random.nextGaussian() * (double)packet.getOffsetZ();
               Vector3f position = Vector3f.from(packet.getX() + offsetX, packet.getY() + offsetY, packet.getZ() + offsetZ);
               session.sendUpstreamPacket(particleCreateFunction.apply(position));
            }
         }
      } else {
         session.getGeyser().getLogger().debug("Unhandled particle packet: " + packet);
      }
   }

   @Nullable
   public static Function<Vector3f, BedrockPacket> createParticle(GeyserSession session, Particle particle) {
      switch (particle.getType()) {
         case BLOCK: {
            int blockState = session.getBlockMappings().getBedrockBlockId(((BlockParticleData)particle.getData()).getBlockState());
            return position -> {
               LevelEventPacket packet = new LevelEventPacket();
               packet.setType(LevelEvent.PARTICLE_CRACK_BLOCK);
               packet.setPosition(position);
               packet.setData(blockState);
               return packet;
            };
         }
         case FALLING_DUST: {
            int blockState = session.getBlockMappings().getBedrockBlockId(((BlockParticleData)particle.getData()).getBlockState());
            return position -> {
               LevelEventPacket packet = new LevelEventPacket();
               packet.setType(ParticleType.FALLING_DUST);
               packet.setData(blockState);
               packet.setPosition(position);
               return packet;
            };
         }
         case ITEM: {
            ItemStack javaItem = ((ItemParticleData)particle.getData()).getItemStack();
            ItemData bedrockItem = ItemTranslator.translateToBedrock(session, javaItem);
            int data = bedrockItem.getDefinition().getRuntimeId() << 16 | bedrockItem.getDamage();
            return position -> {
               LevelEventPacket packet = new LevelEventPacket();
               packet.setType(ParticleType.ICON_CRACK);
               packet.setData(data);
               packet.setPosition(position);
               return packet;
            };
         }
         case DUST:
         case DUST_COLOR_TRANSITION: {
            DustParticleData data = (DustParticleData)particle.getData();
            int rgbData = data.getColor();
            return position -> {
               LevelEventPacket packet = new LevelEventPacket();
               packet.setType(ParticleType.FALLING_DUST);
               packet.setData(rgbData);
               packet.setPosition(position);
               return packet;
            };
         }
         case VIBRATION: {
            VibrationParticleData data = (VibrationParticleData)particle.getData();
            Vector3f target;
            if (data.getPositionSource() instanceof BlockPositionSource blockPositionSource) {
               target = blockPositionSource.getPosition().toFloat().add(0.5F, 0.5F, 0.5F);
            } else {
               if (!(data.getPositionSource() instanceof EntityPositionSource entityPositionSource)) {
                  session.getGeyser().getLogger().debug("Unknown position source " + data.getPositionSource() + " for vibration particle.");
                  return null;
               }

               Entity entity = session.getEntityCache().getEntityByJavaId(entityPositionSource.getEntityId());
               if (entity == null) {
                  session.getGeyser()
                     .getLogger()
                     .debug("Unable to find entity with Java Id: " + entityPositionSource.getEntityId() + " for vibration particle.");
                  return null;
               }

               target = entity.bedrockPosition().up(entityPositionSource.getYOffset());
            }

            return position -> {
               LevelEventGenericPacket packet = new LevelEventGenericPacket();
               packet.setType(LevelEvent.PARTICLE_VIBRATION_SIGNAL);
               packet.setTag(
                  NbtMap.builder()
                     .putCompound("origin", buildVec3PositionTag(position))
                     .putCompound("target", buildVec3PositionTag(target))
                     .putFloat("speed", 20.0F)
                     .putFloat("timeToLive", (float)data.getArrivalTicks() / 20.0F)
                     .build()
               );
               return packet;
            };
         }
         case FIREWORK: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:sparkler_emitter");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(
                  Optional.of(
                     "[{ \"name\": \"variable.color\", \"value\": { \"type\": \"member_array\", \"value\": [{\"name\": \".r\", \"value\": { \"type\": \"float\", \"value\": 1.0}},{\"name\": \".g\", \"value\": {\"type\": \"float\", \"value\": 1.0}},{\"name\": \".b\", \"value\": {\"type\": \"float\", \"value\": 1.0}},{\"name\": \".a\", \"value\": {\"type\": \"float\", \"value\": 1.0}}]}}]"
                  )
               );
               return particlePacket;
            };
         }
         case TINTED_LEAVES: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            ColorParticleData data = (ColorParticleData)particle.getData();
            int rgbData = data.getColor();
            float red = (float)(rgbData >> 16 & 0xFF) / 255.0F;
            float green = (float)(rgbData >> 8 & 0xFF) / 255.0F;
            float blue = (float)(rgbData & 0xFF) / 255.0F;
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:biome_tinted_leaves_particle");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(Optional.of(colorMolang(red, green, blue)));
               return particlePacket;
            };
         }
         case GLOW: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:glow_particle");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(
                  Optional.of(ThreadLocalRandom.current().nextBoolean() ? colorMolang(0.6F, 1.0F, 0.8F) : colorMolang(0.08F, 0.4F, 0.4F))
               );
               return particlePacket;
            };
         }
         case WAX_ON: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:wax_particle");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(Optional.of(colorMolang(0.91F, 0.55F, 0.08F)));
               return particlePacket;
            };
         }
         case WAX_OFF: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:wax_particle");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(Optional.of(colorMolang(1.0F, 0.9F, 1.0F)));
               return particlePacket;
            };
         }
         case SCRAPE: {
            int dimensionId = DimensionUtils.javaToBedrock(session);
            return position -> {
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:wax_particle");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(
                  Optional.of(ThreadLocalRandom.current().nextBoolean() ? colorMolang(0.29F, 0.58F, 0.51F) : colorMolang(0.43F, 0.77F, 0.62F))
               );
               return particlePacket;
            };
         }
         case TRAIL: {
            TrailParticleData data = (TrailParticleData)particle.getData();
            int dimensionId = DimensionUtils.javaToBedrock(session);
            Vector3f target = data.target().toFloat();
            int rgbData = data.color();
            float red = (float)(rgbData >> 16 & 0xFF) / 255.0F;
            float green = (float)(rgbData >> 8 & 0xFF) / 255.0F;
            float blue = (float)(rgbData & 0xFF) / 255.0F;
            float lifetime = (float)Math.max(data.duration(), 1) / 20.0F;
            return position -> {
               Vector3f direction = target.sub(position);
               float distance = direction.length();
               Vector3f normalized = distance > 0.0F ? direction.div(distance) : Vector3f.ZERO;
               SpawnParticleEffectPacket particlePacket = new SpawnParticleEffectPacket();
               particlePacket.setIdentifier("minecraft:creaking_heart_trail");
               particlePacket.setDimensionId(dimensionId);
               particlePacket.setPosition(position);
               particlePacket.setMolangVariablesJson(
                  Optional.of(
                     "[{ \"name\": \"variable.direction\", \"value\": { \"type\": \"member_array\", \"value\": [{\"name\": \".x\", \"value\": { \"type\": \"float\", \"value\": "
                        + normalized.getX()
                        + "}},{\"name\": \".y\", \"value\": {\"type\": \"float\", \"value\": "
                        + normalized.getY()
                        + "}},{\"name\": \".z\", \"value\": {\"type\": \"float\", \"value\": "
                        + normalized.getZ()
                        + "}}]}},{ \"name\": \"variable.color\", \"value\": { \"type\": \"member_array\", \"value\": [{\"name\": \".r\", \"value\": { \"type\": \"float\", \"value\": "
                        + red
                        + "}},{\"name\": \".g\", \"value\": {\"type\": \"float\", \"value\": "
                        + green
                        + "}},{\"name\": \".b\", \"value\": {\"type\": \"float\", \"value\": "
                        + blue
                        + "}}]}},{ \"name\": \"variable.max_lifetime\", \"value\": { \"type\": \"float\", \"value\": "
                        + lifetime
                        + "}},{ \"name\": \"variable.particle_initial_speed\", \"value\": { \"type\": \"float\", \"value\": "
                        + distance / lifetime
                        + "}}]"
                  )
               );
               return particlePacket;
            };
         }
         default:
            ParticleMapping particleMapping = Registries.PARTICLES.get(particle.getType());
            if (particleMapping == null) {
               return null;
            } else if (particleMapping.levelEventType() != null) {
               return position -> {
                  LevelEventPacket packet = new LevelEventPacket();
                  packet.setType(particleMapping.levelEventType());
                  packet.setPosition(position);
                  return packet;
               };
            } else if (particleMapping.identifier() != null) {
               int dimensionIdx = DimensionUtils.javaToBedrock(session);
               return position -> {
                  SpawnParticleEffectPacket stringPacket = new SpawnParticleEffectPacket();
                  stringPacket.setIdentifier(particleMapping.identifier());
                  stringPacket.setDimensionId(dimensionId);
                  stringPacket.setPosition(position);
                  stringPacket.setMolangVariablesJson(Optional.empty());
                  return stringPacket;
               };
            } else {
               return null;
            }
      }
   }

   private static String colorMolang(float red, float green, float blue) {
      return "[{ \"name\": \"variable.color\", \"value\": { \"type\": \"member_array\", \"value\": [{\"name\": \".r\", \"value\": { \"type\": \"float\", \"value\": "
         + red
         + "}},{\"name\": \".g\", \"value\": {\"type\": \"float\", \"value\": "
         + green
         + "}},{\"name\": \".b\", \"value\": {\"type\": \"float\", \"value\": "
         + blue
         + "}}]}}]";
   }

   private static NbtMap buildVec3PositionTag(Vector3f position) {
      return NbtMap.builder().putString("type", "vec3").putFloat("x", position.getX()).putFloat("y", position.getY()).putFloat("z", position.getZ()).build();
   }
}
