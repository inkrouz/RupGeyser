package org.geysermc.geyser.entity.type;

import org.cloudburstmc.protocol.bedrock.data.ParticleType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.FloatEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ColorParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.Particle;

public class AreaEffectCloudEntity extends Entity {
   public AreaEffectCloudEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_DURATION, Integer.MAX_VALUE);
      this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_RADIUS, 3.0F);
      this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_CHANGE_ON_PICKUP, Float.MIN_VALUE);
      this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_CHANGE_RATE, Float.MIN_VALUE);
      this.setFlag(EntityFlag.FIRE_IMMUNE, true);
   }

   public void setRadius(FloatEntityMetadata entityMetadata) {
      float value = MathUtils.clamp(entityMetadata.getPrimitiveValue(), 0.5F, 32.0F);
      this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_RADIUS, value);
      this.metadata.put(EntityDataTypes.WIDTH, 2.0F * value);
   }

   public void setParticle(EntityMetadata<Particle, ?> entityMetadata) {
      Particle particle = entityMetadata.getValue();
      Registries.PARTICLES
         .map(particle.getType(), p -> p.levelEventType() instanceof ParticleType particleType ? particleType : null)
         .ifPresent(type -> this.metadata.put(EntityDataTypes.AREA_EFFECT_CLOUD_PARTICLE, type));
      if (particle.getData() instanceof ColorParticleData effectParticleData) {
         this.metadata.put(EntityDataTypes.EFFECT_COLOR, effectParticleData.getColor());
      }
   }
}
