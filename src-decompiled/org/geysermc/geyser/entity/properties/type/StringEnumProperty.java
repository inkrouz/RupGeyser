package org.geysermc.geyser.entity.properties.type;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.entity.property.type.GeyserStringEnumProperty;
import org.geysermc.geyser.api.util.Identifier;

public record StringEnumProperty(Identifier identifier, List<String> values, int defaultIndex) implements AbstractEnumProperty<String>, GeyserStringEnumProperty {
   public StringEnumProperty(Identifier identifier, List<String> values, int defaultIndex) {
      if (defaultIndex < 0) {
         throw new IllegalArgumentException("Unable to find default value for enum property with name " + identifier);
      } else {
         this.validateAllValues(identifier, values);
         this.identifier = identifier;
         this.values = values;
         this.defaultIndex = defaultIndex;
      }
   }

   public StringEnumProperty(Identifier name, List<String> values, @Nullable String defaultValue) {
      this(name, values, defaultValue == null ? 0 : values.indexOf(defaultValue));
   }

   @Override
   public List<String> allBedrockValues() {
      return this.values;
   }

   public int indexOf(String value) {
      return this.values.indexOf(value);
   }

   @NonNull
   public String defaultValue() {
      return this.values.get(this.defaultIndex);
   }
}
