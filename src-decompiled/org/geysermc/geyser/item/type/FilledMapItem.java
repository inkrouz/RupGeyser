package org.geysermc.geyser.item.type;

import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class FilledMapItem extends MapItem {
   public FilledMapItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      ItemData.Builder builder = super.translateToBedrock(session, count, components, mapping, mappings);
      if (components == null) {
         return builder;
      } else {
         Integer mapColor = components.get(DataComponentTypes.MAP_COLOR);
         if (mapColor != null) {
            switch (mapColor) {
               case 3830373:
                  builder.damage(3);
                  break;
               case 5393476:
                  builder.damage(4);
                  break;
               case 12741452:
                  builder.damage(14);
            }
         }

         return builder;
      }
   }
}
