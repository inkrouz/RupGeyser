package org.geysermc.geyser.entity.properties.type;

import java.util.List;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.entity.IntEntityProperty;
import org.geysermc.geyser.api.util.Identifier;

public interface AbstractEnumProperty<T> extends PropertyType<T, IntEntityProperty> {
   Pattern VALUE_VALIDATION_REGEX = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{0,31}$");

   @Override
   default NbtMap nbtMap() {
      return NbtMap.builder()
         .putString("name", this.identifier().toString())
         .putList("enum", NbtType.STRING, this.allBedrockValues())
         .putInt("type", 3)
         .build();
   }

   default void validateAllValues(Identifier name, List<String> values) {
      if (values.size() > 16) {
         throw new IllegalArgumentException("Cannot register enum property with name " + name + " because it has more than 16 values!");
      } else {
         for (String value : values) {
            if (!VALUE_VALIDATION_REGEX.matcher(value).matches()) {
               throw new IllegalArgumentException(
                  "Cannot register enum property with name "
                     + name
                     + " and value "
                     + value
                     + " because enum values can only contain alphanumeric characters and underscores."
               );
            }
         }
      }
   }

   List<String> allBedrockValues();

   default IntEntityProperty defaultValue(int index) {
      return new IntEntityProperty(index, this.defaultIndex());
   }

   default IntEntityProperty createValue(int index, @Nullable T value) {
      if (value == null) {
         return this.defaultValue(index);
      } else {
         int valueIndex = this.indexOf(value);
         if (valueIndex == -1) {
            throw new IllegalArgumentException("Enum value " + value + " is not a valid enum value!");
         } else {
            return new IntEntityProperty(index, valueIndex);
         }
      }
   }

   int indexOf(T value);

   int defaultIndex();
}
