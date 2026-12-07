package org.geysermc.geyser.entity.type.living.monster;

import java.util.Optional;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventGenericPacket;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.EnumProperty;
import org.geysermc.geyser.entity.properties.type.IntProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;

public class CreakingEntity extends MonsterEntity {
   public static final EnumProperty<CreakingEntity.CreakingState> STATE_PROPERTY = new EnumProperty<>(
      Identifier.of("creaking_state"), CreakingEntity.CreakingState.class, CreakingEntity.CreakingState.NEUTRAL
   );
   public static final IntProperty SWAYING_TICKS_PROPERTY = new IntProperty(Identifier.of("creaking_swaying_ticks"), 6, 0, 0);
   private Vector3i homePosition;

   public CreakingEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setFlag(EntityFlag.FIRE_IMMUNE, true);
   }

   public void setCanMove(EntityMetadata<Boolean, ? extends MetadataType<Boolean>> booleanEntityMetadata) {
      this.setFlag(EntityFlag.BODY_ROTATION_BLOCKED, !booleanEntityMetadata.getValue());
      STATE_PROPERTY.apply(
         this.propertyManager,
         booleanEntityMetadata.getValue() ? CreakingEntity.CreakingState.HOSTILE_UNOBSERVED : CreakingEntity.CreakingState.HOSTILE_OBSERVED
      );
      this.updateBedrockEntityProperties();
   }

   public void setActive(EntityMetadata<Boolean, ? extends MetadataType<Boolean>> booleanEntityMetadata) {
      if (!booleanEntityMetadata.getValue()) {
         STATE_PROPERTY.apply(this.propertyManager, CreakingEntity.CreakingState.NEUTRAL);
      }
   }

   public void setIsTearingDown(EntityMetadata<Boolean, ? extends MetadataType<Boolean>> booleanEntityMetadata) {
      if (booleanEntityMetadata.getValue()) {
         STATE_PROPERTY.apply(this.propertyManager, CreakingEntity.CreakingState.CRUMBLING);
         this.updateBedrockEntityProperties();
      }
   }

   public void setHomePos(EntityMetadata<Optional<Vector3i>, ? extends MetadataType<Optional<Vector3i>>> optionalEntityMetadata) {
      if (optionalEntityMetadata.getValue().isPresent()) {
         this.homePosition = optionalEntityMetadata.getValue().get();
      } else {
         this.homePosition = null;
      }
   }

   public void createParticleBeam() {
      if (this.homePosition != null) {
         LevelEventGenericPacket levelEventGenericPacket = new LevelEventGenericPacket();
         levelEventGenericPacket.setType(LevelEvent.PARTICLE_CREAKING_HEART_TRIAL);
         Vector3f bedrockPosition = this.bedrockPosition();
         levelEventGenericPacket.setTag(
            NbtMap.builder()
               .putInt("CreakingAmount", 20)
               .putFloat("CreakingX", bedrockPosition.getX())
               .putFloat("CreakingY", bedrockPosition.getY())
               .putFloat("CreakingZ", bedrockPosition.getZ())
               .putInt("HeartAmount", 20)
               .putFloat("HeartX", (float)this.homePosition.getX())
               .putFloat("HeartY", (float)this.homePosition.getY())
               .putFloat("HeartZ", (float)this.homePosition.getZ())
               .build()
         );
         this.session.sendUpstreamPacket(levelEventGenericPacket);
      }
   }

   public static enum CreakingState {
      NEUTRAL,
      HOSTILE_OBSERVED,
      HOSTILE_UNOBSERVED,
      TWITCHING,
      CRUMBLING;
   }
}
