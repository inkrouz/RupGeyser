package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.DyeItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class SheepEntity extends AnimalEntity {
   private int color;

   public SheepEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setSheepFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SHEARED, (xd & 16) == 16);
      this.color = xd & 15;
      this.metadata.put(EntityDataTypes.COLOR, (byte)this.color);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.SHEEP_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (itemInHand.is(Items.SHEARS)) {
         return InteractiveTag.SHEAR;
      } else {
         InteractiveTag tag = super.testMobInteraction(hand, itemInHand);
         if (tag != InteractiveTag.NONE) {
            return tag;
         } else {
            return this.canDye(itemInHand) ? InteractiveTag.DYE : InteractiveTag.NONE;
         }
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (itemInHand.is(Items.SHEARS)) {
         return InteractionResult.CONSUME;
      } else {
         InteractionResult superResult = super.mobInteract(hand, itemInHand);
         if (superResult.consumesAction()) {
            return superResult;
         } else {
            return this.canDye(itemInHand) ? InteractionResult.SUCCESS : InteractionResult.PASS;
         }
      }
   }

   private boolean canDye(GeyserItemStack item) {
      if (item.asItem() instanceof DyeItem dyeItem && dyeItem.dyeColor() != this.color && !this.getFlag(EntityFlag.SHEARED)) {
         return true;
      }

      return false;
   }
}
