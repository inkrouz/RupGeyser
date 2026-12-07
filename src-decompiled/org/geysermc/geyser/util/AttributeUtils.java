package org.geysermc.geyser.util;

import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeModifier;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.ModifierOperation;

public class AttributeUtils {
   public static double calculateValue(Attribute attribute) {
      double base = attribute.getValue();

      for (AttributeModifier modifier : attribute.getModifiers()) {
         if (modifier.getOperation() == ModifierOperation.ADD) {
            base += modifier.getAmount();
         }
      }

      double value = base;

      for (AttributeModifier modifierx : attribute.getModifiers()) {
         if (modifierx.getOperation() == ModifierOperation.ADD_MULTIPLIED_BASE) {
            value += base * modifierx.getAmount();
         }
      }

      for (AttributeModifier modifierxx : attribute.getModifiers()) {
         if (modifierxx.getOperation() == ModifierOperation.ADD_MULTIPLIED_TOTAL) {
            value *= 1.0 + modifierxx.getAmount();
         }
      }

      return value;
   }
}
