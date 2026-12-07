package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.GeyserInstrument;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Instrument;

public class GoatHornItem extends Item {
   public GoatHornItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      ItemData.Builder builder = super.translateToBedrock(session, count, components, mapping, mappings);
      if (components == null) {
         return builder;
      } else {
         Holder<Instrument> instrumentComponent = components.get(DataComponentTypes.INSTRUMENT);
         if (instrumentComponent != null) {
            GeyserInstrument instrument = GeyserInstrument.fromComponent(session, instrumentComponent);
            int bedrockId = instrument.bedrockId();
            if (bedrockId >= 0) {
               builder.damage(bedrockId);
            }
         }

         return builder;
      }
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      Holder<Instrument> component = components.get(DataComponentTypes.INSTRUMENT);
      if (component != null && tooltip.showInTooltip(DataComponentTypes.INSTRUMENT)) {
         GeyserInstrument instrument = GeyserInstrument.fromComponent(session, component);
         if (instrument.bedrockInstrument() == null) {
            builder.getOrCreateLore().add(instrument.description());
         }
      }
   }

   @NonNull
   @Override
   public GeyserItemStack translateToJava(GeyserSession session, @NonNull ItemData itemData, @NonNull ItemMapping mapping, @NonNull ItemMappings mappings) {
      GeyserItemStack itemStack = super.translateToJava(session, itemData, mapping, mappings);
      int damage = itemData.getDamage();
      itemStack.getOrCreateComponents().put(DataComponentTypes.INSTRUMENT, Holder.ofId(GeyserInstrument.bedrockIdToJava(session, damage)));
      return itemStack;
   }

   @Override
   public boolean ignoreDamage() {
      return true;
   }
}
