package org.geysermc.geyser.entity.properties.type;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.entity.IntEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserBooleanEntityProperty;
import org.geysermc.geyser.api.util.Identifier;

public record BooleanProperty(Identifier identifier, Boolean defaultValue) implements PropertyType<Boolean, IntEntityProperty>, GeyserBooleanEntityProperty {
   @Override
   public NbtMap nbtMap() {
      return NbtMap.builder().putString("name", this.identifier.toString()).putInt("type", 2).build();
   }

   public IntEntityProperty defaultValue(int index) {
      return this.createValue(index, this.defaultValue != null && this.defaultValue);
   }

   public IntEntityProperty createValue(int index, Boolean value) {
      return value == null ? this.defaultValue(index) : new IntEntityProperty(index, value ? 1 : 0);
   }
}
