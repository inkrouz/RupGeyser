package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Tickable;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.SnifferState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ObjectEntityMetadata;

public class SnifferEntity extends AnimalEntity implements Tickable {
   private static final int DIG_END = 120;
   private static final int DIG_START = 86;
   private final float diggingHeight;
   private Pose pose = Pose.STANDING;
   private int digTicks;

   public SnifferEntity(EntitySpawnContext context) {
      super(context);
      this.diggingHeight = this.javaDefinition.height() - 0.4F;
   }

   @Override
   public void setPose(Pose pose) {
      this.pose = pose;
      super.setPose(pose);
   }

   @Override
   protected void setDimensionsFromPose(Pose pose) {
      if (this.getFlag(EntityFlag.DIGGING)) {
         this.setBoundingBoxHeight(this.diggingHeight);
         this.setBoundingBoxWidth(this.javaDefinition.width());
      } else {
         super.setDimensionsFromPose(pose);
      }
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.SNIFFER_FOOD;
   }

   public void setSnifferState(ObjectEntityMetadata<SnifferState> entityMetadata) {
      SnifferState snifferState = entityMetadata.getValue();
      this.setFlag(EntityFlag.FEELING_HAPPY, snifferState == SnifferState.FEELING_HAPPY);
      this.setFlag(EntityFlag.SCENTING, snifferState == SnifferState.SNIFFING);
      this.setFlag(EntityFlag.SEARCHING, snifferState == SnifferState.SEARCHING);
      this.setFlag(EntityFlag.DIGGING, snifferState == SnifferState.DIGGING);
      this.setFlag(EntityFlag.RISING, snifferState == SnifferState.RISING);
      this.setDimensionsFromPose(this.pose);
      if (this.getFlag(EntityFlag.DIGGING)) {
         this.digTicks = 120;
      } else {
         this.digTicks = 0;
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.digTicks > 0 && --this.digTicks < 86 && this.digTicks % 5 == 0) {
         Vector3f rot = Vector3f.createDirectionDeg(0.0F, -this.getYaw()).mul(2.25F);
         Vector3f pos = this.bedrockPosition().add(rot).up(0.2F).floor();
         int blockId = this.session
            .getBlockMappings()
            .getBedrockBlockId(this.session.getGeyser().getWorldManager().getBlockAt(this.session, pos.toInt().down()));
         LevelEventPacket levelEventPacket = new LevelEventPacket();
         levelEventPacket.setType(LevelEvent.PARTICLE_DESTROY_BLOCK_NO_SOUND);
         levelEventPacket.setPosition(pos);
         levelEventPacket.setData(blockId);
         this.session.sendUpstreamPacket(levelEventPacket);
         if (this.digTicks % 10 == 0) {
            LevelSoundEventPacket levelSoundEventPacket = new LevelSoundEventPacket();
            levelSoundEventPacket.setSound(SoundEvent.HIT);
            levelSoundEventPacket.setPosition(pos);
            levelSoundEventPacket.setExtraData(blockId);
            levelSoundEventPacket.setIdentifier(":");
            this.session.sendUpstreamPacket(levelSoundEventPacket);
         }
      }
   }
}
