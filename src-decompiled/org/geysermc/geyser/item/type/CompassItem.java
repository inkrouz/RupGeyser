package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.LodestoneTracker;

public class CompassItem extends Item {
   public CompassItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      return this.isLodestoneCompass(components)
         ? super.translateToBedrock(session, count, components, mappings.getLodestoneCompass(), mappings)
         : super.translateToBedrock(session, count, components, mapping, mappings);
   }

   @Override
   public ItemMapping toBedrockDefinition(DataComponents components, ItemMappings mappings) {
      return this.isLodestoneCompass(components) ? mappings.getLodestoneCompass() : super.toBedrockDefinition(components, mappings);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      LodestoneTracker tracker = components.get(DataComponentTypes.LODESTONE_TRACKER);
      if (tracker != null) {
         int trackId = session.getLodestoneCache().store(tracker);
         builder.putInt("trackingHandle", trackId);
      }
   }

   private boolean isLodestoneCompass(@Nullable DataComponents components) {
      return components != null ? components.getDataComponents().containsKey(DataComponentTypes.LODESTONE_TRACKER) : false;
   }

   @NonNull
   @Override
   public GeyserItemStack translateToJava(GeyserSession session, @NonNull ItemData itemData, @NonNull ItemMapping mapping, @NonNull ItemMappings mappings) {
      if (mapping.getBedrockIdentifier().equals("minecraft:lodestone_compass")) {
         mapping = mappings.getStoredItems().compass();
      }

      return super.translateToJava(session, itemData, mapping, mappings);
   }
}
