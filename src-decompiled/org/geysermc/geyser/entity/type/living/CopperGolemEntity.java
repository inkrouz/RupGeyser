package org.geysermc.geyser.entity.type.living;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.BooleanProperty;
import org.geysermc.geyser.entity.properties.type.EnumProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.CopperGolemState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.WeatheringCopperState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class CopperGolemEntity extends GolemEntity {
   public static final BooleanProperty HAS_FLOWER_PROPERTY = new BooleanProperty(Identifier.of("has_flower"), false);
   public static final EnumProperty<CopperGolemEntity.ChestInteractionState> CHEST_INTERACTION_PROPERTY = new EnumProperty<>(
      Identifier.of("chest_interaction"), CopperGolemEntity.ChestInteractionState.class, CopperGolemEntity.ChestInteractionState.NONE
   );
   public static final EnumProperty<CopperGolemEntity.OxidationLevelState> OXIDATION_LEVEL_STATE_ENUM_PROPERTY = new EnumProperty<>(
      Identifier.of("oxidation_level"), CopperGolemEntity.OxidationLevelState.class, CopperGolemEntity.OxidationLevelState.UNOXIDIZED
   );

   public CopperGolemEntity(EntitySpawnContext context) {
      super(context);
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (itemInHand.isEmpty() && !this.getMainHandItem().isEmpty()) {
         return InteractiveTag.DROP_ITEM;
      } else if (itemInHand.is(Items.SHEARS) && this.canBeSheared()) {
         return InteractiveTag.SHEAR;
      } else if (itemInHand.is(Items.HONEYCOMB)) {
         return InteractiveTag.WAX_ON;
      } else {
         return itemInHand.is(this.session, ItemTag.AXES) ? InteractiveTag.SCRAPE : super.testMobInteraction(hand, itemInHand);
      }
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand usedHand, @NonNull GeyserItemStack itemInHand) {
      return (!itemInHand.isEmpty() || this.getMainHandItem().isEmpty()) && (!itemInHand.is(Items.SHEARS) || !this.canBeSheared())
         ? InteractionResult.PASS
         : InteractionResult.SUCCESS;
   }

   private boolean canBeSheared() {
      return this.isAlive() && this.getItemInSlot(EquipmentSlot.HELMET).is(this.session, ItemTag.SHEARABLE_FROM_COPPER_GOLEM);
   }

   @Override
   public void setSaddle(GeyserItemStack stack) {
      super.setSaddle(stack);
      HAS_FLOWER_PROPERTY.apply(this.propertyManager, Boolean.valueOf(stack.is(Items.POPPY)));
      this.updateBedrockEntityProperties();
   }

   public void setWeatheringState(EntityMetadata<WeatheringCopperState, ? extends MetadataType<WeatheringCopperState>> metadata) {
      WeatheringCopperState state = metadata.getValue();

      OXIDATION_LEVEL_STATE_ENUM_PROPERTY.apply(this.propertyManager, switch (state) {
         case UNAFFECTED -> CopperGolemEntity.OxidationLevelState.UNOXIDIZED;
         case EXPOSED -> CopperGolemEntity.OxidationLevelState.EXPOSED;
         case WEATHERED -> CopperGolemEntity.OxidationLevelState.WEATHERED;
         case OXIDIZED -> CopperGolemEntity.OxidationLevelState.OXIDIZED;
      });
      this.updateBedrockEntityProperties();
   }

   public void setGolemState(EntityMetadata<CopperGolemState, ? extends MetadataType<CopperGolemState>> metadata) {
      CopperGolemState state = metadata.getValue();

      CHEST_INTERACTION_PROPERTY.apply(this.propertyManager, switch (state) {
         case IDLE -> CopperGolemEntity.ChestInteractionState.NONE;
         case GETTING_ITEM -> CopperGolemEntity.ChestInteractionState.TAKE;
         case GETTING_NO_ITEM -> CopperGolemEntity.ChestInteractionState.TAKE_FAIL;
         case DROPPING_ITEM -> CopperGolemEntity.ChestInteractionState.PUT;
         case DROPPING_NO_ITEM -> CopperGolemEntity.ChestInteractionState.PUT_FAIL;
      });
      this.updateBedrockEntityProperties();
   }

   public static enum ChestInteractionState {
      NONE,
      TAKE,
      TAKE_FAIL,
      PUT,
      PUT_FAIL;
   }

   public static enum OxidationLevelState {
      UNOXIDIZED,
      EXPOSED,
      WEATHERED,
      OXIDIZED;
   }
}
