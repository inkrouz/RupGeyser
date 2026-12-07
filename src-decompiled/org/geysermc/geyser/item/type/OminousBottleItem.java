package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class OminousBottleItem extends Item {
   public OminousBottleItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public ItemData.Builder translateToBedrock(GeyserSession session, int count, @Nullable DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      ItemData.Builder builder = super.translateToBedrock(session, count, components, mapping, mappings);
      if (components == null) {
         return builder;
      } else {
         Integer amplifier = components.get(DataComponentTypes.OMINOUS_BOTTLE_AMPLIFIER);
         if (amplifier != null) {
            builder.damage(amplifier);
         }

         return builder;
      }
   }

   @NonNull
   @Override
   public GeyserItemStack translateToJava(GeyserSession session, @NonNull ItemData itemData, @NonNull ItemMapping mapping, @NonNull ItemMappings mappings) {
      GeyserItemStack itemStack = super.translateToJava(session, itemData, mapping, mappings);
      int damage = itemData.getDamage();
      if (damage == 0) {
         return itemStack;
      } else {
         itemStack.getOrCreateComponents().put(DataComponentTypes.OMINOUS_BOTTLE_AMPLIFIER, damage);
         return itemStack;
      }
   }

   @Override
   public boolean ignoreDamage() {
      return true;
   }
}
