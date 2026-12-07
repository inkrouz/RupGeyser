package org.geysermc.geyser.entity.type.living.animal.tameable;

import java.util.Collections;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.StringEnumProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.VariantIntHolder;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.enchantment.EnchantmentComponent;
import org.geysermc.geyser.item.type.DyeItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.geyser.util.ItemUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.LongEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;

public class WolfEntity extends TameableEntity implements VariantIntHolder {
   public static final StringEnumProperty SOUND_VARIANT = new StringEnumProperty(
      Identifier.of("sound_variant"), List.of("default", "big", "cute", "grumpy", "mad", "puglin", "sad"), null
   );
   private byte collarColor = 14;
   private HolderSet repairableItems = null;
   private boolean isCurseOfBinding = false;

   public WolfEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void setTameableFlags(ByteEntityMetadata entityMetadata) {
      super.setTameableFlags(entityMetadata);
      if (this.getFlag(EntityFlag.ANGRY)) {
         this.metadata.put(EntityDataTypes.COLOR, (byte)0);
      } else if (this.getFlag(EntityFlag.TAMED)) {
         this.updateCollarColor();
         UpdateAttributesPacket packet = new UpdateAttributesPacket();
         packet.setRuntimeEntityId(this.geyserId);
         packet.setAttributes(Collections.singletonList(this.createHealthAttribute()));
         this.session.sendUpstreamPacket(packet);
      }
   }

   public void setCollarColor(IntEntityMetadata entityMetadata) {
      this.collarColor = (byte)entityMetadata.getPrimitiveValue();
      if (!this.getFlag(EntityFlag.ANGRY) && this.getFlag(EntityFlag.TAMED)) {
         this.updateCollarColor();
      }
   }

   private void updateCollarColor() {
      this.metadata.put(EntityDataTypes.COLOR, this.collarColor);
      if (this.ownerBedrockId == 0L) {
         this.metadata.put(EntityDataTypes.OWNER_EID, this.session.getPlayerEntity().geyserId());
      }
   }

   public void setWolfAngerTime(LongEntityMetadata entityMetadata) {
      long time = entityMetadata.getPrimitiveValue();
      boolean angry = time > 0L && time - this.session.getGameTicks() > 0L;
      this.setFlag(EntityFlag.ANGRY, angry);
      this.metadata.put(EntityDataTypes.COLOR, angry ? 0 : this.collarColor);
   }

   @Override
   public JavaRegistryKey<WolfEntity.BuiltInVariant> variantRegistry() {
      return JavaRegistries.WOLF_VARIANT;
   }

   @Override
   public void setBedrockVariantId(int bedrockId) {
      this.metadata.put(EntityDataTypes.VARIANT, bedrockId);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.WOLF_FOOD;
   }

   @Override
   public void setBody(GeyserItemStack stack) {
      super.setBody(stack);
      this.isCurseOfBinding = ItemUtils.hasEffect(this.session, stack, EnchantmentComponent.PREVENT_ARMOR_CHANGE);
      this.repairableItems = stack.getComponent(DataComponentTypes.REPAIRABLE);
   }

   @Override
   public boolean canBeLeashed() {
      return !this.getFlag(EntityFlag.ANGRY);
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (this.getFlag(EntityFlag.ANGRY)) {
         return InteractiveTag.NONE;
      } else if (itemInHand.is(Items.BONE) && !this.getFlag(EntityFlag.TAMED)) {
         return InteractiveTag.TAME;
      } else if (this.getFlag(EntityFlag.TAMED) && this.ownerBedrockId == this.session.getPlayerEntity().geyserId()) {
         if (itemInHand.asItem() instanceof DyeItem dyeItem) {
            return dyeItem.dyeColor() != this.collarColor ? InteractiveTag.DYE : super.testMobInteraction(hand, itemInHand);
         } else if (itemInHand.is(Items.WOLF_ARMOR) && !this.getItemInSlot(EquipmentSlot.BODY).isEmpty() && !this.getFlag(EntityFlag.BABY)) {
            return InteractiveTag.EQUIP_WOLF_ARMOR;
         } else if (!itemInHand.is(Items.SHEARS)
            || this.getItemInSlot(EquipmentSlot.BODY).isEmpty()
            || this.isCurseOfBinding && !this.session.getGameMode().equals(GameMode.CREATIVE)) {
            if (this.getFlag(EntityFlag.SITTING)
               && itemInHand.is(this.session, this.repairableItems)
               && !this.getItemInSlot(EquipmentSlot.BODY).isEmpty()
               && this.getItemInSlot(EquipmentSlot.BODY).isDamaged()) {
               return InteractiveTag.REPAIR_WOLF_ARMOR;
            } else {
               return this.getFlag(EntityFlag.SITTING) ? InteractiveTag.STAND : InteractiveTag.SIT;
            }
         } else {
            return InteractiveTag.REMOVE_WOLF_ARMOR;
         }
      } else {
         return super.testMobInteraction(hand, itemInHand);
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.ownerBedrockId != this.session.getPlayerEntity().geyserId()
            && !this.getFlag(EntityFlag.TAMED)
            && (!itemInHand.is(Items.BONE) || this.getFlag(EntityFlag.ANGRY))
         ? InteractionResult.PASS
         : InteractionResult.CONSUME;
   }

   public static enum BuiltInVariant implements VariantIntHolder.BuiltIn {
      PALE,
      ASHEN,
      BLACK,
      CHESTNUT,
      RUSTY,
      SNOWY,
      SPOTTED,
      STRIPED,
      WOODS;
   }
}
