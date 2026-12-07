package org.geysermc.geyser.entity.type.living.merchant;

import java.util.Optional;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BedBlock;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.VillagerData;

public class VillagerEntity extends AbstractMerchantEntity {
   private static final int[] VILLAGER_PROFESSIONS = new int[15];
   private static final int[] VILLAGER_REGIONS = new int[7];
   @Nullable
   private Vector3i bedPosition;
   private boolean canTradeWith;

   public VillagerEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setVillagerData(EntityMetadata<VillagerData, ?> entityMetadata) {
      VillagerData villagerData = entityMetadata.getValue();
      int profession = getBedrockProfession(villagerData.getProfession());
      this.canTradeWith = profession != 14 && profession != 0;
      this.metadata.put(EntityDataTypes.VARIANT, profession);
      this.metadata.put(EntityDataTypes.MARK_VARIANT, getBedrockRegion(villagerData.getType()));
      this.metadata.put(EntityDataTypes.TRADE_TIER, villagerData.getLevel() - 1);
   }

   @Nullable
   @Override
   public Vector3i setBedPosition(EntityMetadata<Optional<Vector3i>, ?> entityMetadata) {
      return this.bedPosition = super.setBedPosition(entityMetadata);
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      if (this.getFlag(EntityFlag.SLEEPING) && this.bedPosition != null) {
         BlockState state = this.session.getGeyser().getWorldManager().blockAt(this.session, this.bedPosition);
         int bedRotation = 0;
         float xOffset = 0.0F;
         float zOffset = 0.0F;
         if (state.block() instanceof BedBlock) {
            switch ((Direction)state.getValue(Properties.HORIZONTAL_FACING)) {
               case SOUTH:
                  bedRotation = 180;
                  zOffset = -0.5F;
                  break;
               case EAST:
                  bedRotation = 90;
                  xOffset = -0.5F;
                  break;
               case WEST:
                  bedRotation = 270;
                  xOffset = 0.5F;
                  break;
               case NORTH:
                  zOffset = 0.5F;
            }
         }

         this.setYaw(yaw);
         this.setPitch(pitch);
         this.setHeadYaw(headYaw);
         this.setOnGround(isOnGround);
         this.position = this.position.add(relX, relY, relZ);
         MoveEntityAbsolutePacket moveEntityPacket = new MoveEntityAbsolutePacket();
         moveEntityPacket.setRuntimeEntityId(this.geyserId);
         moveEntityPacket.setRotation(Vector3f.from(0.0F, 0.0F, (float)bedRotation));
         moveEntityPacket.setPosition(Vector3f.from(this.position.getX() + xOffset, this.position.getY() + this.getOffset(), this.position.getZ() + zOffset));
         moveEntityPacket.setOnGround(isOnGround);
         moveEntityPacket.setTeleported(false);
         this.session.sendUpstreamPacket(moveEntityPacket);
      } else {
         super.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      }
   }

   public static int getBedrockProfession(int javaProfession) {
      return javaProfession >= 0 && javaProfession < VILLAGER_PROFESSIONS.length ? VILLAGER_PROFESSIONS[javaProfession] : 0;
   }

   public static int getBedrockRegion(int javaRegion) {
      return javaRegion >= 0 && javaRegion < VILLAGER_REGIONS.length ? VILLAGER_REGIONS[javaRegion] : 0;
   }

   @Generated
   public boolean isCanTradeWith() {
      return this.canTradeWith;
   }

   static {
      VILLAGER_PROFESSIONS[0] = 0;
      VILLAGER_PROFESSIONS[1] = 8;
      VILLAGER_PROFESSIONS[2] = 11;
      VILLAGER_PROFESSIONS[3] = 6;
      VILLAGER_PROFESSIONS[4] = 7;
      VILLAGER_PROFESSIONS[5] = 1;
      VILLAGER_PROFESSIONS[6] = 2;
      VILLAGER_PROFESSIONS[7] = 4;
      VILLAGER_PROFESSIONS[8] = 12;
      VILLAGER_PROFESSIONS[9] = 5;
      VILLAGER_PROFESSIONS[10] = 13;
      VILLAGER_PROFESSIONS[11] = 14;
      VILLAGER_PROFESSIONS[12] = 3;
      VILLAGER_PROFESSIONS[13] = 10;
      VILLAGER_PROFESSIONS[14] = 9;
      VILLAGER_REGIONS[0] = 1;
      VILLAGER_REGIONS[1] = 2;
      VILLAGER_REGIONS[2] = 0;
      VILLAGER_REGIONS[3] = 3;
      VILLAGER_REGIONS[4] = 4;
      VILLAGER_REGIONS[5] = 5;
      VILLAGER_REGIONS[6] = 6;
   }
}
