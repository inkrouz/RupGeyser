package org.geysermc.geyser.registry.mappings.components.readers;

import com.google.gson.JsonElement;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaEquippable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.item.custom.impl.JavaEquippableImpl;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.registry.mappings.components.DataComponentReader;
import org.geysermc.geyser.registry.mappings.util.MappingsUtil;
import org.geysermc.geyser.registry.mappings.util.NodeReader;

public class EquippableReader extends DataComponentReader<JavaEquippable> {
   public EquippableReader() {
      super(JavaItemDataComponents.EQUIPPABLE);
   }

   protected JavaEquippable readDataComponent(@NonNull JsonElement element, String... context) throws InvalidCustomMappingsFileException {
      JavaEquippable.EquipmentSlot slot = MappingsUtil.readOrThrow(element, "slot", NodeReader.EQUIPMENT_SLOT, context);
      return new JavaEquippableImpl(slot);
   }
}
