package org.geysermc.geyser.entity.type.player;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.WallSkullBlock;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.session.cache.SkullCache;
import org.geysermc.geyser.skin.SkullSkinManager;

public class SkullPlayerEntity extends AvatarEntity {
   private UUID skullUUID;
   private Vector3i skullPosition;
   private String skinUrl;

   public SkullPlayerEntity(EntitySpawnContext context) {
      super(context, "");
   }

   @Override
   protected void initializeMetadata() {
      this.metadata.put(EntityDataTypes.SCALE, 1.08F);
      this.metadata.put(EntityDataTypes.HEIGHT, 0.001F);
      this.metadata.put(EntityDataTypes.WIDTH, 0.001F);
      this.setFlag(EntityFlag.CAN_SHOW_NAME, false);
      this.setFlag(EntityFlag.INVISIBLE, true);
   }

   public void updateSkull(SkullCache.Skull skull) {
      this.skullPosition = skull.getPosition();
      if (Objects.equals(skull.getSkinUrl(), this.skinUrl) && Objects.equals(this.skullUUID, skull.getUuid())) {
         this.setFlag(EntityFlag.INVISIBLE, false);
         this.updateBedrockMetadata();
      } else {
         this.setFlag(EntityFlag.INVISIBLE, true);
         this.updateBedrockMetadata();
         this.skinUrl = skull.getSkinUrl();
         this.skullUUID = skull.getUuid();
         SkullSkinManager.requestAndHandleSkin(this, this.session, skin -> this.session.scheduleInEventLoop(() -> {
               this.setFlag(EntityFlag.INVISIBLE, false);
               this.updateBedrockMetadata();
            }, 250L, TimeUnit.MILLISECONDS));
      }

      float x = (float)skull.getPosition().getX() + 0.5F;
      float y = (float)skull.getPosition().getY() - 0.01F;
      float z = (float)skull.getPosition().getZ() + 0.5F;
      BlockState blockState = skull.getBlockState();
      float rotation;
      if (blockState.block() instanceof WallSkullBlock) {
         y += 0.25F;
         Direction direction = blockState.getValue(Properties.HORIZONTAL_FACING);
         rotation = (float)WallSkullBlock.getDegrees(direction);
         switch (direction) {
            case NORTH:
               z += 0.24F;
               break;
            case SOUTH:
               z -= 0.24F;
               break;
            case WEST:
               x += 0.24F;
               break;
            case EAST:
               x -= 0.24F;
         }
      } else {
         rotation = (180.0F + (float)blockState.getValue(Properties.ROTATION_16, 0).intValue() * 22.5F) % 360.0F;
      }

      this.moveAbsoluteRaw(Vector3f.from(x, y, z), rotation, 0.0F, rotation, true, true);
   }

   @Override
   public boolean isListed() {
      return false;
   }

   @Generated
   public UUID getSkullUUID() {
      return this.skullUUID;
   }

   @Generated
   public Vector3i getSkullPosition() {
      return this.skullPosition;
   }

   @Generated
   public String getSkinUrl() {
      return this.skinUrl;
   }
}
