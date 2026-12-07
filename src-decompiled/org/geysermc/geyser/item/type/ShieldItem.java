package org.geysermc.geyser.item.type;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BannerPatternLayer;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class ShieldItem extends Item {
   public ShieldItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      List<BannerPatternLayer> patterns = components.get(DataComponentTypes.BANNER_PATTERNS);
      if (patterns != null) {
         BannerItem.convertBannerPattern(session, patterns, builder);
      }

      Integer baseColor = components.get(DataComponentTypes.BASE_COLOR);
      if (baseColor != null) {
         builder.putInt("Base", 15 - baseColor);
      }
   }
}
