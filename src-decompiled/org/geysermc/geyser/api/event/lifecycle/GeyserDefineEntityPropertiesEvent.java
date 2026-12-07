package org.geysermc.geyser.api.event.lifecycle;

import java.util.Collection;
import java.util.List;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserBooleanEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserEnumEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserFloatEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserIntEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserStringEnumProperty;
import org.geysermc.geyser.api.util.Identifier;
import org.jspecify.annotations.Nullable;

public interface GeyserDefineEntityPropertiesEvent extends Event {
   Collection<GeyserEntityProperty<?>> properties(Identifier entityType);

   GeyserFloatEntityProperty registerFloatProperty(Identifier entityType, Identifier propertyIdentifier, float min, float max, @Nullable Float defaultValue);

   default GeyserFloatEntityProperty registerFloatProperty(Identifier entityType, Identifier propertyIdentifier, float min, float max) {
      return this.registerFloatProperty(entityType, propertyIdentifier, min, max, null);
   }

   GeyserIntEntityProperty registerIntegerProperty(Identifier entityType, Identifier propertyIdentifier, int min, int max, @Nullable Integer defaultValue);

   default GeyserIntEntityProperty registerIntegerProperty(Identifier entityType, Identifier propertyIdentifier, int min, int max) {
      return this.registerIntegerProperty(entityType, propertyIdentifier, min, max, null);
   }

   GeyserBooleanEntityProperty registerBooleanProperty(Identifier entityType, Identifier propertyIdentifier, boolean defaultValue);

   default GeyserBooleanEntityProperty registerBooleanProperty(Identifier entityType, Identifier propertyIdentifier) {
      return this.registerBooleanProperty(entityType, propertyIdentifier, false);
   }

   <E extends Enum<E>> GeyserEnumEntityProperty<E> registerEnumProperty(
      Identifier entityType, Identifier propertyIdentifier, Class<E> enumClass, @Nullable E defaultValue
   );

   default <E extends Enum<E>> GeyserEnumEntityProperty<E> registerEnumProperty(Identifier entityType, Identifier propertyIdentifier, Class<E> enumClass) {
      return this.registerEnumProperty(entityType, propertyIdentifier, enumClass, null);
   }

   GeyserStringEnumProperty registerEnumProperty(Identifier entityType, Identifier propertyIdentifier, List<String> values, @Nullable String defaultValue);

   default GeyserStringEnumProperty registerEnumProperty(Identifier entityType, Identifier propertyIdentifier, List<String> values) {
      return this.registerEnumProperty(entityType, propertyIdentifier, values, null);
   }
}
