package org.geysermc.geyser.entity.type;

import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;

public class WitherSkullEntity extends FireballEntity {
   private boolean isCharged;
   private static final Identifier DANGEROUS_SKULL = Identifier.of("wither_skull_dangerous");

   public WitherSkullEntity(EntitySpawnContext context) {
      super(context);
      this.futureTicks = 1;
   }

   public void setDangerous(BooleanEntityMetadata entityMetadata) {
      boolean newDangerous = entityMetadata.getPrimitiveValue();
      if (newDangerous != this.isCharged) {
         this.isCharged = newDangerous;
         this.bedrockDefinition = this.isCharged ? Registries.BEDROCK_ENTITY_DEFINITIONS.get(DANGEROUS_SKULL) : this.javaDefinition.defaultBedrockDefinition();
         this.despawnEntity();
         this.spawnEntity();
      }
   }

   @Override
   protected float getDrag() {
      return this.isCharged ? 0.73F : super.getDrag();
   }
}
