package org.geysermc.geyser.entity.type;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;

public class DisplayBaseEntity extends Entity {
   @NonNull
   private Vector3f baseTranslation = Vector3f.ZERO;

   public DisplayBaseEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setTranslation(EntityMetadata<Vector3f, ?> translationMeta) {
      Vector3f oldTranslation = this.baseTranslation;
      this.baseTranslation = translationMeta.getValue() == null ? Vector3f.ZERO : translationMeta.getValue();
      if (!Objects.equals(oldTranslation, this.baseTranslation)) {
         if (this.vehicle == null) {
            this.setRiderSeatPosition(this.baseTranslation);
            this.moveAbsoluteRaw(this.position, this.yaw, this.pitch, this.headYaw, this.onGround, true);
         } else {
            EntityUtils.updateMountOffset(this, this.vehicle, true, true, 0, 1);
            this.updateBedrockMetadata();
         }
      }
   }

   public Vector3f getTranslation() {
      return this.baseTranslation;
   }

   @Override
   public Vector3f bedrockPosition() {
      return super.bedrockPosition().add(this.baseTranslation);
   }
}
