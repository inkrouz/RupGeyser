package org.geysermc.geyser.entity.properties.type;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.entity.FloatEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserFloatEntityProperty;
import org.geysermc.geyser.api.util.Identifier;

public record FloatProperty(Identifier identifier, float max, float min, @Nullable Float defaultValue)
   implements PropertyType<Float, FloatEntityProperty>,
   GeyserFloatEntityProperty {
   public FloatProperty(Identifier identifier, float max, float min, @Nullable Float defaultValue) {
      if (min > max) {
         throw new IllegalArgumentException(
            "Cannot create float entity property (%s) with a minimum value (%s) greater than maximum (%s)!".formatted(identifier, min, max)
         );
      } else if (defaultValue == null || !(defaultValue < min) && !(defaultValue > max)) {
         this.identifier = identifier;
         this.max = max;
         this.min = min;
         this.defaultValue = defaultValue;
      } else {
         throw new IllegalArgumentException(
            "Cannot create float entity property (%s) with a default value (%s) outside of the range (%s - %s)!".formatted(identifier, defaultValue, min, max)
         );
      }
   }

   @Override
   public NbtMap nbtMap() {
      return NbtMap.builder().putString("name", this.identifier.toString()).putFloat("max", this.max).putFloat("min", this.min).putInt("type", 1).build();
   }

   public FloatEntityProperty defaultValue(int index) {
      return this.createValue(index, this.defaultValue == null ? this.min : this.defaultValue);
   }

   public FloatEntityProperty createValue(int index, Float value) {
      return value == null ? this.defaultValue(index) : new FloatEntityProperty(index, value);
   }
}
