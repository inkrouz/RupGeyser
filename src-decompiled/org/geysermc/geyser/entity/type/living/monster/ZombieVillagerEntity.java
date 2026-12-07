package org.geysermc.geyser.entity.type.living.monster;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.merchant.VillagerEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.VillagerData;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class ZombieVillagerEntity extends ZombieEntity {
   public ZombieVillagerEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setTransforming(BooleanEntityMetadata entityMetadata) {
      this.setFlag(EntityFlag.IS_TRANSFORMING, entityMetadata.getPrimitiveValue());
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
   }

   public void setZombieVillagerData(EntityMetadata<VillagerData, ?> entityMetadata) {
      VillagerData villagerData = entityMetadata.getValue();
      this.metadata.put(EntityDataTypes.VARIANT, VillagerEntity.getBedrockProfession(villagerData.getProfession()));
      this.metadata.put(EntityDataTypes.MARK_VARIANT, VillagerEntity.getBedrockRegion(villagerData.getType()));
      this.metadata.put(EntityDataTypes.TRADE_TIER, villagerData.getLevel() - 1);
   }

   @Override
   protected boolean isShaking() {
      return this.getFlag(EntityFlag.IS_TRANSFORMING) || super.isShaking();
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.GOLDEN_APPLE) ? InteractiveTag.CURE : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return itemInHand.is(Items.GOLDEN_APPLE) ? InteractionResult.CONSUME : super.mobInteract(hand, itemInHand);
   }
}
