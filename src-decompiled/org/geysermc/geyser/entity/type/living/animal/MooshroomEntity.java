package org.geysermc.geyser.entity.type.living.animal;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.farm.CowEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class MooshroomEntity extends CowEntity {
   private boolean isBrown = false;

   public MooshroomEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setMooshroomVariant(IntEntityMetadata metadata) {
      this.isBrown = metadata.getPrimitiveValue() == 1;
      this.metadata.put(EntityDataTypes.VARIANT, metadata.getPrimitiveValue());
   }

   @Override
   public void addAdditionalSpawnData(AddEntityPacket addEntityPacket) {
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (!this.isBaby()) {
         if (itemInHand.is(Items.BOWL)) {
            return InteractiveTag.MOOSHROOM_MILK_STEW;
         }

         if (this.isAlive() && itemInHand.is(Items.SHEARS)) {
            return InteractiveTag.MOOSHROOM_SHEAR;
         }
      }

      return super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      boolean isBaby = this.isBaby();
      if (!isBaby && itemInHand.is(Items.BOWL)) {
         return InteractionResult.SUCCESS;
      } else if (!isBaby && this.isAlive() && itemInHand.is(Items.SHEARS)) {
         return InteractionResult.SUCCESS;
      } else if (this.isBrown && !isBaby) {
         return !((List)Registries.SUSPICIOUS_EFFECT_HOLDERS.get()).contains(itemInHand.asItem().javaKey())
            ? super.mobInteract(hand, itemInHand)
            : InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(hand, itemInHand);
      }
   }
}
