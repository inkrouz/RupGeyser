package org.geysermc.geyser.item;

import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.TooltipDisplay;

@FunctionalInterface
public interface TooltipOptions {
   TooltipOptions ALL_SHOWN = component -> true;
   TooltipOptions ALL_HIDDEN = component -> false;

   boolean showInTooltip(DataComponentType<?> component);

   static TooltipOptions fromComponents(DataComponents components) {
      TooltipDisplay display = components.get(DataComponentTypes.TOOLTIP_DISPLAY);
      if (display == null) {
         return ALL_SHOWN;
      } else if (display.hideTooltip()) {
         return ALL_HIDDEN;
      } else {
         return display.hiddenComponents().isEmpty() ? ALL_SHOWN : component -> !display.hiddenComponents().contains(component);
      }
   }

   static boolean hideTooltip(DataComponents components) {
      TooltipDisplay display = components.get(DataComponentTypes.TOOLTIP_DISPLAY);
      return display != null && display.hideTooltip();
   }
}
