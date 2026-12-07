package org.geysermc.geyser.item.type;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.item.BedrockEnchantment;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;

public class EnchantedBookItem extends Item {
   public EnchantedBookItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      List<NbtMap> bedrockEnchants = new ArrayList<>();
      ItemEnchantments enchantments = components.get(DataComponentTypes.STORED_ENCHANTMENTS);
      if (enchantments != null) {
         for (Entry<Integer, Integer> enchantment : enchantments.getEnchantments().entrySet()) {
            NbtMap bedrockTag = this.remapEnchantment(session, enchantment.getKey(), enchantment.getValue(), builder);
            if (bedrockTag != null) {
               bedrockEnchants.add(bedrockTag);
            }
         }
      }

      if (!bedrockEnchants.isEmpty()) {
         builder.putList("ench", NbtType.COMPOUND, bedrockEnchants);
      }
   }

   @Override
   public void translateNbtToJava(@NonNull GeyserSession session, @NonNull NbtMap bedrockTag, @NonNull DataComponents components, @NonNull ItemMapping mapping) {
      super.translateNbtToJava(session, bedrockTag, components, mapping);
      List<NbtMap> enchantmentTag = bedrockTag.getList("ench", NbtType.COMPOUND);
      if (enchantmentTag != null) {
         Int2IntMap javaEnchantments = new Int2IntOpenHashMap(enchantmentTag.size());

         for (NbtMap bedrockEnchantment : enchantmentTag) {
            short bedrockId = bedrockEnchantment.getShort("id");
            BedrockEnchantment enchantment = BedrockEnchantment.getByBedrockId(bedrockId);
            if (enchantment != null) {
               List<Enchantment> enchantments = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).values();

               for (int i = 0; i < enchantments.size(); i++) {
                  if (enchantments.get(i).bedrockEnchantment() == enchantment) {
                     int level = bedrockEnchantment.getShort("lvl", (short)1);
                     javaEnchantments.put(i, level);
                     break;
                  }
               }
            } else {
               GeyserImpl.getInstance().getLogger().debug("Unknown bedrock enchantment: " + bedrockId);
            }
         }

         if (!javaEnchantments.isEmpty()) {
            components.put(DataComponentTypes.STORED_ENCHANTMENTS, new ItemEnchantments(javaEnchantments));
         }
      }
   }
}
