package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class ArmorItem extends Item {
   public ArmorItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      ArmorTrim trim = components.get(DataComponentTypes.TRIM);
      if (trim != null) {
         if (!trim.material().isId()) {
            GeyserImpl.getInstance().getLogger().debug("Unable to translate non-id trim material: " + trim);
            return;
         }

         Key material = JavaRegistries.TRIM_MATERIAL.key(session, trim.material().id());
         if (!trim.pattern().isId()) {
            GeyserImpl.getInstance().getLogger().debug("Unable to translate non-id trim pattern: " + trim);
            return;
         }

         Key pattern = JavaRegistries.TRIM_PATTERN.key(session, trim.pattern().id());
         if (material != null && pattern != null) {
            NbtMapBuilder trimBuilder = NbtMap.builder();
            trimBuilder.put("Material", material.value());
            trimBuilder.put("Pattern", pattern.value());
            builder.putCompound("Trim", trimBuilder.build());
         } else {
            GeyserImpl.getInstance().getLogger().debug("Unknown trim material/pattern: %s", trim);
         }
      }
   }
}
