package org.geysermc.geyser.entity.properties.type;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperty;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.entity.properties.GeyserEntityPropertyManager;

public interface PropertyType<Type, NetworkRepresentation extends EntityProperty> extends GeyserEntityProperty<Type> {
   NbtMap nbtMap();

   NetworkRepresentation defaultValue(int index);

   NetworkRepresentation createValue(int index, @Nullable Type value);

   default void apply(@Nullable GeyserEntityPropertyManager manager, Type value) {
      if (manager == null) {
         GeyserImpl.getInstance().getLogger().debug("Not updating property %s with value %s due to no property manager!", this.identifier(), value);
      } else {
         manager.addProperty(this, value);
      }
   }
}
