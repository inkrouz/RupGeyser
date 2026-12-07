package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class FishingRodItem extends Item {
   public FishingRodItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      builder.getDamage().ifPresent(damage -> builder.setDamage(getBedrockDamage(damage)));
   }

   public static int getBedrockDamage(int javaDamage) {
      return javaDamage * 6;
   }
}
