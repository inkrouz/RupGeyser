package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class GoatEntity extends AnimalEntity {
   private static final float LONG_JUMPING_HEIGHT = 0.90999997F;
   private static final float LONG_JUMPING_WIDTH = 0.63F;
   private boolean isScreamer;
   private boolean hasLeftHorn;
   private boolean hasRightHorn;

   public GoatEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setScreamer(BooleanEntityMetadata entityMetadata) {
      this.isScreamer = entityMetadata.getPrimitiveValue();
   }

   @Override
   protected void setDimensionsFromPose(Pose pose) {
      if (pose == Pose.LONG_JUMPING) {
         this.setBoundingBoxWidth(0.63F);
         this.setBoundingBoxHeight(0.90999997F);
      } else {
         super.setDimensionsFromPose(pose);
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.getFlag(EntityFlag.BABY) && itemInHand.is(Items.BUCKET)) {
         this.session.playSoundEvent(this.isScreamer ? SoundEvent.MILK_SCREAMER : SoundEvent.MILK, this.bedrockPosition());
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(hand, itemInHand);
      }
   }

   public void setHasLeftHorn(BooleanEntityMetadata entityMetadata) {
      this.hasLeftHorn = entityMetadata.getPrimitiveValue();
      this.setHornCount();
   }

   public void setHasRightHorn(BooleanEntityMetadata entityMetadata) {
      this.hasRightHorn = entityMetadata.getPrimitiveValue();
      this.setHornCount();
   }

   private void setHornCount() {
      this.metadata.put(EntityDataTypes.GOAT_HORN_COUNT, (this.hasLeftHorn ? 1 : 0) + (this.hasRightHorn ? 1 : 0));
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.GOAT_FOOD;
   }
}
