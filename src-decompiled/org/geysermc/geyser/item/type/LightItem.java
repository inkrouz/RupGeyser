package org.geysermc.geyser.item.type;

import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BlockStateProperties;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class LightItem extends BlockItem {
   public LightItem(Item.Builder builder, Block block, Block... otherBlocks) {
      super(builder, block, otherBlocks);
   }

   @Override
   public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      ItemMapping lightLevelMapping = getLightLevelMapping(components, mappings);
      return lightLevelMapping != null
         ? super.translateToBedrock(session, count, components, lightLevelMapping, mappings)
         : super.translateToBedrock(session, count, components, mapping, mappings);
   }

   @Override
   public ItemMapping toBedrockDefinition(DataComponents components, ItemMappings mappings) {
      ItemMapping lightLevelMapping = getLightLevelMapping(components, mappings);
      return lightLevelMapping != null ? lightLevelMapping : super.toBedrockDefinition(components, mappings);
   }

   private static ItemMapping getLightLevelMapping(DataComponents components, ItemMappings mappings) {
      String lightLevel = "15";
      if (components != null) {
         BlockStateProperties blockStateProperties = components.get(DataComponentTypes.BLOCK_STATE);
         if (blockStateProperties != null) {
            lightLevel = blockStateProperties.getProperties().get(Properties.LEVEL.name());
         }
      }

      ItemDefinition definition = mappings.getDefinition("minecraft:light_block_" + lightLevel);
      return definition != null ? mappings.getLightBlocks().get(definition.getRuntimeId()) : null;
   }
}
